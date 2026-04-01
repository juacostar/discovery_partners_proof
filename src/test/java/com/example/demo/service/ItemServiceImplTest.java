package com.example.demo.service;

import com.example.demo.dto.ItemRequestDTO;
import com.example.demo.dto.ItemResponseDTO;
import com.example.demo.model.Item;
import com.example.demo.repository.ItemRepository;
import com.example.demo.service.impl.ItemServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ItemServiceImplTest {

    @Mock
    KafkaTemplate<String, String> kafkaTemplate;

    @Mock
    ItemRepository itemRepository;

    ItemServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ItemServiceImpl(kafkaTemplate, itemRepository);
        ReflectionTestUtils.setField(service, "topic", "items-topic");
    }

    @Test
    void saveItem_returnsResponseWithSameName() {
        ItemRequestDTO request = ItemRequestDTO.builder().name("Laptop").build();

        ItemResponseDTO response = service.saveItem(request);

        assertThat(response.getName()).isEqualTo("Laptop");
        assertThat(response.getId()).isNotNull();
        assertThat(response.getCreatedAt()).isNotNull();
    }

    @Test
    @SuppressWarnings("null")
    void saveItem_sendsKafkaMessage() {
        ItemRequestDTO request = ItemRequestDTO.builder().name("Laptop").build();

        ItemResponseDTO response = service.saveItem(request);

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
        verify(kafkaTemplate).send(eq("items-topic"), messageCaptor.capture());
        assertThat(messageCaptor.getValue()).isEqualTo("hello world: " + response.getId());
    }

    @Test
    void saveItem_savesItemInRepository() {
        ItemRequestDTO request = ItemRequestDTO.builder().name("Laptop").build();

        service.saveItem(request);

        verify(itemRepository).save(any(Item.class));
    }
}
