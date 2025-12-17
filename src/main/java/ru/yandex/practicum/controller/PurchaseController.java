package ru.yandex.practicum.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.yandex.practicum.service.PurchaseService;
import ru.yandex.practicum.util.SessionManager;

@Slf4j
@Controller
@RequestMapping("/purchase")
@RequiredArgsConstructor
public class PurchaseController {
    private final PurchaseService purchaseService;
    private final SessionManager sessionManager;

    /**
     * Оформить заказ (checkout)
     * POST /purchase/checkout
     */
    @PostMapping("/checkout")
    public String checkout(HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            String sessionId = sessionManager.getOrCreateSessionId(session);
            log.info("Processing checkout for sessionId: {}", sessionId);

            purchaseService.checkout(sessionId);

            log.info("Checkout completed successfully for sessionId: {}", sessionId);
            redirectAttributes.addFlashAttribute("message", "Заказ успешно создан!");

            return "redirect:/orders";
        } catch (IllegalArgumentException e) {
            log.error("Validation error during checkout: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
            return "redirect:/cart";
        } catch (Exception e) {
            log.error("Unexpected error during checkout: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Ошибка при оформлении заказа: " + e.getMessage());
            return "redirect:/cart";
        }
    }
}
