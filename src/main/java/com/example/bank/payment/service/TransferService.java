package com.example.bank.payment.service;

import com.example.bank.payment.client.BankingClient;
import com.example.bank.payment.domain.Transfer;
import com.example.bank.payment.repository.TransferRepository;
import java.math.BigDecimal;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TransferService {
    private static final Logger log = LoggerFactory.getLogger(TransferService.class);
    private final TransferRepository transfers;
    private final BankingClient client;
    public TransferService(TransferRepository transfers, BankingClient client) {
        this.transfers = transfers; this.client = client;
    }

    public Transfer get(String id) {
        return transfers.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transfer not found"));
    }
    public List<Transfer> forCustomer(String customerId) { return transfers.findByCustomerIdOrderByCreatedAtDesc(customerId); }

    public synchronized Transfer submit(String id, String customerId, String source, String destination,
                                        BigDecimal amount, String currency) {
        if (source.equals(destination)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Accounts must differ");
        Transfer transfer = transfers.findById(id).orElse(null);
        if (transfer == null) {
            transfer = transfers.saveAndFlush(new Transfer(id, customerId, source, destination, amount, currency));
        } else if (!transfer.getCustomerId().equals(customerId) || !transfer.getSourceAccountId().equals(source)
            || !transfer.getDestinationAccountId().equals(destination) || transfer.getAmount().compareTo(amount) != 0
            || !transfer.getCurrency().equals(currency)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Transfer ID already used");
        }
        return process(transfer);
    }

    private Transfer process(Transfer transfer) {
        try {
            return processSteps(transfer);
        } catch (RestClientResponseException ex) {
            transfer = get(transfer.getId());
            log.warn("Transfer {} upstream returned {}", transfer.getId(), ex.getStatusCode().value());
            if (transfer.getStatus() == Transfer.Status.PENDING_DEBIT && ex.getStatusCode().value() == 409) {
                transfer.transition(Transfer.Status.REJECTED, "DEBIT_REJECTED");
            } else {
                transfer.transition(transfer.getStatus(), "UPSTREAM_HTTP_" + ex.getStatusCode().value());
            }
            return transfers.saveAndFlush(transfer);
        } catch (RestClientException ex) {
            transfer = get(transfer.getId());
            log.warn("Transfer {} upstream unavailable: {}", transfer.getId(), ex.getMessage());
            transfer.transition(transfer.getStatus(), "UPSTREAM_UNAVAILABLE");
            return transfers.saveAndFlush(transfer);
        }
    }

    private Transfer processSteps(Transfer transfer) {
        if (transfer.getStatus() == Transfer.Status.RECEIVED) {
            var source = client.account(transfer.getSourceAccountId());
            var destination = client.account(transfer.getDestinationAccountId());
            if (!transfer.getSourceAccountId().equals(source.id()) || !transfer.getDestinationAccountId().equals(destination.id())
                || !transfer.getCustomerId().equals(source.customerId()) || !"OPEN".equals(source.status())
                || !"OPEN".equals(destination.status()) || !transfer.getCurrency().equals(source.currency())
                || !transfer.getCurrency().equals(destination.currency())) {
                transfer.transition(Transfer.Status.REJECTED, "ACCOUNT_VALIDATION_FAILED");
                return transfers.saveAndFlush(transfer);
            }
            transfer.setDestinationCustomerId(destination.customerId());
            var screening = client.screen(transfer);
            if ("REVIEW".equals(screening.decision())) {
                transfer.transition(Transfer.Status.REVIEW, screening.reason());
                return transfers.saveAndFlush(transfer);
            }
            if (!"APPROVED".equals(screening.decision())) {
                transfer.transition(Transfer.Status.REJECTED, "RISK_SCREENING_REJECTED");
                return transfers.saveAndFlush(transfer);
            }
            transfer.transition(Transfer.Status.PENDING_DEBIT, "AWAITING_DEBIT");
            transfer = transfers.saveAndFlush(transfer);
        }
        if (transfer.getStatus() == Transfer.Status.PENDING_DEBIT) {
            client.book(transfer.getSourceAccountId(), new BankingClient.MovementRequest(transfer.getId() + "-debit",
                transfer.getCustomerId(), "DEBIT", transfer.getAmount()));
            transfer.transition(Transfer.Status.PENDING_CREDIT, "AWAITING_CREDIT");
            transfer = transfers.saveAndFlush(transfer);
        }
        if (transfer.getStatus() == Transfer.Status.PENDING_CREDIT) {
            client.book(transfer.getDestinationAccountId(), new BankingClient.MovementRequest(transfer.getId() + "-credit",
                transfer.getDestinationCustomerId(), "CREDIT", transfer.getAmount()));
            transfer.transition(Transfer.Status.COMPLETED, "SETTLED");
            transfer = transfers.saveAndFlush(transfer);
        }
        if (transfer.getStatus() == Transfer.Status.COMPLETED && transfer.getNotificationStatus() == Transfer.NotificationStatus.PENDING) {
            client.notifyCompleted(transfer);
            transfer.markNotificationAccepted();
            transfer.transition(Transfer.Status.COMPLETED, "SETTLED");
            transfer = transfers.saveAndFlush(transfer);
        }
        return transfer;
    }
}
