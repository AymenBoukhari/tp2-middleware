package com.app.listings.messaging;

import java.util.List;

import org.springframework.security.core.Authentication;

public interface MessageService {

    MessageResponse send(Long listingId, MessageRequest request, Authentication authentication);

    List<MessageView> findThread(Long listingId, Authentication authentication);
}