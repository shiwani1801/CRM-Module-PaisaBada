package com.example.crm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
public class PaisabadaCrmApplication {


	public static void main(String[] args) {
		SpringApplication.run(PaisabadaCrmApplication.class, args);
	}

}
//User Inquiry → API → CRM Service → Ticket Created → Stored in DB → Shown in Dashboard
// → Telecaller Updates → Email/SMS Sent


