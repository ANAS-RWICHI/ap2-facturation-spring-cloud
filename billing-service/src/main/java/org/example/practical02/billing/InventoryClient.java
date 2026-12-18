package org.example.practical02.billing;

import java.math.BigDecimal;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "inventory-service")
interface InventoryClient {
    @GetMapping("/products/{id}")
    Product get(@PathVariable("id") long id);

    record Product(long id, String name, BigDecimal price) {
    }
}
