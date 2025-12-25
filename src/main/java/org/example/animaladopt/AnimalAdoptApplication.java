package org.example.animaladopt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mybatis.spring.annotation.MapperScan;

@SpringBootApplication
@MapperScan("org.example.animaladopt.mapper")
public class AnimalAdoptApplication {

    public static void main(String[] args) {
        SpringApplication.run(AnimalAdoptApplication.class, args);
    }

}
