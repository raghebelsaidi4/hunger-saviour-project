package com.hunger.saviour.portal;

import com.hunger.saviour.portal.dto.RsaKeyConfigurationProperties;
import com.hunger.saviour.portal.entity.Role;
import com.hunger.saviour.portal.entity.User;
import com.hunger.saviour.portal.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;

@SpringBootApplication
@EnableConfigurationProperties(RsaKeyConfigurationProperties.class)
@EnableDiscoveryClient
public class UserServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(UserServiceApplication.class, args);
	}

//	@Bean
//	public CommandLineRunner initializeUser(UserRepository userRepository, PasswordEncoder passwordEncoder){
//		return args -> {
//			User user = new User();
//			user.setUsername("ragheb");
//			user.setCreated_at(LocalDateTime.now());
//			user.setPassword(passwordEncoder.encode("ragheb@02"));
//			user.setRoles(List.of(new Role("USER")));
//			//Save user
//			userRepository.save(user);
//		};
//	}
}
