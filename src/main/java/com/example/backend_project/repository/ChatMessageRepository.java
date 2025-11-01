package com.example.backend_project.repository;

import com.example.backend_project.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findByFromUserAndToUserOrFromUserAndToUserOrderByTimestampAsc(
            String from1, String to1, String from2, String to2
    );

    List<ChatMessage> findDistinctByToUser(String toUser);
}
