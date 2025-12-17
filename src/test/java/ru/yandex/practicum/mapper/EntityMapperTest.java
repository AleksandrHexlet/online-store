//package ru.yandex.practicum.mapper;
//
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import ru.yandex.practicum.model.dto.ItemDto;
//import ru.yandex.practicum.model.entity.Item;
//import ru.yandex.practicum.service.mapper.EntityMapper;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//
//@SpringBootTest
//class EntityMapperTest {
//
//    @Autowired
//    private EntityMapper entityMapper;
//
//    @Test
//    void testToItemDto() {
//        Item item = Item.builder()
//                .id(1L)
//                .title("Test Item")
//                .description("Test Description")
//                .price(1000L)
//                .imgPath("/images/test.jpg")
//                .build();
//
//        ItemDto dto = entityMapper.toItemDto(item);
//
//        assertEquals(item.getId(), dto.getId());
//        assertEquals(item.getTitle(), dto.getTitle());
//        assertEquals(item.getPrice(), dto.getPrice());
//    }
//}
