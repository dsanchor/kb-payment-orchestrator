package com.example.bank.payment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.bank.payment.client.BankingClient;
import com.example.bank.payment.domain.Transfer;
import com.example.bank.payment.service.TransferService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.ResourceAccessException;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:payments-test;DB_CLOSE_DELAY=-1")
class TransferServiceTest {
    @Autowired TransferService service;
    @MockitoBean BankingClient client;

    @Test
    void retriesNotificationWithoutRebookingTransfer() {
        when(client.account("A100")).thenReturn(new BankingClient.AccountInfo("A100", "C100", "EUR", "OPEN"));
        when(client.account("A200")).thenReturn(new BankingClient.AccountInfo("A200", "C200", "EUR", "OPEN"));
        when(client.screen(any())).thenReturn(new BankingClient.ScreeningResult("APPROVED", "CHECKS_PASSED"));
        doThrow(new ResourceAccessException("offline")).doNothing().when(client).notifyCompleted(any());

        Transfer first = service.submit("T1", "C100", "A100", "A200", new BigDecimal("25.00"), "EUR");
        assertThat(first.getStatus()).isEqualTo(Transfer.Status.COMPLETED);
        assertThat(first.getNotificationStatus()).isEqualTo(Transfer.NotificationStatus.PENDING);

        Transfer retry = service.submit("T1", "C100", "A100", "A200", new BigDecimal("25.00"), "EUR");
        assertThat(retry.getNotificationStatus()).isEqualTo(Transfer.NotificationStatus.ACCEPTED);
        verify(client, times(1)).book(eq("A100"), any());
        verify(client, times(1)).book(eq("A200"), any());
        verify(client, times(2)).notifyCompleted(any());
    }

    @Test
    void retriesPendingCreditWithoutDebitingAgain() {
        when(client.account("A100")).thenReturn(new BankingClient.AccountInfo("A100", "C100", "EUR", "OPEN"));
        when(client.account("A200")).thenReturn(new BankingClient.AccountInfo("A200", "C200", "EUR", "OPEN"));
        when(client.screen(any())).thenReturn(new BankingClient.ScreeningResult("APPROVED", "CHECKS_PASSED"));
        doThrow(new ResourceAccessException("offline")).doNothing().when(client).book(eq("A200"), any());

        Transfer first = service.submit("T2", "C100", "A100", "A200", new BigDecimal("25.00"), "EUR");
        assertThat(first.getStatus()).isEqualTo(Transfer.Status.PENDING_CREDIT);

        Transfer retry = service.submit("T2", "C100", "A100", "A200", new BigDecimal("25.00"), "EUR");
        assertThat(retry.getStatus()).isEqualTo(Transfer.Status.COMPLETED);
        verify(client, times(1)).book(eq("A100"), any());
        verify(client, times(2)).book(eq("A200"), any());
    }
}
