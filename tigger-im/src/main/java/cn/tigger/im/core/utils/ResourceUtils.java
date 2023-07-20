package cn.tigger.im.core.utils;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.json.JSONUtil;
import cn.tigger.im.domain.model.resource.UploadRequest;
import cn.tigger.im.domain.resource.UploadResponse;
import com.qiniu.common.QiniuException;
import com.qiniu.http.Response;
import com.qiniu.storage.Configuration;
import com.qiniu.storage.UploadManager;
import com.qiniu.storage.model.DefaultPutRet;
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




}
