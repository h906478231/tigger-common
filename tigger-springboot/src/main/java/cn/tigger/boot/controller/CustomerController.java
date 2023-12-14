package cn.tigger.boot.controller;

import cn.tigger.boot.core.spel.annotion.TiggerCache;
import cn.tigger.boot.dao.CustomerMapper;
import cn.tigger.boot.domin.dto.CustomerDTO;
import cn.tigger.boot.domin.entity.Customer;
import cn.tigger.boot.service.CustomerService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.sql.Time;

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
    public ResponseEntity<Customer> listCustomer(@RequestParam("customerId") Integer custId, @RequestParam("networkId") Integer networkId, @RequestParam("time") Time time) {
        log.debug("listCustomer -- debug");
        log.info("listCustomer -- info");
        Customer customer = customerService.getCustomerById(custId, networkId);
        return ResponseEntity.ok(customer);
    }

    @PostMapping("/save")
    public ResponseEntity<Integer> saveCustomer(@RequestBody @Validated CustomerDTO customerDTO) {
        return ResponseEntity.ok(customerService.saveCustomer(customerDTO));
    }

    @PostMapping
    public ResponseEntity<String> listCustomer(@RequestBody Customer customer) {
        customerMapper.insert(customer);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/retry/{id}")
    public ResponseEntity<String> springRetry(@PathVariable("id") Integer id) throws SQLException {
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

    @TiggerCache(value = "#root.args[0]")
    @GetMapping("/cache")
    public ResponseEntity<String> cache(@RequestParam("txt") String txt) {
        log.info("cache method call !!!");
        return ResponseEntity.ok(txt + ":result");
    }
}
