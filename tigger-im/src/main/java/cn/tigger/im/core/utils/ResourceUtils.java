package cn.tigger.im.core.utils;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.json.JSONUtil;
import cn.tigger.im.domain.model.resource.UploadResourceModel;
import cn.tigger.im.domain.resource.ResourceVO;
import com.qiniu.common.QiniuException;
import com.qiniu.http.Response;
import com.qiniu.storage.Configuration;
import com.qiniu.storage.UploadManager;
import com.qiniu.util.Auth;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;

import java.util.Date;

/**
 * 资源工具类
 *
 * @author tigger
 * 2023/7/14 15:05
 **/
@Slf4j
@EqualsAndHashCode(callSuper = true)
public class ResourceUtils extends ResourceUtil {

    private static final String accessKey = "F0s8nNbhUVTHltsPOFglngxgYDmJrUWCMCulvjJh";
    private static final String secretKey = "pw2UiORPBV8bx4mU7g6NVR8sjTUZhnEEIuOEtu3u";
    //    private static final String bucket = "tigger-im";
    private static final String bucket = "tiggerhu";
    private static final String defaultDomain = "http://rxzh05qmc.hn-bkt.clouddn.com/";


    public static ResourceVO uploadToCos(UploadResourceModel uploadResourceModel) {


        Auth auth = Auth.create(accessKey, secretKey);
        // 创建上传对象

        UploadManager uploadManager = new UploadManager(new Configuration());
        String upToken = auth.uploadToken(bucket);
        long fileRound = System.currentTimeMillis();
        String filePathPrefix = DateUtil.format(new Date(), "yyyyMMdd");
        Response response = null;
        String fileKey = null;
        try {
            fileKey = filePathPrefix + "/" + fileRound + "-" + uploadResourceModel.getFileName();
            response = uploadManager.put(uploadResourceModel.getData(), fileKey, upToken);
            System.out.println("response.url() = " + response.url());
        } catch (QiniuException e) {
            log.error("upload error, cause: {}", ExceptionUtils.getStackTrace(e));
            return new ResourceVO();
        }
        log.info("upload res: {}", JSONUtil.toJsonStr(response.getInfo()));
        String fileUrl = defaultDomain + fileKey;
        return new ResourceVO(fileUrl, fileKey, fileUrl, null, response.isOK());
    }

}
