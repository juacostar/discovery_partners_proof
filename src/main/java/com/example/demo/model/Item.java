package com.example.demo.model;

import lombok.Data;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class Item {
    private UUID id;
    private String name;
    private LocalDateTime createdAt;


}
