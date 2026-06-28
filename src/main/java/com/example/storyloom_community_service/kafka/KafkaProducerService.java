package com.example.storyloom_community_service.kafka;

import com.example.storyloom_community_service.dto.ChatMessageEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {

    @Autowired
    private KafkaTemplate<String, ChatMessageEvent> kafkaTemplate;

    public void send(ChatMessageEvent event) {
        kafkaTemplate.send("chat-messages", event);
    }
}
