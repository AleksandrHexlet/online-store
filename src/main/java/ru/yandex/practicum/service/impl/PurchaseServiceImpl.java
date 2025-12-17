package ru.yandex.practicum.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.exception.PurchaseException;
import ru.yandex.practicum.service.OrderService;
import ru.yandex.practicum.service.PurchaseService;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PurchaseServiceImpl implements PurchaseService {
    private final OrderService orderService;

    @Override
    @Transactional
    public void checkout(String sessionId) {
        log.info("Processing checkout for sessionId: {}", sessionId);

        try {
            // Создаем заказ из корзины
            orderService.createOrder(sessionId);
            log.info("Checkout completed successfully for sessionId: {}", sessionId);
        } catch (IllegalArgumentException e) {
            log.error("Validation error during checkout: {}", e.getMessage());
            throw new PurchaseException("Checkout failed: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Unexpected error during checkout: {}", e.getMessage(), e);
            throw new PurchaseException("Checkout failed due to unexpected error", e);
        }
    }
}
