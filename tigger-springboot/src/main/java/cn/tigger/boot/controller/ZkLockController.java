package cn.tigger.boot.controller;

import cn.tigger.boot.core.zk.CuratorDistributedLock;
import cn.tigger.boot.domin.entity.Customer;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author tigger
 * 2023/8/20 21:43
 **/
@Slf4j
@RestController
@RequestMapping("/zk")
@AllArgsConstructor
public class ZkLockController {


    private final CuratorDistributedLock curatorDistributedLock;


    private static int RESOURCE = 0;


    @PostMapping("/lock")
    public ResponseEntity<Customer> zklock(String lockKey) throws Exception {

        try {
            curatorDistributedLock.acquireLock(lockKey);
            // 执行需要保护的代码
            RESOURCE++;
            log.info("RESOURCE:{}", RESOURCE);
        } finally {
            curatorDistributedLock.releaseLock(lockKey);
        }

        return ResponseEntity.ok().build();
    }
}
