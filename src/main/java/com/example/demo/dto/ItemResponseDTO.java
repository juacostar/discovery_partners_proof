package com.example.demo.dto;

import lombok.Data;
import lombok.Builder;

@Data
@Builder
public class ItemResponseDTO {
    private String id;
    private String name;
    private String createdAt;
}
