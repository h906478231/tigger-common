package cn.tigger.im.core.ws;

import com.corundumstudio.socketio.Configuration;
import com.corundumstudio.socketio.SocketIOServer;
import com.corundumstudio.socketio.annotation.SpringAnnotationScanner;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

@Import(SpringAnnotationScanner.class)
@Slf4j
@org.springframework.context.annotation.Configuration
public class SocketConfig {


    @Bean(destroyMethod = "stop")
    public SocketIOServer socketIOServer() {
        Configuration config = new Configuration();
        config.setHostname("127.0.0.1");
        config.setPort(8081);

        SocketIOServer server = new SocketIOServer(config);
        server.addEventInterceptor((client, eventName, datas, ackRequest) -> {
            if (StringUtils.equals(eventName, "ping")) {
                log.info("Received ping event from client: " + datas);
                ackRequest.sendAckData("pong");
            }
        });

        return server;
    }

}