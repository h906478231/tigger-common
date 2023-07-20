package cn.tigger.im.controller;

import cn.tigger.im.domain.model.resource.UploadRequest;
import cn.tigger.im.domain.resource.ResourceVO;
import cn.tigger.im.service.ResourceService;
import com.baomidou.mybatisplus.extension.api.ApiController;
import com.baomidou.mybatisplus.extension.api.R;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

    private final ResourceService serivce;

    @PostMapping("/uploadToCos")
    public R<ResourceVO> getMessage(@RequestParam("file") MultipartFile file) throws IOException {

        return success(serivce.uploadToCos(new UploadRequest(file.getOriginalFilename(), file.getBytes())));
    }


}
