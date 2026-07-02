package com.chaithu.emailservice.service;

import com.chaithu.basedomains.dto.Order;
import com.chaithu.basedomains.dto.OrderEvent;
import com.chaithu.basedomains.dto.OrderStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(EmailNotificationService.class);

    public void sendOrderNotification(OrderEvent event) {
        Order order = event.getOrder();
        String recipient = order.getCustomerEmail();

        if (recipient == null || recipient.isBlank()) {
            LOGGER.warn("No customer email for order {}. Skipping notification.", order.getOrderId());
            return;
        }

        String subject = buildSubject(event.getStatus(), order.getOrderId());
        String body = buildBody(event);

        LOGGER.info("""
                ================= EMAIL NOTIFICATION =================
                To: {}
                Subject: {}
                Body:
                {}
                =====================================================
                """, recipient, subject, body);
    }

    private String buildSubject(OrderStatus status, String orderId) {
        return switch (status) {
            case CONFIRMED -> "Order Confirmed - " + orderId;
            case REJECTED -> "Order Rejected - " + orderId;
            case PENDING -> "Order Received - " + orderId;
        };
    }

    private String buildBody(OrderEvent event) {
        Order order = event.getOrder();
        return """
                Hello,

                %s

                Order ID: %s
                Product: %s (%s)
                Quantity: %d
                Total: $%.2f

                Thank you for shopping with us.
                """.formatted(
                event.getMessage(),
                order.getOrderId(),
                order.getName(),
                order.getProductId(),
                order.getQuantity(),
                order.getPrice() * order.getQuantity()
        );
    }
}
