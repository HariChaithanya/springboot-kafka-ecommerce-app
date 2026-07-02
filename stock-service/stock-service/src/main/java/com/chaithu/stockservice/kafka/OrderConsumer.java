package com.chaithu.stockservice.kafka;

import com.chaithu.basedomains.dto.OrderEvent;
import com.chaithu.stockservice.service.StockService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class OrderConsumer {

    private static final Logger LOGGER = LoggerFactory.getLogger(OrderConsumer.class);

    private final StockService stockService;

    public OrderConsumer(StockService stockService) {
        this.stockService = stockService;
    }

    @KafkaListener(
            topics = "${spring.kafka.topic.name}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(OrderEvent event) {
        LOGGER.info("Order event received in stock service => {}", event);
        stockService.processOrder(event);
    }
}
