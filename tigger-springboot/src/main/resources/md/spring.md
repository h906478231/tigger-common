1. 如何创建一个bean

> 注入未标识自动注入的字段,通过set的方式,如mybatis的mapper工厂bean

```java
CustomerMapper
        ->customerMapper->populateBean()->autowireByType()找到属性自动注入,没有require标识则忽略
        propertyNames.for{
        如:sqlSessionFactory->resolveDependency()->doResolveDependency()
        ->findAutowireCandidates()
        ->BeanFactoryUtils.beanNamesForTypeIncludingAncestors()
        if(==null){
        抛出异常
        }else{
        ->resolveCandidate()->getBean()->是一个FactoryMethod->instantiateUsingFactoryMethod()->获取到Bean实体
        }

        }

        BeanFactoryUtils.beanNamesForTypeIncludingAncestors()的解析
        ->getBeanNamesForType()->doGetBeanNamesForType()->beanDefinitionNames.for{}

```

# 执行流程

1.BeanFactoryPostProcessor parser reader

2.BeanPostProcessor 1)几大类型 2) 执行流程 1.从beanDefinitionNames中获取BeanPostProcessor类型的bean

# bean注册

1. ImportBeanDefinitionRegistrar
2. BeanDefinitionParser

1. ForestAutoConfiguration
2. ForestConfiguration
3. ForestBeanRegister
4. ForestConfigurationBeanDefinitionParser
5. ForestClientBeanDefinitionParser

## 扫描(scan)解析(parse)加载(load)beanDefinition,以Forest框架为例子
1. 主启动类上标注了@ForestScan
2. spring解析(parse)and  加载(load)的时候发现主启动类存在@ForestScan注解且里面包含了@import注解,则**实例化**@import指定的类,并设置到主启动类(ConfigurationClass)的importBeanDefinitionRegistrars属性上
3. 处理ConfigurationClass,然后执行ForestScannerRegister(实现了ImportBeanDefinitionRegistrar)的registerBeanDefinitions()方法
4. ForestScannerRegister
   @Import({ForestScannerRegister.class})由@ForestScan注解导入
   bean加载时机: ImportBeanDefinitionRegistrar, 属于bean工厂的后置处理,再处理configurationClass的时候加载
   作用: 保存扫描包路径
5. ForestBeanRegister 
   @Bean导入
   bean加载时机: BeanPostProcessor, **bean的后置处理器的时候加载**
   作用: 
        1)配置全局ForestConfiguration
        2)根据ForestScannerRegister指定的包路径,注册包下的bean
        3)对接口进行工厂Bean的增强处理,处理流程如下:
            1.将beanDefinition的beanclass设置为ClientFactoryBean.class工厂bean
            2.添加propertyValue属性interfaceClass = 对应源接口的类路径
   
6. `ForestScanBeanDefinitionParser 解析 @ForestScan下的bean`
