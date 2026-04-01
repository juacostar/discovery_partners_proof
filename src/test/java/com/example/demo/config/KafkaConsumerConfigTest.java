package com.example.demo.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThatCode;

@ExtendWith(MockitoExtension.class)
class KafkaConsumerConfigTest {

    KafkaConsumerConfig consumer = new KafkaConsumerConfig();

    @Test
    @SuppressWarnings("null")
    void listen_logsMessageWithoutThrowing() {
        ReflectionTestUtils.setField(consumer, "topic", "items-topic");

        assertThatCode(() -> consumer.listen("hello world: some-uuid"))
                .doesNotThrowAnyException();
    }

    @Test
    @SuppressWarnings("null")
    void listen_handlesEmptyMessage() {
        ReflectionTestUtils.setField(consumer, "topic", "items-topic");

        assertThatCode(() -> consumer.listen(""))
                .doesNotThrowAnyException();
    }
}
