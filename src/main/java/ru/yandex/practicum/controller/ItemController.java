package ru.yandex.practicum.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.yandex.practicum.model.dto.ItemDto;
import ru.yandex.practicum.service.ItemService;

import java.util.List;
import java.util.Optional;

/**
 * Контроллер товаров
 */
@Slf4j
@Controller
@RequestMapping("/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    /**
     * Получить все товары с сортировкой и поиском
     */
    @GetMapping
    public String getAllItems(
            @RequestParam(required = false) String search,
            @RequestParam(required = false, defaultValue = "NO") String sort,
            @RequestParam(required = false, defaultValue = "1") Integer pageNumber,
            @RequestParam(required = false, defaultValue = "5") Integer pageSize,
            Model model) {

        log.info("========== GET /items ==========");
        log.info("Parameters: search='{}', sort='{}', pageNumber={}, pageSize={}",
                search, sort, pageNumber, pageSize);

        try {
            if (pageNumber == null || pageNumber < 1) pageNumber = 1;
            if (pageSize == null || pageSize < 1) pageSize = 5;

            log.debug("Normalized: pageNumber={}, pageSize={}", pageNumber, pageSize);

            List<ItemDto> items = itemService.getItemsPage(search, sort, pageNumber, pageSize);
            log.debug("Retrieved {} items for page {}", items.size(), pageNumber);

            Integer totalItems = itemService.getTotalItemsCount(search);
            Integer totalPages = (totalItems + pageSize - 1) / pageSize;

            log.debug("Total items: {}, Total pages: {}", totalItems, totalPages);

            model.addAttribute("items", items);
            model.addAttribute("currentSearch", search != null ? search : "");
            model.addAttribute("currentSort", sort);
            model.addAttribute("pageNumber", pageNumber);
            model.addAttribute("pageSize", pageSize);
            model.addAttribute("totalPages", totalPages);
            model.addAttribute("totalItems", totalItems);

            int startItem = (pageNumber - 1) * pageSize + 1;
            int endItem = Math.min(pageNumber * pageSize, totalItems);
            model.addAttribute("startItem", startItem);
            model.addAttribute("endItem", endItem);

            log.debug("Model attributes set: items={}, totalPages={}, currentPage={}",
                    items.size(), totalPages, pageNumber);

        } catch (Exception e) {
            log.error("Error loading items: {}", e.getMessage(), e);
            model.addAttribute("items", List.of());
            model.addAttribute("error", "Ошибка загрузки товаров: " + e.getMessage());
            model.addAttribute("pageNumber", pageNumber);
            model.addAttribute("pageSize", pageSize);
            model.addAttribute("totalPages", 1);
            model.addAttribute("totalItems", 0);
        }

        log.info("========== GET /items completed ==========");
        return "items";
    }

    /**
     * Форма добавления нового товара
     */
    @GetMapping("/new")
    public String showCreateForm() {
        log.debug("Showing create item form");
        return "add-item";
    }

    /**
     * Создать новый товар
     */
    @PostMapping("/create")
    public String createItem(
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam Long price,
            @RequestParam(required = false) String imgPath,
            RedirectAttributes redirectAttributes) {

        log.info("Creating new item - title: {}, price: {}", title, price);

        try {
            if (title == null || title.trim().isEmpty()) {
                log.warn("Item title is empty");
                redirectAttributes.addFlashAttribute("error", "Название товара не может быть пустым");
                return "redirect:/items/new";
            }

            if (price == null || price < 0) {
                log.warn("Item price is invalid: {}", price);
                redirectAttributes.addFlashAttribute("error", "Цена не может быть отрицательной");
                return "redirect:/items/new";
            }

            String finalImgPath = (imgPath == null || imgPath.trim().isEmpty())
                    ? "/static/images/default.png"
                    : imgPath;

            ItemDto newItem = itemService.createItemDto(title, description, price, finalImgPath);
            log.info("Item created successfully with id: {}", newItem.getId());
            redirectAttributes.addFlashAttribute("message", "Товар успешно добавлен!");
            return "redirect:/items/" + newItem.getId();

        } catch (IllegalArgumentException e) {
            log.error("Validation error: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Ошибка валидации: " + e.getMessage());
            return "redirect:/items/new";
        } catch (Exception e) {
            log.error("Error creating item: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Ошибка при создании товара");
            return "redirect:/items/new";
        }
    }

    /**
     * Получить товар по ID
     *
     * @param id item id
     */
    @GetMapping("/{id}")
    public String getItemById(@PathVariable Long id, Model model) {
        log.debug("Getting item details for id: {}", id);
        try {
            ItemDto item = itemService.getItemById(id);
            model.addAttribute("item", item);
            log.debug("Item found: {}", item.getTitle());
        } catch (Exception e) {
            log.error("Error loading item {}: {}", id, e.getMessage(), e);
            model.addAttribute("error", "Товар не найден");
        }
        return "item-detail";
    }

    /**
     * УСТАНОВКА КОЛИЧЕСТВА ТОВАРА (POST)
     *
     * @param id                 item id
     * @param newStock           новое  количество
     * @param redirectAttributes flash атрибуты
     */
    @PostMapping("/{id}/set-stock")
    public String setStock(
            @PathVariable Long id,
            @RequestParam(value = "newStock", required = true) Integer newStock,
            RedirectAttributes redirectAttributes) {

        log.info("Setting stock for item {} to: {}", id, newStock);

        if (newStock == null || newStock < 0) {
            log.warn("Invalid stock value: {}", newStock);
            redirectAttributes.addFlashAttribute("error", "Количество не может быть отрицательным");
            return "redirect:/items/" + id;
        }

        try {
            itemService.updateItemStock(id, newStock);
            log.info("Stock set for item {}: {}", id, newStock);
            redirectAttributes.addFlashAttribute("message", "Запас товара установлен: " + newStock + " шт.");
        } catch (Exception e) {
            log.error("Error setting stock for item {}: {}", id, e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Ошибка при установке запаса: " + e.getMessage());
        }

        return "redirect:/items/" + id;
    }

    /**
     * Увеличить количество товара на N единиц
     *
     * @param id                 item id
     * @param quantity           количество
     * @param redirectAttributes flash атрибуты
     * @return
     */
    @PostMapping("/{id}/increase-stock")
    public String increaseStock(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Integer quantity,
            RedirectAttributes redirectAttributes) {

        log.info("Increasing stock for item {} by {}", id, quantity);

        if (quantity == null || quantity <= 0) {
            log.warn("Invalid quantity: {}", quantity);
            redirectAttributes.addFlashAttribute("error", "Количество должно быть положительным");
            return "redirect:/items/" + id;
        }

        try {
            Optional<ItemDto> itemOpt = Optional.ofNullable(itemService.getItemById(id));
            if (itemOpt.isPresent()) {
                ItemDto item = itemOpt.get();
                Integer newStock = (item.getStock() != null ? item.getStock() : 0) + quantity;
                itemService.updateItemStock(id, newStock);
                log.info("Stock increased for item {}: new stock = {}", id, newStock);
                redirectAttributes.addFlashAttribute("message", "Запас товара увеличен на " + quantity + " шт. Всего: " + newStock + " шт.");
            }
        } catch (Exception e) {
            log.error("Error increasing stock: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Ошибка при увеличении запаса");
        }

        return "redirect:/items/" + id;
    }
}
