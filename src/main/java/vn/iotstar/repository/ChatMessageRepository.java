
package vn.iotstar.repository;

import vn.iotstar.entity.ChatMessage;
import vn.iotstar.entity.Conversation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

	List<ChatMessage> findByConversationOrderByCreatedAtAsc(Conversation conversation);

	long countByConversationAndIsReadFalse(Conversation conversation);
}
