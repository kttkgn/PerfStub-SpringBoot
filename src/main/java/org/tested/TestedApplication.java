package org.tested;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication
@MapperScan("org.tested.mapper")

public class TestedApplication {

    public static void main(String[] args) {
        SpringApplication.run(TestedApplication.class, args);
    }

}
