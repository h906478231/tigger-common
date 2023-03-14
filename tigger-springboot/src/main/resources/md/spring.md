1. 如何创建一个bean
> 注入未标识自动注入的字段,通过set的方式,如mybatis的mapper工厂bean
```java
CustomerMapper
		-> customerMapper -> populateBean() -> autowireByType()找到属性自动注入,没有require标识则忽略
		propertyNames.for{
			 如:sqlSessionFactory -> resolveDependency() -> doResolveDependency()
				-> findAutowireCandidates() 
                    -> BeanFactoryUtils.beanNamesForTypeIncludingAncestors() 
                    if(== null){    
                        抛出异常
                    }else{
                        -> resolveCandidate() -> getBean() -> 是一个FactoryMethod -> instantiateUsingFactoryMethod() -> 获取到Bean实体        
                    }           
				
		}
		
BeanFactoryUtils.beanNamesForTypeIncludingAncestors()的解析
        -> getBeanNamesForType() -> doGetBeanNamesForType() -> beanDefinitionNames.for{}

```