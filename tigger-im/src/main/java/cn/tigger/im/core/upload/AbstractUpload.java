package cn.tigger.im.core.upload;

import cn.tigger.im.core.upload.config.UploadProperties;
import cn.tigger.im.domain.model.resource.UploadRequest;
import cn.tigger.im.domain.resource.UploadResponse;
import lombok.AllArgsConstructor;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * 上传支持
 *
 * @author tigger
 * 2023/7/20 13:48
 **/
@Component
public abstract class AbstractUpload implements Upload, ApplicationContextAware {

    protected UploadProperties properties;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.properties = applicationContext.getBean(UploadProperties.class);
    }
}
