//package ru.yandex.practicum.service;
//
//import ru.yandex.practicum.model.dto.ItemDto;
//import ru.yandex.practicum.model.entity.Item;
//import ru.yandex.practicum.util.ItemSort;
//
//import java.util.List;
//
//public interface ItemService {
//    List<Item> getAllItems();
//
//    List<ItemDto> getAllItemsDto();
//
//    Item getItemById(Long id);
//
//    ItemDto getItemDtoById(Long id);
//
//    List<ItemDto> searchItems(String query);
//
//    List<ItemDto> getItemsSorted(ItemSort sort);
//
//    List<ItemDto> getItemsSortedAndSearched(String search, ItemSort sort);
//
//    Item createItem(String title, String description, Long price, String imgPath);
//
//    ItemDto createItemDto(String title, String description, Long price, String imgPath);
//}



package ru.yandex.practicum.service;

import ru.yandex.practicum.model.dto.ItemDto;
import java.util.List;

public interface ItemService {
    ItemDto getItemById(Long id);
    ItemDto createItemDto(String title, String description, Long price, String imgPath);
    void updateItemStock(Long itemId, Integer newStock);

    //  для пагинации и сортировки
    List<ItemDto> getItemsPage(String search, String sort, Integer pageNumber, Integer pageSize);
    Integer getTotalItemsCount(String search);

    List<ItemDto> getItemsSorted(String sort);
    List<ItemDto> getItemsSortedAndSearched(String search, String sort);
}
