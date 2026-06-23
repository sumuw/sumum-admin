package com.sumum;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Sumum管理系统启动类
 *
 * @author sumum
 */
@SpringBootApplication
@MapperScan({"com.sumum.system.mapper", "com.sumum.pay.mapper", "com.sumum.oss.mapper", "com.sumum.wechat.mapper"})
public class SumumApplication {
    public static void main(String[] args) {
        SpringApplication.run(SumumApplication.class, args);
        System.out.println("============ Sumum管理系统启动成功 ============");
    }
}
