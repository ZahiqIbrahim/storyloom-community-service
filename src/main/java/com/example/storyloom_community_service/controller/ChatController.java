package com.example.storyloom_community_service.controller;


import com.example.storyloom_community_service.dto.ChatMessageEvent;
import com.example.storyloom_community_service.dto.MessageRequest;
import com.example.storyloom_community_service.kafka.KafkaProducerService;
import com.example.storyloom_community_service.model.Message;
import com.example.storyloom_community_service.model.Room;
import com.example.storyloom_community_service.repo.MessageRepo;
import com.example.storyloom_community_service.repo.RoomRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import java.security.Principal;

@Controller
public class ChatController {
    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private RoomRepo roomRepository;

    @Autowired
    private MessageRepo messageRepository;

    @Autowired
    private KafkaProducerService kafkaProducer;

    @MessageMapping("/chat/{roomId}")
    @Transactional
    public void handleMessage(
            @DestinationVariable String roomId,
            @Payload MessageRequest request, // Use a DTO instead of String
            Principal principal) {

        String username = principal.getName();

        Room room = roomRepository.findByRoomId(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found"));

        if (!room.getMembers().contains(username)) {
            return;
        }

        //  Create Kafka Event
        ChatMessageEvent event = new ChatMessageEvent(roomId,username, request.getContent());


        //  Send to Kafka
        kafkaProducer.send(event);

        messagingTemplate.convertAndSend("/topic/room/" + roomId, event);
    }

}
