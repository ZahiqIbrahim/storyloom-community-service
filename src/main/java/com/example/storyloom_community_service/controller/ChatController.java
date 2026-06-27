package com.example.storyloom_community_service.controller;


import com.example.storyloom_community_service.dto.MessageRequest;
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

    @MessageMapping("/chat/{roomId}")
    @Transactional
    public void handleMessage(
            @DestinationVariable String roomId,
            @Payload MessageRequest request, // Use a DTO instead of String
            Principal principal) {
        System.out.println("RECEIVED from " + principal.getName()
                + " for room " + roomId + ": " + request.getContent());

        String username = principal.getName();

        Room room = roomRepository.findByRoomId(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found"));

        if (!room.getMembers().contains(username)) {
            return;
        }

        Message message = new Message(principal.getName(), request.getContent());
        message.setRoom(room);
        messageRepository.save(message);

        System.out.println("BROADCASTING to /topic/room/" + roomId);

        messagingTemplate.convertAndSend("/topic/room/" + roomId, message);
    }

}
