package com.example.demo.service;

import com.example.demo.dto.ItemRequestDTO;
import com.example.demo.dto.ItemResponseDTO;

public interface ItemService {
    ItemResponseDTO saveItem(ItemRequestDTO item);


}
