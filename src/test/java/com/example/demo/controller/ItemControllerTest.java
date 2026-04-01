package com.example.demo.controller;

import com.example.demo.dto.ItemRequestDTO;
import com.example.demo.dto.ItemResponseDTO;
import com.example.demo.service.ItemService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ItemController.class)
class ItemControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    ItemService itemService;

    @Test
    @SuppressWarnings("null")
    void createItem_returnsOk() throws Exception {
        ItemRequestDTO request = ItemRequestDTO.builder().name("Test Item").build();
        ItemResponseDTO response = ItemResponseDTO.builder()
                .id("123e4567-e89b-12d3-a456-426614174000")
                .name("Test Item")
                .createdAt("2024-01-01T00:00:00")
                .build();

        when(itemService.saveItem(any())).thenReturn(response);

        mockMvc.perform(post("/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(response.getId()))
                .andExpect(jsonPath("$.name").value(response.getName()));
    }

    @Test
    @SuppressWarnings("null")
    void createItem_whenNameIsBlank_returns400() throws Exception {
        ItemRequestDTO request = ItemRequestDTO.builder().name("").build();

        mockMvc.perform(post("/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0]").value(
                        "name: El campo 'name' no puede ser nulo ni estar en blanco"));
    }

    @Test
    @SuppressWarnings("null")
    void createItem_whenNameIsNull_returns400() throws Exception {
        mockMvc.perform(post("/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": null}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0]").value(
                        "name: El campo 'name' no puede ser nulo ni estar en blanco"));
    }
}
