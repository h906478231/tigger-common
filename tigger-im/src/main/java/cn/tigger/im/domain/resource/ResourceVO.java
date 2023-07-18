package cn.tigger.im.domain.resource;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 资源VO
 *
 * @author tigger
 * 2023/7/14 15:04
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResourceVO {

    private String fileUrl;
    private String fileName;
    private String thumbUrl;
    private String fileType;

    private boolean success;

}
