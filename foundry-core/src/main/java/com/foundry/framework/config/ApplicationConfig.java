package com.foundry.framework.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * 程序注解配置
 *
 * @author itorac
 */
@Configuration
@EnableAspectJAutoProxy
// 指定要扫描的Mapper类的包的路径
@MapperScan("com.foundry.**.mapper")
public class ApplicationConfig
{

}
