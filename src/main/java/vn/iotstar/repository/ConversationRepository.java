
package vn.iotstar.repository;

import vn.iotstar.entity.Conversation;
import vn.iotstar.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {

	Optional<Conversation> findByCustomerAndStatus(User customer, String status);

	List<Conversation> findByCustomerOrderByUpdatedAtDesc(User customer);

	List<Conversation> findByAdminOrderByUpdatedAtDesc(User admin);

	List<Conversation> findByStatusOrderByUpdatedAtDesc(String status);
}
