package cn.tigger.boot.dao;

import cn.tigger.boot.domin.dto.CustomerDTO;
import cn.tigger.boot.domin.entity.Customer;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author hu
 * 2023/2/22 23:33
 **/
@Mapper
public interface CustomerMapper extends BaseMapper<Customer> {

    Customer selectByNetworkAndCustId(@Param("id") Integer id, @Param("networkId") Integer networkId);

    int saveCustomer(@Param("entity") CustomerDTO customerDTO);
}
