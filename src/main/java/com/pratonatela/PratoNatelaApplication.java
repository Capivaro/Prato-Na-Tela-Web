package com.pratonatela;

import com.pratonatela.database.Data;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import jakarta.annotation.PostConstruct;
 
@SpringBootApplication
public class PratoNatelaApplication {
    public static void main(String[] args) {
        Data.init();
        SpringApplication.run(PratoNatelaApplication.class, args);
    }
}