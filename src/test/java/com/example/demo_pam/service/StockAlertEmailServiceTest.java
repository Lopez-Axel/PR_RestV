package com.example.demo_pam.service;

import com.example.demo_pam.entity.Ingredient;
import com.example.demo_pam.entity.MeasurementUnit;
import com.example.demo_pam.entity.StockNotification;
import com.example.demo_pam.entity.StockNotificationItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StockAlertEmailServiceTest {

    @Mock
    private BrevoEmailService brevoEmailService;

    private StockAlertEmailService stockAlertEmailService;

    @BeforeEach
    void setUp() {
        stockAlertEmailService = new StockAlertEmailService(brevoEmailService);
    }

    private StockNotification notification(String recipient) {
        StockNotification notification = new StockNotification();
        notification.setId(UUID.randomUUID());
        notification.setStatus(StockNotification.Status.PENDING);
        notification.setRecipient(recipient);
        notification.setAttemptCount(1);
        return notification;
    }

    private StockNotificationItem item(String name, String current, String minimum) {
        Ingredient ingredient = new Ingredient();
        ingredient.setId(UUID.randomUUID());
        ingredient.setName(name);
        ingredient.setCurrentStock(new BigDecimal(current));
        ingredient.setMinimumStock(new BigDecimal(minimum));
        MeasurementUnit unit = new MeasurementUnit();
        unit.setAbbreviation("kg");
        ingredient.setUnit(unit);
        StockNotificationItem item = new StockNotificationItem();
        item.setIngredient(ingredient);
        item.setIngredientName(name);
        item.setCurrentStock(new BigDecimal(current));
        item.setMinimumStock(new BigDecimal(minimum));
        item.setUnitAbbreviation("kg");
        return item;
    }

    @Test
    void send_buildsSubjectTableAndEscapesHtmlForAllRecipients() {
        when(brevoEmailService.isAvailable()).thenReturn(true);
        List<StockNotificationItem> items = List.of(
                item("Harina", "2.00", "5.00"),
                item("<b>Rara</b>", "1.00", "3.00"));
        StockNotification notification = notification("admin1@test.com, admin2@test.com");

        StockAlertEmailService.SendResult result = stockAlertEmailService.send(notification, items);

        assertThat(result.success()).isTrue();
        ArgumentCaptor<String> html = ArgumentCaptor.forClass(String.class);
        verify(brevoEmailService).send(eq(List.of("admin1@test.com", "admin2@test.com")),
                eq(StockAlertEmailService.SUBJECT), html.capture(), eq(true));
        String all = html.getValue();
        assertThat(all).contains("Harina").contains("kg").contains("2.00").contains("5.00");
        assertThat(all).contains("<strong>2</strong> ingrediente(s)");
        assertThat(all).contains("&lt;b&gt;Rara&lt;/b&gt;");
        assertThat(all).contains("Fecha y hora de la evaluaci");
        assertThat(all).contains("Revise las necesidades de compra");
    }

    @Test
    void send_brevoFailure_returnsFailureWithoutThrowing() {
        when(brevoEmailService.isAvailable()).thenReturn(true);
        doThrow(new IllegalStateException("Brevo respondió HTTP 503")).when(brevoEmailService)
                .send(anyList(), anyString(), anyString(), anyBoolean());

        StockAlertEmailService.SendResult result =
                stockAlertEmailService.send(notification("admin1@test.com"), List.of(item("Harina", "2.00", "5.00")));

        assertThat(result.success()).isFalse();
        assertThat(result.errorMessage()).contains("HTTP 503");
    }

    @Test
    void send_withoutBrevoConfiguration_returnsFailure() {
        StockAlertEmailService.SendResult result =
                stockAlertEmailService.send(notification("admin1@test.com"), List.of(item("Harina", "2.00", "5.00")));

        assertThat(result.success()).isFalse();
        assertThat(result.errorMessage()).contains("Brevo");
        verify(brevoEmailService, never()).send(anyList(), anyString(), anyString(), anyBoolean());
    }

    @Test
    void send_blankRecipient_returnsFailureWithoutSending() {
        when(brevoEmailService.isAvailable()).thenReturn(true);

        StockAlertEmailService.SendResult result =
                stockAlertEmailService.send(notification("  "), List.of(item("Harina", "2.00", "5.00")));

        assertThat(result.success()).isFalse();
        assertThat(result.errorMessage()).contains("Destinatario");
        verify(brevoEmailService, never()).send(anyList(), anyString(), anyString(), anyBoolean());
    }

    @Test
    void isAvailable_reflectsBrevoConfiguration() {
        when(brevoEmailService.isAvailable()).thenReturn(true);
        assertThat(stockAlertEmailService.isAvailable()).isTrue();

        when(brevoEmailService.isAvailable()).thenReturn(false);
        assertThat(stockAlertEmailService.isAvailable()).isFalse();
    }
}
