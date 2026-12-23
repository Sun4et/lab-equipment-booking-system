package com.example.labequipmentbookingsystem;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.labequipmentbookingsystem.mapper")
public class LabEquipmentBookingSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(LabEquipmentBookingSystemApplication.class, args);
    }

}
