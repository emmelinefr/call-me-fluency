package dev.alexandraemmeline.call_me_fluency.Infrastructure.Gateway;

import dev.alexandraemmeline.call_me_fluency.Core.Domains.UserDomain;
import dev.alexandraemmeline.call_me_fluency.Core.Exceptions.UserNotFoundException;
import dev.alexandraemmeline.call_me_fluency.Core.Gateway.NotificationGateway;
import dev.alexandraemmeline.call_me_fluency.Core.Gateway.UserRepositoryGateway;
import dev.alexandraemmeline.call_me_fluency.Infrastructure.WebSocket.WebSocketSessionRegistry;
import org.springframework.stereotype.Component;

@Component
public class WebSocketNotificationGatewayImpl implements NotificationGateway {

    private final UserRepositoryGateway userRepositoryGateway;
    private final WebSocketSessionRegistry webSocketSessionRegistry;

    public WebSocketNotificationGatewayImpl(UserRepositoryGateway userRepositoryGateway, WebSocketSessionRegistry webSocketSessionRegistry) {
        this.userRepositoryGateway = userRepositoryGateway;
        this.webSocketSessionRegistry = webSocketSessionRegistry;
    }

    @Override
    public void notifyUser(Long userId, String message) {
        UserDomain user = userRepositoryGateway.findById(userId)
                .orElseThrow(() -> new UserNotFoundException());

        String email = user.getEmail();

        webSocketSessionRegistry.sendMessageToUser(email, message);
    }
}
