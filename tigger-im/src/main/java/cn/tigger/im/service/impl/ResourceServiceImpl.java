package cn.tigger.im.service.impl;

import cn.tigger.im.core.exception.ResException;
import cn.tigger.im.core.upload.Upload;
import cn.tigger.im.dao.ResourceDao;
import cn.tigger.im.domain.model.resource.UploadRequest;
import cn.tigger.im.domain.resource.ResourceVO;
import cn.tigger.im.domain.resource.UploadResponse;
import cn.tigger.im.entity.Resource;
import cn.tigger.im.service.ResourceService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * 好友(Resource)表服务实现类
 *
 * @author tigger
 * @since 2023-07-20 14:36:51
 */
@Slf4j
@AllArgsConstructor
@Service("resourceService")
public class ResourceServiceImpl extends ServiceImpl<ResourceDao, Resource> implements ResourceService {

    private final Upload upload;

    @Override
    public ResourceVO uploadToCos(UploadRequest uploadRequest) {

        ResourceVO resourceVO = new ResourceVO();
        Function<String, Resource> select = (md5) -> this.getOne(new LambdaQueryWrapper<Resource>()
                .eq(Resource::getMd5Value, md5)
        );
        Consumer<Resource> save = this::save;
        UploadResponse uploadResponse = upload.upload(uploadRequest, select, save);

        if (!uploadResponse.isSuccess()) {
            throw new ResException("[云存储] 上传失败");
        }
        resourceVO.setFileUrl(uploadResponse.getFileUrl());
        resourceVO.setFileName(uploadRequest.getFileName());
        return resourceVO;
    }

}

