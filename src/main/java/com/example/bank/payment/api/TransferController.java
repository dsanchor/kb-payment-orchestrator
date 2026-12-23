package com.example.bank.payment.api;

import com.example.bank.payment.domain.Transfer;
import com.example.bank.payment.service.TransferService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transfers")
public class TransferController {
    public record TransferRequest(@NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{1,40}") String id,
                                  @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{1,40}") String customerId,
                                  @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{1,40}") String sourceAccountId,
                                  @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{1,40}") String destinationAccountId,
                                  @NotNull @DecimalMin("0.01") @Digits(integer = 17, fraction = 2) BigDecimal amount,
                                  @NotBlank @Pattern(regexp = "[A-Z]{3}") String currency) {}
    private final TransferService service;
    public TransferController(TransferService service) { this.service = service; }
    @PostMapping
    public ResponseEntity<Transfer> submit(@Valid @RequestBody TransferRequest request) {
        Transfer transfer = service.submit(request.id(), request.customerId(), request.sourceAccountId(),
            request.destinationAccountId(), request.amount(), request.currency());
        boolean pending = transfer.getStatus() == Transfer.Status.RECEIVED
            || transfer.getStatus() == Transfer.Status.PENDING_DEBIT || transfer.getStatus() == Transfer.Status.PENDING_CREDIT;
        return ResponseEntity.status(pending ? HttpStatus.ACCEPTED : HttpStatus.OK).body(transfer);
    }
    @GetMapping("/{id}")
    public Transfer get(@PathVariable String id) { return service.get(id); }
    @GetMapping
    public List<Transfer> forCustomer(@RequestParam String customerId) { return service.forCustomer(customerId); }
}
