package cn.tigger.boot.service.impl;

import cn.tigger.boot.core.druid.dynamic_ds.DynamicDataSouceType;
import cn.tigger.boot.core.druid.dynamic_ds.annotation.DataSource;
import cn.tigger.boot.dao.CustomerMapper;
import cn.tigger.boot.domin.entity.Customer;
import cn.tigger.boot.service.CustomerService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.framework.AopContext;
import org.springframework.stereotype.Service;

import java.sql.SQLException;

/**
 * 客户service impl
 *
 * @author tigger
 * 2023/2/28 15:32
 **/
@Slf4j
@Service
public class CustomerServiceImpl extends ServiceImpl<CustomerMapper, Customer> implements CustomerService {

    @Override
    public void retryService(Integer num) throws SQLException {
        log.info("call retryService, num: {}", num);
//        throw new SQLException("retryService");
    }

    @Override
    public void retryServiceWithRecovery(String sql) throws SQLException {
        log.info("call retryServiceWithRecovery");
        throw new RuntimeException("retryServiceWithRecovery");
    }

    @Override
    public void recoverInteger(SQLException e, Integer num) {
        log.info("call recoverInteger");
    }

    @Override
    public void recoverString(RuntimeException e, String sql) {
        log.info("call recoverString");
    }

    @Override
    public void recover() {
        log.info("call 兜底recover");
    }

    @Override
    public void retryServiceWithCustomization(String sql) throws SQLException {
        log.info("call retryServiceWithCustomization");
        throw new RuntimeException("retryServiceWithCustomization");
    }


    @Override
    public Customer getCustomerById(Integer id) {
        if (id == null) {
            throw new RuntimeException("id is null");
        }
        Customer customer = this.baseMapper.selectById(id);
        log.info("default: {}", customer.toString());
        CustomerService customerService = (CustomerService) AopContext.currentProxy();
        customerService.getCustomerByIdWithHotSource(id);
        return this.baseMapper.selectById(id);
    }

    @DataSource(value = DynamicDataSouceType.HOT)
    @Override
    public Customer getCustomerByIdWithHotSource(Integer id) {
        Customer customer = this.baseMapper.selectById(id);
        log.info("hot: {}", customer.toString());
        CustomerService customerService = (CustomerService) AopContext.currentProxy();
        return customerService.getCustomerByIdWithColdSource(id);
    }

    @DataSource(value = DynamicDataSouceType.CODE)
    @Override
    public Customer getCustomerByIdWithColdSource(Integer id) {
        Customer customer = this.baseMapper.selectById(id);
        log.info("hot: {}", customer.toString());
        return customer;
    }
}
