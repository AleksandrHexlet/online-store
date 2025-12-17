//package ru.yandex.practicum.repository;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
//import org.springframework.test.context.ActiveProfiles;
//import ru.yandex.practicum.model.entity.Order;
//
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//@ActiveProfiles("test")
//class OrderRepositoryTest {
//
//    @Autowired
//    private OrderRepository orderRepository;
//
//    private Order testOrder;
//
//    @BeforeEach
//    void setUp() {
//        testOrder = Order.builder()
//                .sessionId("test-session-123")
//                .totalPrice(5000L)
//                .status("PENDING")
//                .build();
//        orderRepository.save(testOrder);
//    }
//
//    @Test
//    void testFindBySessionId() {
//        List<Order> orders = orderRepository.findBySessionId("test-session-123");
//        assertFalse(orders.isEmpty());
//        assertTrue(orders.stream().anyMatch(o -> o.getId().equals(testOrder.getId())));
//    }
//
//    @Test
//    void testFindById() {
//        var found = orderRepository.findById(testOrder.getId());
//        assertTrue(found.isPresent());
//        assertEquals(testOrder.getTotalPrice(), found.get().getTotalPrice());
//    }
//}
