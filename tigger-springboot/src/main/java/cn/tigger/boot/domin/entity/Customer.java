package cn.tigger.boot.domin.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 客户
 *
 * @author hu
 * 2023/2/22 23:27
 **/
@Data
@TableName("customer")
public class Customer {

    @TableId
    private Integer custId;
    private String custName;
    private String custAddress;
    private String custCity;
    private String custState;
    private String custCountry;
    private String custContact;
    private String custEmail;
}
