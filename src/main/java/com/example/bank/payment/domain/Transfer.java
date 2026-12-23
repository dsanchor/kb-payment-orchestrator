package com.example.bank.payment.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payment_transfers")
public class Transfer {
    public enum Status { RECEIVED, REVIEW, REJECTED, PENDING_DEBIT, PENDING_CREDIT, COMPLETED }
    public enum NotificationStatus { PENDING, ACCEPTED }
    @Id @Column(length = 40) private String id;
    @Column(nullable = false, length = 40) private String customerId;
    @Column(nullable = false, length = 40) private String sourceAccountId;
    @Column(nullable = false, length = 40) private String destinationAccountId;
    @Column(length = 40) private String destinationCustomerId;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal amount;
    @Column(nullable = false, length = 3) private String currency;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private NotificationStatus notificationStatus;
    @Column(nullable = false) private String reason;
    @Column(nullable = false, updatable = false) private Instant createdAt;
    @Column(nullable = false) private Instant updatedAt;
    @Version private long version;

    protected Transfer() {}
    public Transfer(String id, String customerId, String sourceAccountId, String destinationAccountId,
                    BigDecimal amount, String currency) {
        this.id = id; this.customerId = customerId; this.sourceAccountId = sourceAccountId;
        this.destinationAccountId = destinationAccountId; this.amount = amount; this.currency = currency;
        this.status = Status.RECEIVED; this.reason = "RECEIVED"; this.notificationStatus = NotificationStatus.PENDING;
        this.createdAt = Instant.now(); this.updatedAt = createdAt;
    }
    public void transition(Status status, String reason) {
        this.status = status; this.reason = reason; this.updatedAt = Instant.now();
    }
    public void setDestinationCustomerId(String value) { destinationCustomerId = value; }
    public void markNotificationAccepted() { notificationStatus = NotificationStatus.ACCEPTED; updatedAt = Instant.now(); }
    public String getId() { return id; }
    public String getCustomerId() { return customerId; }
    public String getSourceAccountId() { return sourceAccountId; }
    public String getDestinationAccountId() { return destinationAccountId; }
    public String getDestinationCustomerId() { return destinationCustomerId; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public Status getStatus() { return status; }
    public NotificationStatus getNotificationStatus() { return notificationStatus; }
    public String getReason() { return reason; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public long getVersion() { return version; }
}
