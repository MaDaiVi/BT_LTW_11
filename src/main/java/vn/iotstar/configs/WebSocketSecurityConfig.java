package vn.iotstar.configs;

import java.security.Principal;
import java.util.List;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;

import lombok.RequiredArgsConstructor;
import vn.iotstar.services.ChatService;

@Configuration
@RequiredArgsConstructor
public class WebSocketSecurityConfig
        implements org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer {

    private final ChatService chatService;

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(webSocketAuthInterceptor());
    }

    private ChannelInterceptor webSocketAuthInterceptor() {

        return new ChannelInterceptor() {

            @Override
            public Message<?> preSend(
                    Message<?> message,
                    MessageChannel channel) {

                StompHeaderAccessor accessor =
                        MessageHeaderAccessor.getAccessor(
                                message, StompHeaderAccessor.class);

                if (accessor == null) {
                    return message;
                }

                StompCommand command = accessor.getCommand();

                if (StompCommand.CONNECT.equals(command)) {

                    Principal principal = accessor.getUser();

                    if (principal == null) {
                        throw new AccessDeniedException(
                                "Bạn cần đăng nhập trước khi kết nối chat");
                    }
                }

                if (StompCommand.SEND.equals(command)) {

                    Principal principal = accessor.getUser();
                    String destination = accessor.getDestination();

                    if (principal == null) {
                        throw new AccessDeniedException(
                                "Bạn chưa đăng nhập");
                    }

                    if (!"/app/chat.send".equals(destination)) {
                        throw new AccessDeniedException(
                                "Không được phép gửi đến destination này");
                    }
                }

                if (StompCommand.SUBSCRIBE.equals(command)) {

                    Principal principal = accessor.getUser();
                    String destination = accessor.getDestination();

                    if (principal == null || destination == null) {
                        throw new AccessDeniedException(
                                "Không được phép đăng ký nhận tin nhắn");
                    }

                    String prefix = "/user/queue/conversations/";

                    if (!destination.startsWith(prefix)) {
                        throw new AccessDeniedException(
                                "Destination không hợp lệ");
                    }

                    String idValue = destination.substring(prefix.length());

                    Long conversationId;

                    try {
                        conversationId = Long.parseLong(idValue);
                    } catch (NumberFormatException e) {
                        throw new AccessDeniedException(
                                "ID cuộc hội thoại không hợp lệ");
                    }

                    List<String> participants =
                            chatService.getParticipantUsernames(conversationId);

                    boolean isParticipant =
                            participants.contains(principal.getName());

                    if (!isParticipant) {
                        throw new AccessDeniedException(
                                "Bạn không có quyền truy cập cuộc hội thoại này");
                    }
                }

                return message;
            }
        };
    }
}