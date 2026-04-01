package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ItemRequestDTO {

    @NotBlank(message = "El campo 'name' no puede ser nulo ni estar en blanco")
    private String name;

}
