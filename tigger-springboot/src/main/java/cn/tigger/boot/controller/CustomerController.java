package cn.tigger.boot.controller;

import cn.hutool.extra.spring.SpringUtil;
import cn.tigger.boot.core.env_listener.ChangeEnvParamDTO;
import cn.tigger.boot.core.env_listener.EnvManager;
import cn.tigger.boot.dao.CustomerMapper;
import cn.tigger.boot.domin.entity.Customer;
import cn.tigger.boot.service.CustomerService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;

/**
 * 客户控制器
 *
 * @author hu
 * 2023/2/22 23:39
 **/
@Slf4j
@RestController
@RequestMapping("/customer")
@AllArgsConstructor
public class CustomerController {

    private final CustomerMapper customerMapper;
    private final CustomerService customerService;

    @GetMapping
    public ResponseEntity<Customer> listCustomer(@RequestParam("customerId") Integer id) {
        log.debug("listCustomer -- debug");
        log.info("listCustomer -- info");
        Customer customer = customerService.getCustomerById(id);
        return ResponseEntity.ok(customer);
    }

    @PostMapping
    public ResponseEntity<String> listCustomer(@RequestBody Customer customer) {
        customerMapper.insert(customer);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/retry/{id}")
    public ResponseEntity<String> retry(@PathVariable("id") Integer id) throws SQLException {
        switch (id) {
            case 1:
                customerService.retryService(1);
                break;
            case 2:
                customerService.retryServiceWithRecovery("");
                break;
            case 3:
                customerService.retryServiceWithCustomization("");
                break;
            default:
                break;
        }

        return ResponseEntity.ok().build();
    }


    @PostMapping("/envListener")
    public ResponseEntity<String> envListener(@RequestBody ChangeEnvParamDTO param) {

        SpringUtil.getBean(EnvManager.class).notice(param.getThreadPoolParam());
        return ResponseEntity.ok().build();
    }
}
