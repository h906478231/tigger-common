package cn.tigger.boot;

import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.session.SqlSessionManager;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Class Description
 * <p>
 * Created by cgq on 2017/2/28.
 */
@Slf4j
@Component
public class StartCheckListener implements ApplicationListener<ContextRefreshedEvent>, ApplicationContextAware {

    private ApplicationContext applicationContext;

    @Override
    public void onApplicationEvent(ContextRefreshedEvent contextRefreshedEvent) {
        // 校验mysql
        checkMysql();

    }

    private void checkMysql() {

        String[] beanNamesForType = applicationContext.getBeanNamesForType(DataSource.class);
        for (String dataSourceName : beanNamesForType) {
            try {
                Connection connection = applicationContext.getBean(dataSourceName, DataSource.class).getConnection();
                if (connection == null) {
                    throw new RuntimeException("mysql连接为空");
                }
            } catch (SQLException e) {
                log.error("mysql数据源初始化错误, beanName: {}", dataSourceName);
                throw new RuntimeException(e.getMessage());
            }
        }
        log.info("校验mysql成功!!!");
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }
}
