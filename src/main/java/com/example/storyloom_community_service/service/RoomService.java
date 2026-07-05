package com.example.storyloom_community_service.service;

import com.example.storyloom_community_service.dto.createRoomReq;
import com.example.storyloom_community_service.model.Message;
import com.example.storyloom_community_service.model.Room;
import com.example.storyloom_community_service.repo.RoomRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RoomService {

    @Autowired
    private RoomRepo roomRepo;

    public ResponseEntity<?> createRoom(createRoomReq request, String owner) {

        try {
            Optional<Room> roomDb = roomRepo.findByRoomId(request.getRoomId());

            if (!roomDb.isEmpty()) {
                throw new RuntimeException("Room Already Exists");
            }

            Room room = new Room();

            room.setOwner(owner);
            room.setRoomId(request.getRoomId());
            room.setRoomDescription(request.getRoomDescription());
            room.getMembers().add(owner);

            return ResponseEntity.ok(roomRepo.save(room));

        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }

    public ResponseEntity<?> deleteRoom(String roomId, String user) {

        try {
            Room room = roomRepo.findByRoomId(roomId).orElseThrow(() -> new RuntimeException("Room Not Found!"));

            String owner = room.getOwner();

            if (!owner.equals(user)) {
                throw new RuntimeException("Only admin can delete the room");
            }

            roomRepo.delete(room);

            return ResponseEntity.ok("Room Deleted!");
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    public ResponseEntity<?> joinRoom(String roomId, String user) {

        try {
            Room room = roomRepo.findByRoomId(roomId).orElseThrow(()-> new RuntimeException("Room Not Found!"));

            // check if user already exists in the room
            if (room.getMembers().contains(user)) {
                throw new RuntimeException("User already exists in the room");
            }

            room.getMembers().add(user);
            roomRepo.save(room);
            return ResponseEntity.ok("Member added!");
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }


    public ResponseEntity<?> leaveRoom(String roomId, String user) {

        try {
            Room room = roomRepo.findByRoomId(roomId).orElseThrow(() -> new RuntimeException("Room Not Found!"));
            // check if user exists in the room
            if (!room.getMembers().contains(user)) {
                throw new RuntimeException("User is not a member of this room");
            }

            room.getMembers().remove(user);
            roomRepo.save(room);
            return ResponseEntity.ok("Member removed from the room!");
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }


    }

    public ResponseEntity<?> getMyRoom(String user) {

        try{
            List<Room> joinedRooms = roomRepo.findRoomsByMember(user);
            return ResponseEntity.ok(joinedRooms);
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }

    public ResponseEntity<?> getMessages(String roomId, String user) {

        try {
            Room room = roomRepo.findByRoomId(roomId).orElseThrow(() -> new RuntimeException("Room Not Found!"));
            List<Message> messages = room.getMessages();
            return ResponseEntity.ok(messages);
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    public ResponseEntity<?> getRoomDetails(String roomId, String user) {

        try {
            Room room = roomRepo.findByRoomId(roomId).orElseThrow(() -> new RuntimeException("Room Not Found!"));

            return ResponseEntity.ok(room);
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
