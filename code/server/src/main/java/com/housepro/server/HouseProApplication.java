package com.housepro.server;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * HousePro 房产交易平台服务端启动类。
 * 统一规范见 code/docs/接口与数据约定.md。
 */
@SpringBootApplication
@MapperScan("com.housepro.server.mapper")
public class HouseProApplication {

    public static void main(String[] args) {
        SpringApplication.run(HouseProApplication.class, args);
    }
}
