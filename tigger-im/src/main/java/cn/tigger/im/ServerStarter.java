package cn.tigger.im;

import com.corundumstudio.socketio.SocketIOServer;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;

/**
 * @author tigger
 * 2023/6/16 9:35
 **/
@AllArgsConstructor
@Slf4j
@Component
public class ServerStarter implements ApplicationListener<ContextRefreshedEvent> {

    private final SocketIOServer server;

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // 启动socket.io服务,
        server.start();
    }
}
