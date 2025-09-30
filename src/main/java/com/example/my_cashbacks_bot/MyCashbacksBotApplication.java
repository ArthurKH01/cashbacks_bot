package com.example.my_cashbacks_bot;

import com.example.my_cashbacks_bot.telegram.TelegramProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@EnableConfigurationProperties(TelegramProperties.class)
@EnableAspectJAutoProxy
public class MyCashbacksBotApplication {

	public static void main(String[] args) {
		SpringApplication.run(MyCashbacksBotApplication.class, args);
	}

}
