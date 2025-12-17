package ru.yandex.practicum.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.exception.ItemNotFoundException;
import ru.yandex.practicum.model.dto.ItemDto;
import ru.yandex.practicum.model.entity.Item;
import ru.yandex.practicum.repository.ItemRepository;
import ru.yandex.practicum.service.ItemService;
import ru.yandex.practicum.service.mapper.EntityMapper;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final EntityMapper entityMapper;

    @Override
    public ItemDto getItemById(Long id) {
        log.debug("Getting item by id: {}", id);
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Item not found with id: {}", id);
                    return new ItemNotFoundException("Item not found: " + id);
                });
        return entityMapper.toItemDto(item);
    }

    @Override
    public ItemDto createItemDto(String title, String description, Long price, String imgPath) {
        log.debug("Creating new item: title={}, price={}", title, price);
        Item item = Item.builder()
                .title(title)
                .description(description)
                .price(price)
                .imgPath(imgPath)
                .stock(0)
                .build();
        Item savedItem = itemRepository.save(item);
        log.info("Item created with id: {}", savedItem.getId());
        return entityMapper.toItemDto(savedItem);
    }

    @Override
    public void updateItemStock(Long itemId, Integer newStock) {
        log.debug("Updating stock for item {}: {}", itemId, newStock);
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ItemNotFoundException("Item not found: " + itemId));
        item.setStock(newStock);
        itemRepository.save(item);
        log.info("Stock updated for item {}: {}", itemId, newStock);
    }

    // ПАГИНАЦИЯ И СОРТИРОВКА
    @Override
    @Transactional(readOnly = true)
    public List<ItemDto> getItemsPage(String search, String sort, Integer pageNumber, Integer pageSize) {
        log.debug("Getting items page: search={}, sort={}, pageNumber={}, pageSize={}",
                search, sort, pageNumber, pageSize);

        // ШАГ 1: Валидация параметров
        if (pageNumber == null || pageNumber < 1) pageNumber = 1;
        if (pageSize == null || pageSize < 1) pageSize = 5;

        log.debug("Normalized pagination: pageNumber={}, pageSize={}", pageNumber, pageSize);

        // ШАГ 2: Получаем все товары (с поиском если нужно)
        List<Item> allItems;

        if (search != null && !search.trim().isEmpty()) {
            log.debug("Searching items by: {}", search);
            String searchLower = search.toLowerCase().trim();
            allItems = itemRepository.findAll().stream()
                    .filter(item -> item.getTitle().toLowerCase().contains(searchLower) ||
                            (item.getDescription() != null &&
                                    item.getDescription().toLowerCase().contains(searchLower)))
                    .collect(Collectors.toList());
            log.debug("Found {} items matching search '{}'", allItems.size(), search);
        } else {
            allItems = itemRepository.findAll();
            log.debug("Retrieved all items: {}", allItems.size());
        }

        // ШАГ 3: Сортируем
        if (sort != null && !sort.equals("NO")) {
            log.debug("Sorting items by: {}", sort);
            switch (sort) {
                case "ALPHA":
                    allItems.sort((a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle()));
                    log.debug("Sorted by title (A-Z)");
                    break;
                case "PRICE":
                    allItems.sort((a, b) -> Long.compare(a.getPrice(), b.getPrice()));
                    log.debug("Sorted by price (ascending)");
                    break;
                default:
                    log.debug("No sorting applied (sort={})", sort);
            }
        } else {
            log.debug("No sorting (sort=NO or null)");
        }

        // ШАГ 4: Применяем пагинацию
        int totalItems = allItems.size();
        int startIndex = (pageNumber - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalItems);

        log.debug("Pagination calculation: totalItems={}, startIndex={}, endIndex={}",
                totalItems, startIndex, endIndex);

        List<Item> pageItems;
        if (startIndex >= totalItems) {
            log.warn("Page number {} exceeds total pages. Returning empty list", pageNumber);
            pageItems = List.of();
        } else {
            pageItems = allItems.subList(startIndex, endIndex);
        }

        log.debug("Returning {} items for page {}", pageItems.size(), pageNumber);
        return pageItems.stream()
                .map(entityMapper::toItemDto)
                .collect(Collectors.toList());
    }

    // ✅ ВСПОМОГАТЕЛЬНЫЙ МЕТОД - СЧЕТ ТОВАРОВ
    @Override
    @Transactional(readOnly = true)
    public Integer getTotalItemsCount(String search) {
        log.debug("Getting total items count. Search: {}", search);

        if (search != null && !search.trim().isEmpty()) {
            String searchLower = search.toLowerCase().trim();
            long count = itemRepository.findAll().stream()
                    .filter(item -> item.getTitle().toLowerCase().contains(searchLower) ||
                            (item.getDescription() != null &&
                                    item.getDescription().toLowerCase().contains(searchLower)))
                    .count();
            log.debug("Found {} items matching search", count);
            return (int) count;
        } else {
            int count = (int) itemRepository.count();
            log.debug("Total items in database: {}", count);
            return count;
        }
    }

    // Старые методы - для совместимости
    @Override
    public List<ItemDto> getItemsSorted(String sort) {
        return getItemsPage(null, sort, 1, Integer.MAX_VALUE);
    }

    @Override
    public List<ItemDto> getItemsSortedAndSearched(String search, String sort) {
        return getItemsPage(search, sort, 1, Integer.MAX_VALUE);
    }
}
