package cn.tigger.boot;

import cn.tigger.boot.spi.IEmailService;
import com.alibaba.fastjson.util.ServiceLoader;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.expression.BeanFactoryResolver;
import org.springframework.expression.Expression;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.util.Set;

/**
 * spring test
 *
 * @author tigger
 * 2023/2/15 17:46
 **/
@Slf4j
@SpringBootTest(classes = BootApplication.class)
public class SpringElApiTest {

    @Autowired
    private BeanFactory beanFactory;

    @Test
    void springSpelTest() {
        SpelExpressionParser parser = new SpelExpressionParser();
        StandardEvaluationContext context = new StandardEvaluationContext();
        context.setBeanResolver(new BeanFactoryResolver(beanFactory));
        Expression expression = parser.parseExpression("@bootApplication.getClass()");
        System.out.println("expression = " + expression.getValue(context));
    }


    @Test
    void spiServiceTest() {
        try {
            Set<IEmailService> load = ServiceLoader.load(IEmailService.class, Thread.currentThread().getContextClassLoader());
            System.out.println("load = " + load);
        } catch (Exception e) {
            e.printStackTrace();
        }


    }


}
