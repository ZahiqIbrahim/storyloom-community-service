package com.example.storyloom_community_service.repo;

import com.example.storyloom_community_service.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepo extends JpaRepository<Room,Long> {

    Optional<Room> findByRoomId(String roomId);

    @Query("SELECT r FROM Room r JOIN r.members m WHERE m = :username")
    List<Room> findRoomsByMember(@Param("username") String username);


}
