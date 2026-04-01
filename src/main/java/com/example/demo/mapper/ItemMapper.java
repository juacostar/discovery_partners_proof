package com.example.demo.mapper;

import com.example.demo.dto.ItemResponseDTO;
import com.example.demo.model.Item;

public class ItemMapper {
    
    public static ItemResponseDTO toItemResponseDTO(Item item) {
        return ItemResponseDTO.builder()
            .id(item.getId().toString())
            .name(item.getName())
            .createdAt(item.getCreatedAt().toString())
            .build();
    }

}
