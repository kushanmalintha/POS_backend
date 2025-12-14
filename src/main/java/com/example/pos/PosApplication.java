package com.example.pos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.example.pos.user.Role;
import com.example.pos.user.User;
import com.example.pos.user.UserRepository;

@SpringBootApplication
public class PosApplication {

	public static void main(String[] args) {
		SpringApplication.run(PosApplication.class, args);
	}

	@Bean
	CommandLineRunner run(UserRepository userRepository) {
		return args -> {
			if (userRepository.findByUsername("admin").isEmpty()) {
				BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
				userRepository.save(User.builder()
					.username("admin")
					.password(encoder.encode("admin123"))
					.role(Role.ADMIN)
					.build());
			}
		};
	}
}
