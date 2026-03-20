package org.example.redbusbookingsystem;

import org.example.redbusbookingsystem.services.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class RedBusBookingSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(RedBusBookingSystemApplication.class, args);
    }

    @Bean
    public CommandLineRunner initAdmin(UserService userService){
        return args ->{
            if(!userService.isAdminPresent()){
                userService.createAdmin();
            }
        };
    }
}
