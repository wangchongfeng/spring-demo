package com.example.demo.config;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.util.PasswordUtil;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initUserData(UserRepository userRepository) {
        return args -> {
            if (userRepository.count() == 0) {
                String encodedPassword = PasswordUtil.encodePassword("123456");
                userRepository.save(new User("张三", "zhangsan@example.com", 20, encodedPassword));
                userRepository.save(new User("李四", "lisi@example.com", 25, encodedPassword));
                userRepository.save(new User("王五", "wangwu@example.com", 30, encodedPassword));
            }
        };
    }
}
