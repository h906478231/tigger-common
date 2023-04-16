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
        StandardEvaluationContext context = new StandardEvaluationContext();
        context.setBeanResolver(new BeanFactoryResolver(beanFactory));

        SpelExpressionParser parser = new SpelExpressionParser();
        Expression expression = parser.parseExpression("@bootApplication.getClass()");
        Expression expression1 = parser.parseExpression("@cn.tigger.boot.domin.entity.enums.DeleteEnum@IS_DELETE_YES.code");
        System.out.println("expression = " + expression.getValue(context));
        System.out.println("expression1 = " + expression1.getValue(context));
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
