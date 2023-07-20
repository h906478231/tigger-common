package cn.tigger.im.core.upload;

import cn.tigger.im.domain.model.resource.UploadRequest;
import cn.tigger.im.domain.resource.UploadResponse;
import cn.tigger.im.entity.Resource;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * 上传接口
 *
 * @author tigger
 * 2023/7/20 11:46
 **/
public interface Upload {


    /**
     * 上传,如果已存在相同直接返回已存在的资源信息
     *
     * @param req 请求req
     * @return 响应res
     */
    UploadResponse upload(UploadRequest req, Function<String, Resource> select, Consumer<Resource> save);

    /**
     * 直接上传
     *
     * @param req 请求req
     * @return 响应res
     */
    UploadResponse uploadDirect(UploadRequest req);

}
