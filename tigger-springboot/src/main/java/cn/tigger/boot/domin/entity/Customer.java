package cn.tigger.boot.domin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 客户
 *
 * @author hu
 * 2023/2/22 23:27
 **/
@Data
@TableName("customer")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Customer {

    @TableId(type = IdType.AUTO)
    private Integer custId;
    private String custName;
    private String custAddress;
    private String custCity;
    private Integer custState;
    private String custCountry;
    private String custContact;
    private String custEmail;
}
