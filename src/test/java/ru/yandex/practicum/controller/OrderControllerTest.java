package ru.yandex.practicum.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.yandex.practicum.model.dto.OrderDto;
import ru.yandex.practicum.service.OrderService;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
@DisplayName("OrderController - Интеграционные тесты")
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService orderService;

    private String sessionId;
    private OrderDto orderDto;

    @BeforeEach
    void setUp() {
        sessionId = "test-session-123";
        orderDto = OrderDto.builder()
                .id(1L)
                .status("PENDING")
                .totalPrice(65000L)
                .build();
    }

    @Nested
    @DisplayName("POST /orders - Создание заказа")
    class CreateOrderTests {

        @Test
        @DisplayName("✅ Создает заказ и возвращает 201")
        void testCreateOrder() throws Exception {
            // Arrange
            when(orderService.createOrder(sessionId)).thenReturn(orderDto);

            // Act & Assert
            mockMvc.perform(post("/orders")
                            .sessionAttr("sessionId", sessionId))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id", is(1)))
                    .andExpect(jsonPath("$.status", is("PENDING")))
                    .andExpect(jsonPath("$.totalPrice", is(65000)));

            verify(orderService).createOrder(sessionId);
        }

        @Test
        @DisplayName("❌ Возвращает 400 если нет sessionId")
        void testCreateOrderNoSession() throws Exception {
            // Act & Assert
            mockMvc.perform(post("/orders"))
                    .andExpect(status().isBadRequest());

            verify(orderService, never()).createOrder(any());
        }

        @Test
        @DisplayName("❌ Возвращает 400 при ошибке валидации")
        void testCreateOrderValidationError() throws Exception {
            // Arrange
            when(orderService.createOrder(sessionId))
                    .thenThrow(new IllegalArgumentException("Cannot create order from empty cart"));

            // Act & Assert
            mockMvc.perform(post("/orders")
                            .sessionAttr("sessionId", sessionId))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("GET /orders/{id} - Получение заказа")
    class GetOrderTests {

        @Test
        @DisplayName("✅ Получает заказ по ID")
        void testGetOrder() throws Exception {
            // Arrange
            when(orderService.getOrderById(1L)).thenReturn(orderDto);

            // Act & Assert
            mockMvc.perform(get("/orders/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id", is(1)))
                    .andExpect(jsonPath("$.status", is("PENDING")))
                    .andExpect(jsonPath("$.totalPrice", is(65000)));

            verify(orderService).getOrderById(1L);
        }

        @Test
        @DisplayName("❌ Возвращает 404 если заказ не найден")
        void testGetOrderNotFound() throws Exception {
            // Arrange
            when(orderService.getOrderById(999L))
                    .thenThrow(new RuntimeException("Order not found"));

            // Act & Assert
            mockMvc.perform(get("/orders/999"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("GET /orders - Список заказов пользователя")
    class ListOrdersTests {

        @Test
        @DisplayName("✅ Получает список заказов по sessionId")
        void testListOrders() throws Exception {
            // Arrange
            List<OrderDto> orders = List.of(
                    orderDto,
                    OrderDto.builder()
                            .id(2L)
                            .status("COMPLETED")
                            .totalPrice(45000L)
                            .build()
            );

            when(orderService.getOrdersBySessionId(sessionId))
                    .thenReturn(orders);

            // Act & Assert
            mockMvc.perform(get("/orders")
                            .sessionAttr("sessionId", sessionId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[0].id", is(1)))
                    .andExpect(jsonPath("$[1].id", is(2)))
                    .andExpect(jsonPath("$[1].status", is("COMPLETED")));

            verify(orderService).getOrdersBySessionId(sessionId);
        }

        @Test
        @DisplayName("✅ Возвращает пустой список если заказов нет")
        void testListOrdersEmpty() throws Exception {
            // Arrange
            when(orderService.getOrdersBySessionId(sessionId))
                    .thenReturn(List.of());

            // Act & Assert
            mockMvc.perform(get("/orders")
                            .sessionAttr("sessionId", sessionId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }
    }

    @Nested
    @DisplayName("Content-Type Checks")
    class ContentTypeTests {

        @Test
        @DisplayName("✅ Возвращает JSON")
        void testReturnsJson() throws Exception {
            // Arrange
            when(orderService.getOrderById(1L)).thenReturn(orderDto);

            // Act & Assert
            mockMvc.perform(get("/orders/1"))
                    .andExpect(content().contentType("application/json"))
                    .andExpect(status().isOk());
        }
    }
}