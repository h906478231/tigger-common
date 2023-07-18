package cn.tigger.im.domain.model.resource;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.InputStream;

/**
 * 资源文件model
 *
 * @author tigger
 * 2023/7/18 15:28
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UploadResourceModel {

    private String fileName;

    private byte[] data;

}
