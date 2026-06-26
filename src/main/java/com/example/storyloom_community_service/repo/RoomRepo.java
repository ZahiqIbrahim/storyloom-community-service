package com.example.storyloom_community_service.repo;

import com.example.storyloom_community_service.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoomRepo extends JpaRepository<Room,Long> {

    Optional<Room> findByRoomId(String roomId);

}
