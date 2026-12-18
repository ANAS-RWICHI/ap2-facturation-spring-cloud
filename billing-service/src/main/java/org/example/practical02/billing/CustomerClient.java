package org.example.practical02.billing;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "customer-service")
interface CustomerClient {
    @GetMapping("/customers/{id}")
    Customer get(@PathVariable("id") long id);

    record Customer(long id, String name, String email) {
    }
}
