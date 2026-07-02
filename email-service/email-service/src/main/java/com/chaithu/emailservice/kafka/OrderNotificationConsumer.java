package com.chaithu.emailservice.kafka;

import com.chaithu.basedomains.dto.OrderEvent;
import com.chaithu.emailservice.service.EmailNotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class OrderNotificationConsumer {

    private static final Logger LOGGER = LoggerFactory.getLogger(OrderNotificationConsumer.class);

    private final EmailNotificationService emailNotificationService;

    public OrderNotificationConsumer(EmailNotificationService emailNotificationService) {
        this.emailNotificationService = emailNotificationService;
    }

    @KafkaListener(
            topics = "${spring.kafka.notification.topic.name}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(OrderEvent event) {
        LOGGER.info("Notification event received in email service => {}", event);
        emailNotificationService.sendOrderNotification(event);
    }
}
