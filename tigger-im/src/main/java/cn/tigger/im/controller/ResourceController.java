package cn.tigger.im.controller;

import cn.tigger.im.core.exception.ResException;
import cn.tigger.im.core.utils.ResourceUtils;
import cn.tigger.im.domain.model.resource.UploadResourceModel;
import cn.tigger.im.domain.resource.ResourceVO;
import com.baomidou.mybatisplus.extension.api.ApiController;
import com.baomidou.mybatisplus.extension.api.R;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * @author tigger
 * 2023/7/12 0:02
 **/
@Slf4j
@AllArgsConstructor
@RestController
@RequestMapping("/resource")
public class ResourceController extends ApiController {

    @PostMapping("/uploadToCos")
    public R<ResourceVO> getMessage(@RequestParam("file") MultipartFile file) {
        boolean success;
        ResourceVO resourceVO = null;
        try {
            resourceVO = ResourceUtils.uploadToCos(new UploadResourceModel(file.getOriginalFilename(), file.getBytes()));
            success = resourceVO.isSuccess();
        } catch (IOException e) {
            log.error("[上传资源文件失败], cause: {}", ExceptionUtils.getStackTrace(e));
            throw new ResException("上传资源文件失败");
        }
        if (!success) {
            throw new ResException("文件上传失败");
        }
        return success(resourceVO);
    }


}
