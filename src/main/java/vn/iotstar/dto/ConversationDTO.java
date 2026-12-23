package vn.iotstar.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConversationDTO {

    private Long id;
    private Long customerId;
    private String customerName;
    private Long adminId;
    private String adminName;
    private String status;
    private String lastMessage;
    private LocalDateTime updatedAt;
}