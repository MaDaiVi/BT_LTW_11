package vn.iotstar.services;

import java.util.List;

import vn.iotstar.dto.ChatMessageDTO;
import vn.iotstar.dto.ConversationDTO;
public interface ChatService {

    Long createOrGetConversation(Long customerId);

    ChatMessageDTO sendMessage(Long conversationId, Long senderId, String content);

    List<ChatMessageDTO> getMessages(Long conversationId, Long requesterId);
    
    List<String> getParticipantUsernames(Long conversationId);
    
    List<ConversationDTO> getOpenConversations(Long adminId);

    void claimConversation(Long conversationId, Long adminId);
}