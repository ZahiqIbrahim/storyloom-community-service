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
    public ResponseEntity<?> createRoom(@RequestBody createRoomReq request, @RequestHeader( "X-Authenticated-User") String user){
        return roomService.createRoom(request,user);
    }


    //delete room
    @DeleteMapping("/delete/{roomId}")
    public ResponseEntity<?> deleteRoom(@PathVariable String roomId, @RequestHeader( "X-Authenticated-User") String user){
        return roomService.deleteRoom(roomId,user);
    }


    //join room
    @PostMapping("/join/{roomId}")
    public ResponseEntity<?> joinRoom(@PathVariable String roomId, @RequestHeader( "X-Authenticated-User") String user){
        return roomService.joinRoom(roomId,user);
    }


    //leave room
    @PostMapping("/leave/{roomId}")
    public ResponseEntity<?> leaveRoom(@PathVariable String roomId, @RequestHeader( "X-Authenticated-User") String user){
        return roomService.leaveRoom(roomId,user);
    }


    //get my rooms (return rooms that user has joined)
    @GetMapping("/getMyRooms")
    public ResponseEntity<?> getMyRooms(@RequestHeader( "X-Authenticated-User") String user){
        return roomService.getMyRoom(user);
    }


    //get messages
    @GetMapping("/getMessages/{roomId}")
    public ResponseEntity<?> getMessages(@PathVariable String roomId, @RequestHeader( "X-Authenticated-User") String user){
        return roomService.getMessages(roomId,user);
    }

    //get room details
    @GetMapping("/getRoomDetails/{roomId}")
    public ResponseEntity<?> getRoomDetails(@PathVariable String roomId, @RequestHeader( "X-Authenticated-User") String user){
        return roomService.getRoomDetails(roomId,user);
    }

}
