package cn.tigger.boot.service;

import cn.tigger.boot.domin.dto.CustomerDTO;
import cn.tigger.boot.domin.entity.Customer;
import com.baomidou.mybatisplus.extension.service.IService;
import org.apache.ibatis.annotations.Param;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;

import java.sql.SQLException;

/**
 * 客户service
 *
 * @author tigger
 * 2023/2/28 15:32
 **/
public interface CustomerService extends IService<Customer> {

    @Retryable(value = Exception.class, listeners = "retrySimpleListener")
    void retryService(Integer num) throws SQLException;

    @Retryable(value = Exception.class)
    void retryServiceWithRecovery(String sql) throws SQLException;

    @Recover
    void recoverInteger(SQLException e, Integer num);

    @Recover
    void recoverString(RuntimeException e, String sql);

    @Recover
    void recover();

    @Retryable(value = SQLException.class, maxAttempts = 2, backoff = @Backoff(delay = 100))
    void retryServiceWithCustomization(String sql) throws SQLException;

    /**
     * 根据id获取客户
     *
     * @param id 客户id
     * @param networkId 网点id
     * @return Customer
     */
    Customer getCustomerById(Integer id, Integer networkId);

    Customer getCustomerByIdWithHotSource(Integer id);

    Customer getCustomerByIdWithColdSource(Integer id);

    int saveCustomer(CustomerDTO customerDTO);
}
