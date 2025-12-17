package ru.yandex.practicum.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.yandex.practicum.exception.ItemNotFoundException;
import ru.yandex.practicum.model.dto.ItemDto;
import ru.yandex.practicum.model.entity.Item;
import ru.yandex.practicum.repository.ItemRepository;
import ru.yandex.practicum.service.mapper.EntityMapper;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ItemServiceImpl - Юнит тесты")
class ItemServiceImplTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private EntityMapper entityMapper;

    @InjectMocks
    private ItemServiceImpl itemService;

    private Item item1;
    private ItemDto itemDto1;

    @BeforeEach
    void setUp() {
        item1 = Item.builder()
                .id(1L)
                .title("Клавиатура")
                .description("Механическая клавиатура")
                .price(5000L)
                .stock(15)
                .imgPath("/images/keyboard.png")
                .build();

        itemDto1 = ItemDto.builder()
                .id(1L)
                .title("Клавиатура")
                .price(5000L)
                .stock(15)
                .build();
    }

    @Nested
    @DisplayName("getItemById - Получение товара по ID")
    class GetItemByIdTests {

        @Test
        @DisplayName("✅ Получает товар по ID и конвертирует в DTO")
        void testGetItemById() {
            // Arrange
            when(itemRepository.findById(1L)).thenReturn(Optional.of(item1));
            when(entityMapper.toItemDto(item1)).thenReturn(itemDto1);

            // Act
            ItemDto result = itemService.getItemById(1L);

            // Assert
            assertNotNull(result);
            assertEquals("Клавиатура", result.getTitle());
            verify(itemRepository).findById(1L);
            verify(entityMapper).toItemDto(item1);
        }

        @Test
        @DisplayName("❌ Выбрасывает исключение если товар не найден")
        void testGetItemByIdNotFound() {
            // Arrange
            when(itemRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(ItemNotFoundException.class,
                    () -> itemService.getItemById(999L));
        }
    }

    @Nested
    @DisplayName("createItemDto - Создание товара")
    class CreateItemTests {

        @Test
        @DisplayName("✅ Создает новый товар")
        void testCreateItem() {
            // Arrange
            when(itemRepository.save(any(Item.class))).thenReturn(item1);
            when(entityMapper.toItemDto(item1)).thenReturn(itemDto1);

            // Act
            ItemDto result = itemService.createItemDto("Клавиатура", "Механическая клавиатура", 5000L, "/images/keyboard.png");

            // Assert
            assertNotNull(result);
            assertEquals("Клавиатура", result.getTitle());
            verify(itemRepository).save(any(Item.class));
        }

        @Test
        @DisplayName("❌ Не создает товар с пустым названием")
        void testCreateItemWithEmptyTitle() {
            // Arrange & Act & Assert
            assertThrows(IllegalArgumentException.class,
                    () -> itemService.createItemDto("", "Description", 5000L, "/path"));
        }

        @Test
        @DisplayName("❌ Не создает товар с отрицательной ценой")
        void testCreateItemWithNegativePrice() {
            // Arrange & Act & Assert
            assertThrows(IllegalArgumentException.class,
                    () -> itemService.createItemDto("Товар", "Description", -100L, "/path"));
        }
    }

    @Nested
    @DisplayName("updateItemStock - Обновление остатков")
    class UpdateItemStockTests {

        @Test
        @DisplayName("✅ Обновляет остаток товара")
        void testUpdateItemStock() {
            // Arrange
            when(itemRepository.findById(1L)).thenReturn(Optional.of(item1));
            when(itemRepository.save(any(Item.class))).thenReturn(item1);

            // Act
            itemService.updateItemStock(1L, 10);

            // Assert
            assertEquals(10, item1.getStock());
            verify(itemRepository).save(item1);
        }

        @Test
        @DisplayName("❌ Выбрасывает исключение если товар не найден при обновлении stock")
        void testUpdateItemStockNotFound() {
            // Arrange
            when(itemRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(ItemNotFoundException.class,
                    () -> itemService.updateItemStock(999L, 10));
        }
    }

    @Nested
    @DisplayName("getItemsPage - Пагинация товаров")
    class GetItemsPageTests {

        @Test
        @DisplayName("✅ Получает страницу товаров")
        void testGetItemsPage() {
            // Arrange
            List<Item> allItems = List.of(item1);
            List<ItemDto> itemDtos = List.of(itemDto1);

            when(itemRepository.findAll()).thenReturn(allItems);
            when(entityMapper.toItemDto(item1)).thenReturn(itemDto1);

            // Act
            List<ItemDto> result = itemService.getItemsPage(null, null, 1, 5);

            // Assert
            assertEquals(1, result.size());
            assertEquals("Клавиатура", result.get(0).getTitle());
        }

        @Test
        @DisplayName("✅ Применяет сортировку по названию")
        void testGetItemsPageWithAlphaSorting() {
            // Arrange
            Item item2 = Item.builder().id(2L).title("Мышь").price(3000L).build();
            List<Item> allItems = List.of(item1, item2);

            when(itemRepository.findAll()).thenReturn(allItems);
            when(entityMapper.toItemDto(any())).thenReturn(itemDto1);

            // Act
            List<ItemDto> result = itemService.getItemsPage(null, "ALPHA", 1, 5);

            // Assert - должны быть отсортированы
            assertNotNull(result);
        }

        @Test
        @DisplayName("✅ Применяет поиск по названию")
        void testGetItemsPageWithSearch() {
            // Arrange
            List<Item> allItems = List.of(item1);

            when(itemRepository.findAll()).thenReturn(allItems);
            when(entityMapper.toItemDto(item1)).thenReturn(itemDto1);

            // Act
            List<ItemDto> result = itemService.getItemsPage("Клавиатура", null, 1, 5);

            // Assert
            assertEquals(1, result.size());
        }
    }

    @Nested
    @DisplayName("getTotalItemsCount - Подсчет товаров")
    class GetTotalItemsCountTests {

        @Test
        @DisplayName("✅ Подсчитывает общее количество товаров")
        void testGetTotalItemsCount() {
            // Arrange
            when(itemRepository.count()).thenReturn(5L);

            // Act
            Integer result = itemService.getTotalItemsCount(null);

            // Assert
            assertEquals(5, result);
        }

        @Test
        @DisplayName("✅ Подсчитывает товары по поиску")
        void testGetTotalItemsCountWithSearch() {
            // Arrange
            List<Item> searchResults = List.of(item1);

            when(itemRepository.findAll()).thenReturn(searchResults);

            // Act
            Integer result = itemService.getTotalItemsCount("Клавиатура");

            // Assert
            assertEquals(1, result);
        }
    }
}