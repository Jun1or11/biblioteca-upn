package com.upnbiblioteca;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync  // ← importante
public class UpnbibliotecaApplication {

    public static void main(String[] args) {
        SpringApplication.run(UpnbibliotecaApplication.class, args);
    }
}
