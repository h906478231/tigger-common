1. yml文件加载不存在 ConfigFileApplicationListener.loadForFileExtension()
   
```markdown
    原因: 项目pom.xml打包方式使用pom进行打包,不会加载类路径下的yml文件,在target/classes中不会存在对应的yml文件
    解决: 将项目的打包方式修改为jar
    <artifactId>tigger-springboot</artifactId>
    <groupId>cn.tigger</groupId>
    <version>1.0.0</version>
    <packaging>jar</packaging> √
    <packaging>pom</packaging> ×
```

2. 引入sharding-jdbc自动配置,SqlSessionFactory找不到报错
```markdown
    原因: 容器存在多个数据源,导致mybatis-plus的自动配置没有生效(只能存在一个数据源@ConditionalOnSingleCandidate(DataSource.class)),导致自动配置的SqlSessionFactory的BEAN没有加载
    解决: 去除多余的数据源DataSource,
    如:
        1.Druid的自动配置类 -> @SpringBootApplication(scanBasePackages = {"cn.tigger","cn.hutool"},exclude = DruidDataSourceAutoConfigure.class)
        2.自己项目内配置的数据源,如若依的动态数据源DynamicDataSource
```

