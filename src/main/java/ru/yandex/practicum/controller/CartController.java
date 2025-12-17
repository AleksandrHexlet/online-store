package ru.yandex.practicum.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.yandex.practicum.model.dto.CartDto;
import ru.yandex.practicum.service.CartService;
import ru.yandex.practicum.util.SessionManager;

@Slf4j
@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final SessionManager sessionManager;

    /**
     * Просмотр корзины
     */
    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        try {
            String sessionId = sessionManager.getOrCreateSessionId(session);

            if (sessionId == null || sessionId.isEmpty()) {
                log.warn("SessionId is null or empty");
                model.addAttribute("cart", null);
                return "cart";
            }

            log.debug("Viewing cart for sessionId: {}", sessionId);
            CartDto cart = cartService.getCartDto(sessionId);

            if (cart == null) {
                log.warn("Cart is null for sessionId: {}", sessionId);
                model.addAttribute("cart", null);
            } else {
                log.debug("Cart has items: {}", cart.getItems() != null ? cart.getItems().size() : 0);
                model.addAttribute("cart", cart);
            }
        } catch (Exception e) {
            log.error("Error viewing cart: {}", e.getMessage(), e);
            model.addAttribute("error", "Ошибка при загрузке корзины");
            model.addAttribute("cart", null);
        }
        return "cart";
    }

    /**
     * ✅ МЕТОД 1: Добавление товара в корзину со страницы товаров
     * Действие: /cart/add
     * Редирект: На /items (остаёмся на странице товаров)
     * Используется: Из items.html - кнопка на карточке товара
     */
    @PostMapping("/add")
    public String addToCart(
            @RequestParam Long itemId,
            @RequestParam(defaultValue = "1") Integer quantity,
            @RequestParam(required = false, defaultValue = "") String redirectUrl,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        try {
            String sessionId = sessionManager.getOrCreateSessionId(session);
            log.info("Adding item to cart: sessionId={}, itemId={}, quantity={}", sessionId, itemId, quantity);

            cartService.addItemToCart(sessionId, itemId, quantity);
            redirectAttributes.addFlashAttribute("message", "✅ Товар добавлен в корзину!");

            // если есть redirectUrl, используем его, иначе редирект на главную страницу товаров
            if (!redirectUrl.isEmpty() && redirectUrl.contains("/items")) {
                return "redirect:" + redirectUrl;  // ВОЗВРАЩАЕМСЯ НА ТУ ЖЕ СТРАНИЦУ, НА КОТОРОЙ ДОБАВЛЕН ТОВАР В КОРЗИНУ
            }
        } catch (Exception e) {
            log.error("Error adding item to cart: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "❌ Ошибка при добавлении товара: " + e.getMessage());
        }

        // ✅ ОСТАЁМСЯ НА СТРАНИЦЕ ТОВАРОВ
        return "redirect:/items";
    }

    /**
     *  Добавление товара в корзину из деталей товара
     * Действие: /cart/add-and-view-cart
     * Редирект: На /cart (переходим в корзину)
     * Используется: Из item-detail.html - кнопка в деталях товара
     */
    @PostMapping("/add-and-view-cart")
    public String addToCartAndViewCart(
            @RequestParam Long itemId,
            @RequestParam(defaultValue = "1") Integer quantity,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        try {
            String sessionId = sessionManager.getOrCreateSessionId(session);
            log.info("Adding item to cart (from detail page): sessionId={}, itemId={}, quantity={}", sessionId, itemId, quantity);

            cartService.addItemToCart(sessionId, itemId, quantity);
            redirectAttributes.addFlashAttribute("message", "✅ Товар добавлен в корзину!");

        } catch (Exception e) {
            log.error("Error adding item to cart: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "❌ Ошибка при добавлении товара: " + e.getMessage());
        }

        // ✅ ПЕРЕХОДИМ В КОРЗИНУ
        return "redirect:/cart";
    }

    /**
     * Обновление количества товара в корзине
     */
    @PostMapping("/update/{itemId}")
    public String updateQuantity(
            @PathVariable Long itemId,
            @RequestParam Integer quantity,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        try {
            String sessionId = sessionManager.getOrCreateSessionId(session);
            log.info("Updating item quantity to: {}, itemId={}", quantity, itemId);

            cartService.updateItemQuantity(sessionId, itemId, quantity);
            redirectAttributes.addFlashAttribute("message", "✅ Количество обновлено!");

        } catch (Exception e) {
            log.error("Error updating quantity: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "❌ Ошибка при обновлении: " + e.getMessage());
        }
        return "redirect:/cart";
    }

    /**
     * Увеличение количества товара в корзине
     */
    @PostMapping("/increment/{itemId}")
    public String incrementQuantity(
            @PathVariable Long itemId,
            HttpSession session) {
        try {
            String sessionId = sessionManager.getOrCreateSessionId(session);
            log.debug("Incrementing quantity for item: {}", itemId);

            cartService.incrementItemQuantity(sessionId, itemId);

        } catch (Exception e) {
            log.error("Error incrementing quantity: {}", e.getMessage(), e);
        }
        return "redirect:/cart";
    }

    /**
     * Уменьшение количества товара в корзине
     */
    @PostMapping("/decrement/{itemId}")
    public String decrementQuantity(
            @PathVariable Long itemId,
            HttpSession session) {
        try {
            String sessionId = sessionManager.getOrCreateSessionId(session);
            log.debug("Decrementing quantity for item: {}", itemId);

            cartService.decrementItemQuantity(sessionId, itemId);

        } catch (Exception e) {
            log.error("Error decrementing quantity: {}", e.getMessage(), e);
        }
        return "redirect:/cart";
    }

    /**
     * Удаление товара из корзины
     */
    @PostMapping("/remove/{itemId}")
    public String removeItem(
            @PathVariable Long itemId,
            HttpSession session) {
        try {
            String sessionId = sessionManager.getOrCreateSessionId(session);
            log.debug("Removing item from cart: {}", itemId);

            cartService.removeItemFromCart(sessionId, itemId);

        } catch (Exception e) {
            log.error("Error removing item: {}", e.getMessage(), e);
        }
        return "redirect:/cart";
    }

    /**
     * Очистка корзины
     */
    @PostMapping("/clear")
    public String clearCart(
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        try {
            String sessionId = sessionManager.getOrCreateSessionId(session);
            log.info("Clearing cart for sessionId: {}", sessionId);

            cartService.clearCart(sessionId);
            redirectAttributes.addFlashAttribute("message", "✅ Корзина очищена!");

        } catch (Exception e) {
            log.error("Error clearing cart: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "❌ Ошибка при очистке корзины: " + e.getMessage());
        }
        return "redirect:/cart";
    }
}