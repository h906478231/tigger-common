package cn.tigger.im.service;

import cn.tigger.im.domain.model.resource.UploadRequest;
import cn.tigger.im.domain.resource.ResourceVO;
import com.baomidou.mybatisplus.extension.service.IService;
import cn.tigger.im.entity.Resource;

/**
 * 好友(Resource)表服务接口
 *
 * @author tigger
 * @since 2023-07-20 14:36:51
 */
public interface ResourceService extends IService<Resource> {


    /**
     * 上传文件到cos
     *
     * @param uploadRequest req
     * @return ResourceVO
     */
    ResourceVO uploadToCos(UploadRequest uploadRequest);

}

