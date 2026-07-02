package com.chaithu.stockservice.service;

import com.chaithu.basedomains.dto.Order;
import com.chaithu.basedomains.dto.OrderEvent;
import com.chaithu.basedomains.dto.OrderStatus;
import com.chaithu.stockservice.entity.OrderRecord;
import com.chaithu.stockservice.entity.Product;
import com.chaithu.stockservice.kafka.NotificationProducer;
import com.chaithu.stockservice.repository.OrderRecordRepository;
import com.chaithu.stockservice.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class StockService {

    private static final Logger LOGGER = LoggerFactory.getLogger(StockService.class);

    private final ProductRepository productRepository;
    private final OrderRecordRepository orderRecordRepository;
    private final NotificationProducer notificationProducer;

    public StockService(
            ProductRepository productRepository,
            OrderRecordRepository orderRecordRepository,
            NotificationProducer notificationProducer) {
        this.productRepository = productRepository;
        this.orderRecordRepository = orderRecordRepository;
        this.notificationProducer = notificationProducer;
    }

    @Transactional
    public void processOrder(OrderEvent event) {
        Order order = event.getOrder();
        Optional<Product> productOptional = productRepository.findById(order.getProductId());

        if (productOptional.isEmpty()) {
            rejectOrder(order, "Product not found: " + order.getProductId());
            return;
        }

        Product product = productOptional.get();

        if (product.getAvailableQuantity() < order.getQuantity()) {
            rejectOrder(order, "Insufficient stock for product: " + product.getName());
            return;
        }

        product.setAvailableQuantity(product.getAvailableQuantity() - order.getQuantity());
        productRepository.save(product);

        OrderRecord orderRecord = new OrderRecord(
                order.getOrderId(),
                order.getProductId(),
                order.getName(),
                order.getQuantity(),
                order.getPrice(),
                order.getCustomerEmail(),
                OrderStatus.CONFIRMED
        );
        orderRecordRepository.save(orderRecord);

        OrderEvent confirmedEvent = new OrderEvent(
                "Order confirmed and stock reserved",
                OrderStatus.CONFIRMED,
                order
        );

        LOGGER.info("Stock reserved for order {}. Remaining quantity for {}: {}",
                order.getOrderId(), product.getName(), product.getAvailableQuantity());

        notificationProducer.sendMessage(confirmedEvent);
    }

    private void rejectOrder(Order order, String reason) {
        OrderRecord orderRecord = new OrderRecord(
                order.getOrderId(),
                order.getProductId(),
                order.getName(),
                order.getQuantity(),
                order.getPrice(),
                order.getCustomerEmail(),
                OrderStatus.REJECTED
        );
        orderRecordRepository.save(orderRecord);

        OrderEvent rejectedEvent = new OrderEvent(reason, OrderStatus.REJECTED, order);

        LOGGER.warn("Order {} rejected: {}", order.getOrderId(), reason);

        notificationProducer.sendMessage(rejectedEvent);
    }
}
