package com.example.demo.service.impl;

import com.example.demo.dto.ItemRequestDTO;
import com.example.demo.dto.ItemResponseDTO;
import com.example.demo.mapper.ItemMapper;
import com.example.demo.model.Item;
import com.example.demo.repository.ItemRepository;
import com.example.demo.service.ItemService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
public class ItemServiceImpl implements ItemService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ItemRepository itemRepository;

    @Value("${app.kafka.topic}")
    private String topic;

    public ItemServiceImpl(KafkaTemplate<String, String> kafkaTemplate, ItemRepository itemRepository) {
        this.kafkaTemplate = kafkaTemplate;
        this.itemRepository = itemRepository;
    }

    @Override
    @SuppressWarnings("null")
    public ItemResponseDTO saveItem(ItemRequestDTO item) {
        Item itemModel = Item.builder()
                .id(UUID.randomUUID())
                .name(item.getName())
                .createdAt(LocalDateTime.now())
                .build();

        String message = "hello world: " + itemModel.getId();
        log.info("Sending Kafka message to topic '{}': {}", topic, message);
        kafkaTemplate.send(topic, message);

        itemRepository.save(itemModel);
        log.info("Item saved in memory with id '{}'", itemModel.getId());

        return ItemMapper.toItemResponseDTO(itemModel);
    }
}
