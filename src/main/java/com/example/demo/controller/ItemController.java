package com.example.demo.controller;

import com.example.demo.dto.ItemRequestDTO;
import com.example.demo.dto.ItemResponseDTO;
import com.example.demo.service.ItemService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @PostMapping
    public ResponseEntity<ItemResponseDTO> createItem(@Valid @RequestBody ItemRequestDTO request) {
        log.info("POST /items - request: {}", request);
        ItemResponseDTO response = itemService.saveItem(request);
        log.info("POST /items - response: {}", response);
        return ResponseEntity.ok(response);
    }
}
