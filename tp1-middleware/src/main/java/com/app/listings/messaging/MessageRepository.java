package com.app.listings.messaging;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MessageRepository extends JpaRepository<MessageEntity, UUID> {

    @Query("""
            SELECT m
            FROM MessageEntity m
            WHERE m.listingId = :listingId
              AND (m.fromUserId = :userId OR m.toUserId = :userId)
            ORDER BY m.sentAt ASC
            """)
    List<MessageEntity> findThread(
            @Param("listingId") Long listingId,
            @Param("userId") Long userId
    );
}