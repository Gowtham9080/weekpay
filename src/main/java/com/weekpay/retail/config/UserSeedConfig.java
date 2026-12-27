package com.weekpay.retail.config;

import com.weekpay.retail.entity.ShopSettings;
import com.weekpay.retail.repository.ShopSettingsRepository;
import javax.sql.DataSource;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;

@Configuration
public class UserSeedConfig {

    @Bean
    UserDetailsManager userDetailsManager(DataSource dataSource) {
        return new JdbcUserDetailsManager(dataSource);
    }

    @Bean
    CommandLineRunner seedDefaults(UserDetailsManager users, PasswordEncoder encoder, ShopSettingsRepository settings) {
        return args -> {
            if (!users.userExists("admin")) {
                users.createUser(User.withUsername("admin")
                        .password(encoder.encode("Admin@123"))
                        .roles("OWNER")
                        .build());
            }
            if (settings.count() == 0) {
                ShopSettings s = new ShopSettings();
                s.setShopName("WeekPay Retail");
                s.setTagline("Home Appliances, Utensils, Mattress, Steel Furniture & Inners");
                s.setWhatsappPhone("9876543210");
                s.setAddress("Tamil Nadu");
                settings.save(s);
            }
        };
    }
}