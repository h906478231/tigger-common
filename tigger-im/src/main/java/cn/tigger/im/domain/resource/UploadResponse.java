package cn.tigger.im.domain.resource;

import cn.tigger.im.entity.Resource;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 上传响应
 *
 * @author tigger
 * 2023/7/20 10:49
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UploadResponse {

    private boolean success;

    private String fileUrl;
    private String fileKey;
    private String hash;

    public UploadResponse(Resource resource) {
        this.success = true;
        this.fileUrl = resource.getFileUrl();
        this.fileKey = resource.getFileKey();
        this.hash = resource.getHashValue();
    }


    public static UploadResponse error() {
        UploadResponse uploadResponse = new UploadResponse();
        return uploadResponse;
    }

    public static UploadResponse success(String fileUrl, String fileKey, String hash) {
        UploadResponse uploadResponse = new UploadResponse();
        uploadResponse.setFileUrl(fileUrl);
        uploadResponse.setFileKey(fileKey);
        uploadResponse.setHash(hash);
        uploadResponse.setSuccess(true);
        return uploadResponse;
    }
}
