package vn.iotstar.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import vn.iotstar.dto.ChatMessageDTO;
import vn.iotstar.security.CustomUserDetails;
import vn.iotstar.services.ChatService;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/conversations")
    public ResponseEntity<Long> createConversation(
            Authentication authentication) {

        CustomUserDetails user = getCurrentUser(authentication);

        if (isAdmin(user)) {
            throw new AccessDeniedException(
                    "Admin không thể tạo cuộc hội thoại với tư cách khách hàng");
        }

        Long conversationId =
                chatService.createOrGetConversation(user.getId());

        return ResponseEntity.ok(conversationId);
    }

    @GetMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<List<ChatMessageDTO>> getMessages(
            @PathVariable Long conversationId,
            Authentication authentication) {

        CustomUserDetails user = getCurrentUser(authentication);

        List<ChatMessageDTO> messages =
                chatService.getMessages(conversationId, user.getId());

        return ResponseEntity.ok(messages);
    }

    private CustomUserDetails getCurrentUser(
            Authentication authentication) {

        if (authentication == null
                || !(authentication.getPrincipal() instanceof CustomUserDetails)) {
            throw new AccessDeniedException("Bạn chưa đăng nhập");
        }

        return (CustomUserDetails) authentication.getPrincipal();
    }

    private boolean isAdmin(CustomUserDetails user) {
        String role = user.getRole();

        return role != null
                && (role.equals("ADMIN") || role.equals("ROLE_ADMIN"));
    }
    
    @GetMapping("/me")
    public ResponseEntity<Long> getCurrentUserId(
            Authentication authentication) {

        CustomUserDetails user = getCurrentUser(authentication);

        return ResponseEntity.ok(user.getId());
    }
    
    @GetMapping("/admin/conversations")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<vn.iotstar.dto.ConversationDTO>> getAdminConversations(
            Authentication authentication) {

        CustomUserDetails user = getCurrentUser(authentication);

        return ResponseEntity.ok(
                chatService.getOpenConversations(user.getId())
        );
    }

    @PostMapping("/admin/conversations/{conversationId}/claim")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> claimConversation(
            @PathVariable Long conversationId,
            Authentication authentication) {

        CustomUserDetails user = getCurrentUser(authentication);

        chatService.claimConversation(conversationId, user.getId());

        return ResponseEntity.ok("Đã nhận cuộc hội thoại");
    }
}