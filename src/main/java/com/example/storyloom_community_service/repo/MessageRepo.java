package com.example.storyloom_community_service.repo;

import com.example.storyloom_community_service.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepo extends JpaRepository<Message, Long> {
}
