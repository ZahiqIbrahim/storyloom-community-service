package com.example.storyloom_community_service.kafka;

import com.example.storyloom_community_service.dto.ChatMessageEvent;
import com.example.storyloom_community_service.model.Message;
import com.example.storyloom_community_service.model.Room;
import com.example.storyloom_community_service.repo.MessageRepo;
import com.example.storyloom_community_service.repo.RoomRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {

    @Autowired
    private MessageRepo messageRepository;

    @Autowired
    private RoomRepo roomRepository;

    @KafkaListener(topics = "chat-messages", groupId = "community-service-group")
    public void consume(ChatMessageEvent event) {

        Room room = roomRepository.findByRoomId(event.getRoomId())
                .orElseThrow(() -> new RuntimeException("Room not found"));

        Message message = new Message(event.getSender(), event.getContent());
        message.setRoom(room);

        messageRepository.save(message);
    }
}
