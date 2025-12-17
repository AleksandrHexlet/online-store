package ru.yandex.practicum.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import ru.yandex.practicum.exception.OrderNotFoundException;
import ru.yandex.practicum.model.dto.OrderDto;
import ru.yandex.practicum.service.OrderService;
import ru.yandex.practicum.util.SessionManager;

import java.util.List;

@Slf4j
@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;
    private final SessionManager sessionManager;

    /**
     * Получить список всех заказов текущей сессии
     * GET /orders
     */
    @GetMapping
    public String viewOrders(HttpServletRequest request, Model model) {
        log.debug("Viewing orders list");
        try {
            //  Используем SessionManager
            String sessionId = sessionManager.getOrCreateSessionId(request.getSession());
            log.debug("Getting orders for sessionId: {}", sessionId);

            List<OrderDto> orders = orderService.getOrdersBySessionId(sessionId);

            model.addAttribute("orders", orders);
            log.debug("Orders loaded successfully, count: {}", orders.size());

            return "orders";
        } catch (Exception e) {
            log.error("Error getting orders: {}", e.getMessage(), e);
            model.addAttribute("error", "Ошибка при загрузке заказов");
            return "orders";
        }
    }

    /**
     * Получить заказ по ID
     * GET /orders/{id}
     */
    @GetMapping("/{id}")
    public String viewOrder(@PathVariable Long id, Model model) {
        log.debug("Viewing order with id: {}", id);
        try {
            OrderDto order = orderService.getOrderById(id);
            log.debug("Order found: {}", order.getId());

            model.addAttribute("order", order);
            return "order-detail";
        } catch (OrderNotFoundException e) {
            log.warn("Order not found: {}", id);
            model.addAttribute("error", "Заказ не найден");
            return "orders";
        } catch (Exception e) {
            log.error("Error getting order: {}", e.getMessage(), e);
            model.addAttribute("error", "Ошибка при загрузке заказа");
            return "orders";
        }
    }
}
