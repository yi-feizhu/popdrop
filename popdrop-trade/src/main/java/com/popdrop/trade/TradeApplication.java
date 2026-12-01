package com.popdrop.trade;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 交易与发售服务启动类
 */
@EnableDiscoveryClient
@MapperScan("com.popdrop.trade.dao.mapper")
@SpringBootApplication(scanBasePackages = "com.popdrop")
public class TradeApplication {

    /**
     * 服务启动入口
     *
     * @param args 启动参数
     */
    public static void main(String[] args) {
        SpringApplication.run(TradeApplication.class, args);
    }
}
