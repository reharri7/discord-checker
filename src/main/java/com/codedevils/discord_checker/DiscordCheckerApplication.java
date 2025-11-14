package com.codedevils.discord_checker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class DiscordCheckerApplication {

	public static void main(String[] args) {
		SpringApplication.run(DiscordCheckerApplication.class, args);
	}

}
