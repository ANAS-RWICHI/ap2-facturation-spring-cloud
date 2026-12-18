package org.example.practical02.billing;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/invoices")
class InvoiceController {
    private final InvoiceService invoices;

    InvoiceController(InvoiceService invoices) {
        this.invoices = invoices;
    }

    @GetMapping
    List<InvoiceView> list() {
        return invoices.list();
    }

    @GetMapping("/{id}")
    InvoiceView get(@PathVariable long id) {
        return invoices.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    InvoiceView create(@Valid @RequestBody InvoiceInput input) {
        return invoices.create(input);
    }
}
