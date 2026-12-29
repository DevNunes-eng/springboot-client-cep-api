package com.example.devnunes.apirestcliente;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableFeignClients
@SpringBootApplication
public class ApirestclienteApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApirestclienteApplication.class, args);
    }

}
