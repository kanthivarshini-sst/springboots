package com.devconnect.DevConnect;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class DevConnectApplication {

	public static void main(String[] args) {
		SpringApplication.run(DevConnectApplication.class, args);
	}

	@Bean
	CommandLineRunner seedDefaultSkills(SkillRepository skillRepository) {
		return args -> {
			if (skillRepository.count() == 0) {
				skillRepository.saveAll(List.of(
						new Skill("Java", "Backend"),
						new Skill("Spring Boot", "Backend"),
						new Skill("PostgreSQL", "Database"),
						new Skill("React", "Frontend"),
						new Skill("TypeScript", "Frontend"),
						new Skill("Docker", "DevOps"),
						new Skill("Python", "Backend"),
						new Skill("Node.js", "Backend")
				));
			}
		};
	}
}
