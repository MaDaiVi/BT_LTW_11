package vn.iotstar.services.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import vn.iotstar.dto.ChatMessageDTO;
import vn.iotstar.entity.ChatMessage;
import vn.iotstar.entity.Conversation;
import vn.iotstar.entity.User;
import vn.iotstar.repository.ChatMessageRepository;
import vn.iotstar.repository.ConversationRepository;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.services.ChatService;

import vn.iotstar.dto.ConversationDTO;
import vn.iotstar.entity.Conversation;
import vn.iotstar.entity.ChatMessage;

@Service
@RequiredArgsConstructor
@Transactional
public class ChatServiceImpl implements ChatService {

    private final ConversationRepository conversationRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;

    @Override
    public Long createOrGetConversation(Long customerId) {

        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khách hàng"));

        return conversationRepository
                .findByCustomerAndStatus(customer, "OPEN")
                .map(Conversation::getId)
                .orElseGet(() -> {
                    Conversation conversation = new Conversation();

                    conversation.setCustomer(customer);
                    conversation.setStatus("OPEN");
                    conversation.setCreatedAt(LocalDateTime.now());
                    conversation.setUpdatedAt(LocalDateTime.now());

                    return conversationRepository.save(conversation).getId();
                });
    }

    @Override
    public ChatMessageDTO sendMessage(
            Long conversationId,
            Long senderId,
            String content) {

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy cuộc hội thoại"));

        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người gửi"));

        boolean isCustomer = Objects.equals(
                conversation.getCustomer().getId(), senderId);

        boolean isAssignedAdmin = conversation.getAdmin() != null
                && Objects.equals(conversation.getAdmin().getId(), senderId);

        if (!isCustomer && !isAssignedAdmin) {
            throw new AccessDeniedException(
                    "Bạn không có quyền gửi tin nhắn trong cuộc hội thoại này");
        }

        if (!"OPEN".equals(conversation.getStatus())) {
            throw new IllegalStateException("Cuộc hội thoại đã đóng");
        }

        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Nội dung tin nhắn không được để trống");
        }

        String messageContent = content.trim();

        if (messageContent.length() > 2000) {
            throw new IllegalArgumentException("Tin nhắn không được vượt quá 2000 ký tự");
        }

        ChatMessage message = new ChatMessage();
        message.setConversation(conversation);
        message.setSender(sender);
        message.setContent(messageContent);
        message.setCreatedAt(LocalDateTime.now());
        message.setRead(false);

        ChatMessage savedMessage = chatMessageRepository.save(message);

        conversation.setUpdatedAt(LocalDateTime.now());
        conversationRepository.save(conversation);

        return convertToDTO(savedMessage);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatMessageDTO> getMessages(
            Long conversationId,
            Long requesterId) {

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy cuộc hội thoại"));

        boolean isCustomer = Objects.equals(
                conversation.getCustomer().getId(), requesterId);

        boolean isAssignedAdmin = conversation.getAdmin() != null
                && Objects.equals(conversation.getAdmin().getId(), requesterId);

        if (!isCustomer && !isAssignedAdmin) {
            throw new AccessDeniedException(
                    "Bạn không có quyền xem cuộc hội thoại này");
        }

        return chatMessageRepository
                .findByConversationOrderByCreatedAtAsc(conversation)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    private ChatMessageDTO convertToDTO(ChatMessage message) {

        return new ChatMessageDTO(
                message.getId(),
                message.getConversation().getId(),
                message.getSender().getId(),
                message.getSender().getFullName(),
                message.getContent(),
                message.getCreatedAt(),
                message.isRead()
        );
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<String> getParticipantUsernames(Long conversationId) {

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy cuộc hội thoại"));

        List<String> usernames = new java.util.ArrayList<>();

        usernames.add(conversation.getCustomer().getUsername());

        if (conversation.getAdmin() != null) {
            usernames.add(conversation.getAdmin().getUsername());
        }

        return usernames;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ConversationDTO> getOpenConversations(Long adminId) {

        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy admin"));

        if (!"ADMIN".equals(admin.getRole().getName())) {
            throw new AccessDeniedException("Bạn không có quyền quản trị chat");
        }

        List<Conversation> conversations =
                conversationRepository.findByStatusOrderByUpdatedAtDesc("OPEN");

        return conversations.stream()
                .filter(conversation ->
                        conversation.getAdmin() == null
                        || Objects.equals(conversation.getAdmin().getId(), adminId))
                .map(conversation -> {

                    List<ChatMessage> messages =
                            chatMessageRepository
                                    .findByConversationOrderByCreatedAtAsc(conversation);

                    String lastMessage = messages.isEmpty()
                            ? ""
                            : messages.get(messages.size() - 1).getContent();

                    return new ConversationDTO(
                            conversation.getId(),
                            conversation.getCustomer().getId(),
                            conversation.getCustomer().getFullName(),
                            conversation.getAdmin() == null
                                    ? null : conversation.getAdmin().getId(),
                            conversation.getAdmin() == null
                                    ? null : conversation.getAdmin().getFullName(),
                            conversation.getStatus(),
                            lastMessage,
                            conversation.getUpdatedAt()
                    );
                })
                .toList();
    }

    @Override
    public void claimConversation(Long conversationId, Long adminId) {

        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy admin"));

        if (!"ADMIN".equals(admin.getRole().getName())) {
            throw new AccessDeniedException("Bạn không có quyền nhận cuộc hội thoại");
        }

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy cuộc hội thoại"));

        if (!"OPEN".equals(conversation.getStatus())) {
            throw new IllegalStateException("Cuộc hội thoại đã đóng");
        }

        if (conversation.getAdmin() != null
                && !Objects.equals(conversation.getAdmin().getId(), adminId)) {
            throw new IllegalStateException(
                    "Cuộc hội thoại đã được admin khác nhận");
        }

        conversation.setAdmin(admin);
        conversation.setUpdatedAt(LocalDateTime.now());

        conversationRepository.save(conversation);
    }
}