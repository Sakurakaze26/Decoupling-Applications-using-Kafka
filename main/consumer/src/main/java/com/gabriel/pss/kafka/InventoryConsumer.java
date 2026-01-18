package com.gabriel.pss.kafka;

import com.gabriel.pss.payload.Order;
import com.gabriel.pss.payload.Item;
import com.gabriel.pss.payload.Product;
import com.gabriel.pss.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class InventoryConsumer {
    private static final Logger LOGGER = LoggerFactory.getLogger(InventoryConsumer.class);

    private final ProductRepository productRepository;

    public InventoryConsumer(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @KafkaListener(topics = "pss_order", groupId = "inventoryGroup")
    public void updateInventory(Order order) {
        LOGGER.info("Inventory Consumer received order: " + order.getId());

        for (Item item : order.getItems()) {
            Optional<Product> productOpt = productRepository.findById(item.getProductId());

            if (productOpt.isPresent()) {
                Product product = productOpt.get();

                int newQuantity = product.getQuantity() - item.getQuantity();

                if (newQuantity >= 0) {
                    product.setQuantity(newQuantity);
                    productRepository.save(product);
                    LOGGER.info("Stock updated for Product ID: " + product.getId());
                } else {
                    LOGGER.warn("Not enough stock for Product ID: " + product.getId());
                }
            } else {
                LOGGER.error("Product not found in DB with ID: " + item.getProductId());
            }
        }
    }
}