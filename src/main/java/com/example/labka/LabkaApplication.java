package com.example.labka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;

@SpringBootApplication
@ServletComponentScan
public class LabkaApplication {
    public static void main(String[] args) {
        SpringApplication.run(LabkaApplication.class, args);
    }
}
