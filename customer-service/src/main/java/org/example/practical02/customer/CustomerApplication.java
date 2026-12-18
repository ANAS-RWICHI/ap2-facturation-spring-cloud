package org.example.practical02.customer;

import java.util.List;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.rest.webmvc.config.RepositoryRestConfigurer;

@SpringBootApplication
public class CustomerApplication {
    public static void main(String[] args) {
        SpringApplication.run(CustomerApplication.class, args);
    }

    @Bean
    ApplicationRunner demoData(CustomerRepository repository) {
        return args -> repository.saveAll(List.of(
                new Customer("Sara Bennani", "sara@example.test"),
                new Customer("Youssef Amrani", "youssef@example.test")
        ));
    }

    @Bean
    RepositoryRestConfigurer exposeId() {
        return RepositoryRestConfigurer.withConfig(configuration -> configuration.exposeIdsFor(Customer.class));
    }
}
