//package cn.tigger.activemq.config;
//
//import lombok.Data;
//import org.springframework.boot.context.properties.ConfigurationProperties;
//import org.springframework.stereotype.Component;
//
///**
// * active配置类
// *
// * @author tigger
// * 2022/10/28 13:49
// **/
//@Data
//@Component
//@ConfigurationProperties(prefix = "activemq")
//public class ActiveMqProperties {
//    //    private Consumer consumer;
//    //    private Producer producer;
//    private String url;
//    private String username = "admin";
//    private String password = "admin";
//    private Boolean openFlag = false;
//
//    @Data
//    private static class Consumer {
//
//        private String url;
//
//        private String username = "admin";
//
//        private String password = "admin";
//    }
//
//    @Data
//    private static class Producer {
//
//        private String url;
//
//        private String username = "admin";
//
//        private String password = "admin";
//    }
//
//
//}
