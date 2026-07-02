package com.chaithu.stockservice.kafka;

import com.chaithu.basedomains.dto.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

@Service
public class NotificationProducer {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationProducer.class);

    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;
    private final String notificationTopicName;

    public NotificationProducer(
            KafkaTemplate<String, OrderEvent> kafkaTemplate,
            @Value("${spring.kafka.notification.topic.name}") String notificationTopicName) {
        this.kafkaTemplate = kafkaTemplate;
        this.notificationTopicName = notificationTopicName;
    }

    public void sendMessage(OrderEvent orderEvent) {
        LOGGER.info("Publishing notification event => {}", orderEvent);

        Message<OrderEvent> message = MessageBuilder
                .withPayload(orderEvent)
                .setHeader(KafkaHeaders.TOPIC, notificationTopicName)
                .setHeader(KafkaHeaders.KEY, orderEvent.getOrder().getOrderId())
                .build();

        kafkaTemplate.send(message);
    }
}
