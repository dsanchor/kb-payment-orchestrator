package com.example.bank.payment.client;

import com.example.bank.payment.domain.Transfer;
import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class BankingClient {
    public record AccountInfo(String id, String customerId, String currency, String status) {}
    public record ScreeningRequest(String transferId, String customerId, BigDecimal amount, String currency) {}
    public record ScreeningResult(String decision, String reason) {}
    public record MovementRequest(String operationId, String customerId, String direction, BigDecimal amount) {}
    public record NotificationRequest(String eventId, String customerId, String transferId, String type) {}

    private final RestClient accounts;
    private final RestClient risk;
    private final RestClient notifications;

    public BankingClient(RestClient.Builder builder,
                         @Value("${bank.services.accounts-url}") String accountsUrl,
                         @Value("${bank.services.risk-url}") String riskUrl,
                         @Value("${bank.services.notification-url}") String notificationUrl) {
        var factory = new JdkClientHttpRequestFactory(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build());
        factory.setReadTimeout(Duration.ofSeconds(3));
        this.accounts = builder.clone().baseUrl(accountsUrl).requestFactory(factory).build();
        this.risk = builder.clone().baseUrl(riskUrl).requestFactory(factory).build();
        this.notifications = builder.clone().baseUrl(notificationUrl).requestFactory(factory).build();
    }

    public AccountInfo account(String id) {
        AccountInfo value = accounts.get().uri("/api/v1/accounts/{id}", id).retrieve().body(AccountInfo.class);
        if (value == null || value.id() == null || value.customerId() == null || value.currency() == null || value.status() == null) {
            throw new RestClientException("Invalid account response");
        }
        return value;
    }
    public ScreeningResult screen(Transfer transfer) {
        var request = new ScreeningRequest(transfer.getId(), transfer.getCustomerId(), transfer.getAmount(), transfer.getCurrency());
        ScreeningResult value = risk.post().uri("/api/v1/screenings").body(request).retrieve().body(ScreeningResult.class);
        if (value == null || value.decision() == null || value.reason() == null) throw new RestClientException("Invalid screening response");
        return value;
    }
    public void book(String accountId, MovementRequest request) {
        accounts.post().uri("/api/v1/accounts/{id}/movements", accountId).body(request).retrieve().toBodilessEntity();
    }
    public void notifyCompleted(Transfer transfer) {
        var request = new NotificationRequest(transfer.getId() + "-completed", transfer.getCustomerId(),
            transfer.getId(), "TRANSFER_COMPLETED");
        notifications.post().uri("/api/v1/notifications").body(request).retrieve().toBodilessEntity();
    }
}
