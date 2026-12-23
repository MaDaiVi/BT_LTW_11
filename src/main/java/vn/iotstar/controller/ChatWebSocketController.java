package vn.iotstar.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;

import lombok.RequiredArgsConstructor;
import vn.iotstar.dto.ChatMessageDTO;
import vn.iotstar.dto.SendMessageRequest;
import vn.iotstar.entity.User;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.services.ChatService;

@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final ChatService chatService;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.send")
    public void sendMessage(
            @Payload SendMessageRequest request,
            Principal principal) {

        if (principal == null) {
            throw new AccessDeniedException("Bạn chưa đăng nhập");
        }

        User sender = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new AccessDeniedException(
                        "Không tìm thấy tài khoản đang đăng nhập"));

        ChatMessageDTO message = chatService.sendMessage(
                request.getConversationId(),
                sender.getId(),
                request.getContent()
        );

        List<String> participants = chatService.getParticipantUsernames(
                request.getConversationId()
        );

        for (String username : participants) {
            messagingTemplate.convertAndSendToUser(
                    username,
                    "/queue/conversations/" + request.getConversationId(),
                    message
            );
        }
    }
}