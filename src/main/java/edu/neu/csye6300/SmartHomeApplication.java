package edu.neu.csye6300;

import edu.neu.csye6300.db.DatabaseManager;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SmartHomeApplication {
    public static void main(String[] args) {
        DatabaseManager.getInstance(); // init DB + schema
        SpringApplication.run(SmartHomeApplication.class, args);
    }
}
