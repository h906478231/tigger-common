package cn.tigger.im.core.upload;

import cn.hutool.core.date.DateUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.json.JSONUtil;
import cn.tigger.im.core.upload.config.UploadProperties;
import cn.tigger.im.domain.model.resource.UploadRequest;
import cn.tigger.im.domain.resource.UploadResponse;
import cn.tigger.im.entity.Resource;
import cn.tigger.im.service.ResourceService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qiniu.common.QiniuException;
import com.qiniu.http.Response;
import com.qiniu.storage.Configuration;
import com.qiniu.storage.UploadManager;
import com.qiniu.storage.model.DefaultPutRet;
import com.qiniu.util.Auth;
import com.qiniu.util.Md5;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * 七牛云
 *
 * @author tigger
 * 2023/7/20 13:35
 **/
@Slf4j
@Component
public class QiniuUpload extends AbstractUpload implements InitializingBean {

    private UploadProperties.Configuration configuration;


    @Transactional(rollbackFor = Exception.class)
    @Override
    public UploadResponse upload(UploadRequest req, Function<String, Resource> select, Consumer<Resource> save) {
        String md5 = Md5.md5(req.getData());
        log.info("[云存储] 七牛云 -> data md5: {}", md5);
        // 根据md5查询资源库
        Resource resource = null;
        try {
            resource = select.apply(md5);
        } catch (Exception e) {
            log.warn("[云存储] 七牛云 -> 上传文件发送hash冲突,将执行直接上传 md5: {}", md5);
        }
        boolean exist = resource != null;
        // 存在返回资源库信息
        if (exist) {
            log.info("[云存储] 七牛云 -> 已经存在相同文件, resource: {}", JSONUtil.toJsonStr(resource));
            return new UploadResponse(resource);
        }
        UploadResponse uploadResponse;
        // 不存在直接上传
        uploadResponse = uploadDirect(req);
        resource = new Resource();
        resource.setMd5Value(md5);
        resource.setHashValue(uploadResponse.getHash());
        resource.setFileKey(uploadResponse.getFileKey());
        resource.setFileUrl(uploadResponse.getFileUrl());
        save.accept(resource);
        // 保存资源
        return uploadResponse;
    }

    @Override
    public UploadResponse uploadDirect(UploadRequest req) {
        Auth auth = Auth.create(configuration.getAccessKey(), configuration.getSecretKey());
        UploadManager uploadManager = new UploadManager(new Configuration());
        Response response;
        String fileKey;
        DefaultPutRet defaultPutRet;
        try {
            fileKey = DateUtil.format(new Date(), "yyyyMMdd")
                    .concat("/")
                    .concat(String.valueOf(System.currentTimeMillis()))
                    .concat("-")
                    .concat(req.getFileName());
            response = uploadManager.put(req.getData(), fileKey, auth.uploadToken(configuration.getBucket()));

            defaultPutRet = JSONUtil.toBean(response.bodyString(), DefaultPutRet.class);
            log.info("[云存储] 七牛云 -> upload remote response: hash: {}, key: {}", defaultPutRet.hash, defaultPutRet.key);
        } catch (QiniuException e) {
            log.error("[云存储] 七牛云 -> upload remote error, cause: {}", ExceptionUtils.getStackTrace(e));
            return UploadResponse.error();
        }
        UploadResponse success = UploadResponse.success(configuration.getDomain() + fileKey, defaultPutRet.key, defaultPutRet.hash);
        log.info("[云存储] 七牛云 -> 文件上传res: {}", JSONUtil.toJsonStr(success));
        return success;
    }

    @Override
    public void afterPropertiesSet() {
        this.configuration = properties.getQiniu();
        if (this.configuration == null || StringUtils.isAnyBlank(
                this.configuration.getAccessKey(), this.configuration.getSecretKey(), this.configuration.getBucket(), this.configuration.getDomain())) {
            log.warn("[七牛云配置] 异常");
        } else {
            log.info("[七牛云配置] {}", JSONUtil.toJsonStr(this.configuration));
        }
    }
}
