package cn.tigger.im.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 好友(Resource)表实体类
 *
 * @author tigger
 * @since 2023-07-20 14:36:50
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("im_resource")
public class Resource {
    /**
     * 主键id
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 资源md5
     */
    private String md5Value;
    /**
     * 文件hash
     */
    private String hashValue;
    /**
     * 上传key = 文件url
     */
    private String fileKey;
    /**
     * 资源url
     */
    private String fileUrl;
    /**
     * 过期时刻时间戳, -1不过期
     */
    private Long expireAt;
    /**
     * 创建时间
     */
    private Date createTime;


}

