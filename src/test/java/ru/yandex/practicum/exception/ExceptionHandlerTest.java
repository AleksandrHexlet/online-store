//package ru.yandex.practicum.exception;
//
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.http.MediaType;
//import org.springframework.test.web.servlet.MockMvc;
//
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//@SpringBootTest
//@AutoConfigureMockMvc
//class ExceptionHandlerTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @Test
//    void testItemNotFoundException() throws Exception {
//        mockMvc.perform(get("/items/999"))
//                .andExpect(status().isNotFound());
//    }
//}
