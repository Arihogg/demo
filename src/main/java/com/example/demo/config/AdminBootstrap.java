package com.example.demo.config;

import com.example.demo.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 创建初始管理员账号。
 *
 * <p>默认账号为 admin / Admin@123456，可用 ADMIN_USERNAME、ADMIN_PASSWORD 覆盖；
 * 同名账号已存在时不会重置密码，也不会把普通用户自动提权。该默认密码仅用于本地演示，
 * 公开部署前应通过环境变量替换。</p>
 */
@Component
public class AdminBootstrap implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

    private final UserService userService;
    private final String username;
    private final String password;

    public AdminBootstrap(UserService userService,
                          @Value("${ADMIN_USERNAME:admin}") String username,
                          @Value("${ADMIN_PASSWORD:Admin@123456}") String password) {
        this.userService = userService;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            log.info("未配置 ADMIN_USERNAME / ADMIN_PASSWORD，跳过初始管理员创建");
            return;
        }
        try {
            boolean adminReady = userService.createAdminIfAbsent(username, password);
            if (adminReady) {
                log.info("初始管理员账号已就绪：{}", username);
            } else {
                log.warn("账号 {} 已存在但不是管理员，未自动提权", username);
            }
        } catch (RuntimeException exception) {
            log.warn("创建初始管理员失败：{}", exception.getMessage());
        }
    }
}
