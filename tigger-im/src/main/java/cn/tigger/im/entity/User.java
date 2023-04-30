package cn.tigger.im.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import net.minidev.json.annotate.JsonIgnore;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户信息表(User)表实体类
 *
 * @author tigger
 * @since 2023-04-27 14:48:00
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("im_user")
public class User extends Model<User> {
    /**
     * id
     */
    private Integer id;
    /**
     * 用户名
     */
    private String userName;
    /**
     * 密码
     */
    private String password;
    /**
     * 手机号
     */
    private String phoneNumber;
    /**
     * 用户邮箱
     */
    private String email;
    /**
     * 用户类型[0:admin，1:管理员，2:普通用户]
     */
    private Integer userType;
    /**
     * 是否启用[0:否，1:是]
     */
    private Integer userStatus;
    /**
     * 性别[1:男，2:女，0:保密]
     */
    private Integer gender;
    /**
     * 头像
     */
    private String avatar;
    /**
     * 简介
     */
    private String introduction;
    /**
     * 最后登录ip
     */
    private String lastIp;
    /**
     * 是否启用[0:未删除，1:已删除]
     */
    private Integer deleteFlag;
    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 最终修改时间
     */
    private Date updateTime;
    /**
     * 最终修改人
     */
    private String updateBy;


    /**
     * 获取主键值
     *
     * @return 主键值
     */
    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}

