//package ru.yandex.practicum.repository;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
//import org.springframework.test.context.ActiveProfiles;
//import ru.yandex.practicum.model.entity.Cart;
//
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//@ActiveProfiles("test")
//class CartRepositoryTest {
//
//    @Autowired
//    private CartRepository cartRepository;
//
//    private Cart testCart;
//
//    @BeforeEach
//    void setUp() {
//        testCart = Cart.builder()
//                .sessionId("test-session-123")
//                .build();
//        cartRepository.save(testCart);
//    }
//
//    @Test
//    void testFindBySessionId() {
//        Optional<Cart> found = cartRepository.findBySessionId("test-session-123");
//        assertTrue(found.isPresent());
//        assertEquals(testCart.getSessionId(), found.get().getSessionId());
//    }
//
//    @Test
//    void testFindBySessionIdNotFound() {
//        Optional<Cart> found = cartRepository.findBySessionId("non-existent");
//        assertFalse(found.isPresent());
//    }
//}
