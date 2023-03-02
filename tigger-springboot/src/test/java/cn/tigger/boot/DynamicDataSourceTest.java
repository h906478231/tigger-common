package cn.tigger.boot;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.expression.BeanFactoryResolver;
import org.springframework.expression.Expression;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

/**
 * spring test
 *
 * @author tigger
 * 2023/2/15 17:46
 **/
@Slf4j
@SpringBootTest(classes = BootApplication.class)
public class DynamicDataSourceTest {

    @Autowired
    private BeanFactory beanFactory;

    @Test
    void dynamicDataSourceTest() {
        SpelExpressionParser parser = new SpelExpressionParser();
        StandardEvaluationContext context = new StandardEvaluationContext();
        context.setBeanResolver(new BeanFactoryResolver(beanFactory));
        Expression expression = parser.parseExpression("@bootApplication.getClass()");
        System.out.println("expression = " + expression.getValue(context));
    }

}
