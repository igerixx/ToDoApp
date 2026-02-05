package com;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@WebMvcTest
public class ToDoTest {
    @Test
    public void init() {}

    @Autowired
    private MockMvc mockMvc;

//    @Test
//    public void homePageTest() {
//        mockMvc.perform(get("/").
//                andExpect()
//        )
//    }
}
