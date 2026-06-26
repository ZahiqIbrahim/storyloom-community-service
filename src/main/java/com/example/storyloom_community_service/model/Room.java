package com.example.storyloom_community_service.model;


import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String roomId;

    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Message> messages = new ArrayList<>();

    private LocalDateTime roomCreatedAt;

    private String owner;

    @Column(columnDefinition = "TEXT")
    private String roomDescription;

    @ElementCollection
    private List<String> members = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        roomCreatedAt = LocalDateTime.now();
    }

}
