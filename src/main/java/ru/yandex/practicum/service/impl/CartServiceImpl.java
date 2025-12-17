package ru.yandex.practicum.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.exception.ItemNotFoundException;
import ru.yandex.practicum.model.dto.CartDto;
import ru.yandex.practicum.model.entity.Cart;
import ru.yandex.practicum.model.entity.CartItem;
import ru.yandex.practicum.model.entity.Item;
import ru.yandex.practicum.repository.CartItemRepository;
import ru.yandex.practicum.repository.CartRepository;
import ru.yandex.practicum.repository.ItemRepository;
import ru.yandex.practicum.service.CartService;
import ru.yandex.practicum.service.mapper.EntityMapper;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ItemRepository itemRepository;
    private final EntityMapper entityMapper;

    @Override
    @Transactional
    public Cart getOrCreateCart(String sessionId) {
        log.debug("Getting or creating cart for sessionId: {}", sessionId);
        return cartRepository.findBySessionId(sessionId)
                .orElseGet(() -> {
                    log.debug("Cart not found, creating new one for sessionId: {}", sessionId);
                    Cart newCart = Cart.builder()
                            .sessionId(sessionId)
                            .build();
                    Cart savedCart = cartRepository.save(newCart);
                    log.debug("New cart created with id: {}", savedCart.getId());
                    return savedCart;
                });
    }

    @Override
    @Transactional
    public CartDto getCartDto(String sessionId) {
        log.debug("Getting cart DTO for sessionId: {}", sessionId);
        Cart cart = getOrCreateCart(sessionId);
        CartDto cartDto = entityMapper.toCartDto(cart);
        log.debug("Cart DTO created with {} items", cartDto.getItems().size());
        return cartDto;
    }

    @Override
    @Transactional
    public void addItemToCart(String sessionId, Long itemId, Integer quantity) {
        log.debug("Adding item {} to cart, quantity: {}", itemId, quantity);
        Cart cart = getOrCreateCart(sessionId);
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ItemNotFoundException("Item not found: " + itemId));

        Optional<CartItem> existingItem = cartItemRepository.findByCartIdAndItemId(cart.getId(), itemId);

        if (existingItem.isPresent()) {
            CartItem cartItem = existingItem.get();
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
            cartItemRepository.save(cartItem);
            log.debug("Updated existing cart item: {} + {} = {}", itemId, quantity, cartItem.getQuantity());
        } else {
            CartItem newCartItem = CartItem.builder()
                    .cart(cart)
                    .item(item)
                    .quantity(quantity)
                    .build();
            cartItemRepository.save(newCartItem);
            log.debug("Added new item to cart: {}", itemId);
        }
    }

    @Override
    @Transactional
    public void updateItemQuantity(String sessionId, Long itemId, Integer quantity) {
        log.debug("Updating item {} quantity to: {}", itemId, quantity);
        Cart cart = getOrCreateCart(sessionId);
        Optional<CartItem> cartItem = cartItemRepository.findByCartIdAndItemId(cart.getId(), itemId);

        if (cartItem.isPresent() && quantity > 0) {
            cartItem.get().setQuantity(quantity);
            cartItemRepository.save(cartItem.get());
            log.debug("Updated item {} quantity to {}", itemId, quantity);
        } else if (quantity <= 0) {
            cartItem.ifPresent(item -> {
                cartItemRepository.delete(item);
                log.debug("Removed item {} (quantity <= 0)", itemId);
            });
        }
    }

    @Override
    @Transactional
    public void incrementItemQuantity(String sessionId, Long itemId) {
        log.debug("Incrementing item {} quantity", itemId);
        Cart cart = getOrCreateCart(sessionId);
        Optional<CartItem> cartItem = cartItemRepository.findByCartIdAndItemId(cart.getId(), itemId);

        if (cartItem.isPresent()) {
            cartItem.get().setQuantity(cartItem.get().getQuantity() + 1);
            cartItemRepository.save(cartItem.get());
            log.debug("Incremented item {} quantity to {}", itemId, cartItem.get().getQuantity());
        } else {
            addItemToCart(sessionId, itemId, 1);
        }
    }

    @Override
    @Transactional
    public void decrementItemQuantity(String sessionId, Long itemId) {
        log.debug("Decrementing item {} quantity", itemId);
        Cart cart = getOrCreateCart(sessionId);
        Optional<CartItem> cartItem = cartItemRepository.findByCartIdAndItemId(cart.getId(), itemId);

        if (cartItem.isPresent()) {
            int newQuantity = cartItem.get().getQuantity() - 1;
            if (newQuantity > 0) {
                cartItem.get().setQuantity(newQuantity);
                cartItemRepository.save(cartItem.get());
                log.debug("Decremented item {} quantity to {}", itemId, newQuantity);
            } else {
                cartItemRepository.delete(cartItem.get());
                log.debug("Removed item {} from cart (quantity was 1)", itemId);
            }
        }
    }

    @Override
    @Transactional
    public void removeItemFromCart(String sessionId, Long itemId) {
        log.debug("Removing item {} from cart", itemId);
        Cart cart = getOrCreateCart(sessionId);
        Optional<CartItem> cartItem = cartItemRepository.findByCartIdAndItemId(cart.getId(), itemId);

        cartItem.ifPresent(item -> {
            cartItemRepository.delete(item);
            log.debug("Removed item {} from cart", itemId);
        });
    }

    @Override
    @Transactional
    public void clearCart(String sessionId) {
        log.info("========== Starting cart clear process for sessionId: {} ==========", sessionId);

        try {
            Optional<Cart> cartOpt = cartRepository.findBySessionId(sessionId);

            if (cartOpt.isEmpty()) {
                log.warn("⚠️ Cart not found for sessionId: {}", sessionId);
                return;
            }

            Cart cart = cartOpt.get();
            log.debug("✓ Cart found with id: {} for sessionId: {}", cart.getId(), sessionId);

            if (cart.getItems() == null || cart.getItems().isEmpty()) {
                log.warn("⚠️ Cart is already empty for sessionId: {}", sessionId);
                return;
            }

            int itemsCount = cart.getItems().size();
            log.debug("Found {} items to delete from cart", itemsCount);

            cartItemRepository.deleteByCartId(cart.getId());

            log.info("✓ Successfully deleted {} items from cart using SQL DELETE query", itemsCount);

            Cart verifyCart = cartRepository.findBySessionId(sessionId).orElse(null);
            if (verifyCart != null) {
                int remainingItems = (verifyCart.getItems() == null) ? 0 : verifyCart.getItems().size();
                if (remainingItems == 0) {
                    log.info("✓ VERIFIED: Cart is empty for sessionId: {} (0 items)", sessionId);
                } else {
                    log.warn("⚠️ WARNING: Cart still has {} items after clear operation", remainingItems);
                }
            }

            log.info("========== Cart clear completed successfully for sessionId: {} ==========", sessionId);

        } catch (Exception e) {
            log.error("❌ CRITICAL ERROR clearing cart for sessionId: {}", sessionId, e);
            throw new RuntimeException("Failed to clear cart: " + e.getMessage(), e);
        }
    }
}
