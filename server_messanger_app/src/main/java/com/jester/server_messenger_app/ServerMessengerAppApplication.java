package com.jester.server_messenger_app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@SpringBootApplication
@EnableMongoAuditing
public class ServerMessengerAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(ServerMessengerAppApplication.class, args);
	}

}
