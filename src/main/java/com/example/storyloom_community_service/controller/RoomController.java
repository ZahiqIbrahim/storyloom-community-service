package com.example.storyloom_community_service.controller;

import com.example.storyloom_community_service.dto.createRoomReq;
import com.example.storyloom_community_service.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController()
@RequestMapping("/room")
public class RoomController {

    @Autowired
    private RoomService roomService;

    //create room
    @PostMapping("/create")
    public ResponseEntity<?> createRoom(@RequestBody createRoomReq request, @RequestHeader( "X-Authenticated-User") String owner){
        return roomService.createRoom(request,owner);
    }
    //delete room
    //join room
    //leave room
    //get my rooms
    //get messages
    //get room details


}
