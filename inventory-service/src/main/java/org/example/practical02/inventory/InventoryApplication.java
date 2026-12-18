package org.example.practical02.inventory;

import java.util.List;
import java.math.BigDecimal;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.rest.webmvc.config.RepositoryRestConfigurer;

@SpringBootApplication
public class InventoryApplication {
    public static void main(String[] args) {
        SpringApplication.run(InventoryApplication.class, args);
    }

    @Bean
    ApplicationRunner demoData(ProductRepository repository) {
        return args -> repository.saveAll(List.of(
                new Product("USB-C Hub", new BigDecimal("249.00")),
                new Product("Clavier", new BigDecimal("320.00")),
                new Product("Souris", new BigDecimal("89.50"))
        ));
    }

    @Bean
    RepositoryRestConfigurer exposeId() {
        return RepositoryRestConfigurer.withConfig(configuration -> configuration.exposeIdsFor(Product.class));
    }
}
