package com.example.demo_pam.service;

import com.example.demo_pam.entity.StockNotification;
import com.example.demo_pam.entity.StockNotificationItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

@Service
public class StockAlertEmailService {

    static final String SUBJECT = "Alerta de inventario: ingredientes con stock bajo";

    private static final Logger log = LoggerFactory.getLogger(StockAlertEmailService.class);
    private static final DateTimeFormatter EVALUATION_DATE =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss 'UTC'").withZone(ZoneOffset.UTC);

    private final BrevoEmailService brevoEmailService;

    public StockAlertEmailService(BrevoEmailService brevoEmailService) {
        this.brevoEmailService = brevoEmailService;
    }

    public boolean isAvailable() {
        return brevoEmailService.isAvailable();
    }

    public SendResult send(StockNotification notification, List<StockNotificationItem> items) {
        if (!isAvailable()) {
            log.error("[STOCK-ALERT] Brevo no configurado; no se envía la notificación {}", notification.getId());
            return new SendResult(false, "Brevo no configurado");
        }
        List<String> recipients = parseRecipients(notification.getRecipient());
        if (recipients.isEmpty()) {
            log.error("[STOCK-ALERT] Destinatario no configurado; no se envía la notificación {}", notification.getId());
            return new SendResult(false, "Destinatario no configurado");
        }
        try {
            List<StockNotificationItem> sorted = items.stream()
                    .sorted(Comparator.comparing(StockNotificationItem::getIngredientName))
                    .toList();
            Instant evaluatedAt = Instant.now();
            brevoEmailService.send(recipients, SUBJECT, buildHtml(sorted, evaluatedAt), true);
            log.info("[STOCK-ALERT] Notificación {} enviada a {} destinatario(s) ({} ingrediente(s))",
                    notification.getId(), recipients.size(), sorted.size());
            return new SendResult(true, null);
        } catch (Exception e) {
            log.error("[STOCK-ALERT] Falló el envío de la notificación {}: {}", notification.getId(), e.getMessage());
            return new SendResult(false, truncate(e.getMessage()));
        }
    }

    private List<String> parseRecipients(String rawRecipients) {
        if (rawRecipients == null || rawRecipients.isBlank()) {
            return List.of();
        }
        return Arrays.stream(rawRecipients.split(","))
                .map(String::trim)
                .filter(email -> !email.isEmpty())
                .toList();
    }

    private String buildHtml(List<StockNotificationItem> items, Instant evaluatedAt) {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html><head><meta charset=\"utf-8\"><title>")
                .append(escape(SUBJECT)).append("</title></head><body>");
        html.append("<h1>").append(escape(SUBJECT)).append("</h1>");
        html.append("<p>Se detectaron <strong>").append(items.size())
                .append("</strong> ingrediente(s) con stock por debajo del m\u00ednimo:</p>");
        html.append("<table cellpadding=\"6\" cellspacing=\"0\" border=\"1\">");
        html.append("<caption>Ingredientes con stock bajo</caption>");
        html.append("<thead><tr>")
                .append("<th scope=\"col\">Ingrediente</th>")
                .append("<th scope=\"col\">Stock actual</th>")
                .append("<th scope=\"col\">Unidad</th>")
                .append("<th scope=\"col\">Stock m\u00ednimo</th>")
                .append("</tr></thead><tbody>");
        for (StockNotificationItem item : items) {
            html.append("<tr><td>").append(escape(item.getIngredientName()))
                    .append("</td><td>").append(escape(item.getCurrentStock().toPlainString()))
                    .append("</td><td>").append(escape(item.getUnitAbbreviation()))
                    .append("</td><td>").append(escape(item.getMinimumStock().toPlainString()))
                    .append("</td></tr>");
        }
        html.append("</tbody></table>");
        html.append("<p>Fecha y hora de la evaluaci\u00f3n: ")
                .append(escape(EVALUATION_DATE.format(evaluatedAt))).append("</p>");
        html.append("<p>Revise las necesidades de compra de estos ingredientes.</p>");
        html.append("</body></html>");
        return html.toString();
    }

    private String escape(String value) {
        return HtmlUtils.htmlEscape(value == null ? "" : value);
    }

    private String truncate(String message) {
        if (message == null || message.isBlank()) {
            return "Error de env\u00edo sin detalle";
        }
        return message.length() > 500 ? message.substring(0, 500) : message;
    }

    public record SendResult(boolean success, String errorMessage) {
    }
}
