package vn.iotstar.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SendMessageRequest {

    private Long conversationId;
    private String content;
}