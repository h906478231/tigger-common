package cn.tigger.boot.controller;

import cn.tigger.boot.dao.CustomerMapper;
import cn.tigger.boot.domin.entity.Customer;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping
    public ResponseEntity<Customer> listCustomer(@RequestParam("customerId") Integer id) {
        log.debug("listCustomer -- debug");
        log.info("listCustomer -- info");
        return ResponseEntity.ok(customerMapper.selectById(id));
    }

    @PostMapping
    public ResponseEntity<String> listCustomer(@RequestBody Customer customer) {
        customerMapper.insert(customer);
        return ResponseEntity.ok().build();
    }
}
