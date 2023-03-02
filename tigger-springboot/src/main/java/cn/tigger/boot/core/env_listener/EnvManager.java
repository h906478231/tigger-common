package cn.tigger.boot.core.env_listener;

import cn.tigger.boot.core.env_listener.exception.EnvException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 环境变量管理者
 *
 * @author tigger
 * 2023/3/2 16:25
 **/
@Component
public class EnvManager {

    @Autowired
    private List<EnvListener> listeners = new ArrayList<>();


    public void notice(ListenerParam param) {

        listeners.forEach(p -> {
            if (p.support(param)) {

                try {
                    p.notice(param);
                } catch (Exception e) {
                    if (!(e instanceof EnvException)) {
                        // TODO: 2023/3/2  触发回退效果
                    }
                    throw e;
                }
            }
        });
    }


}
