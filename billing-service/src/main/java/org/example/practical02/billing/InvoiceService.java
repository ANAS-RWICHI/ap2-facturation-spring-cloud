package org.example.practical02.billing;

import feign.FeignException;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class InvoiceService {
    private final InvoiceRepository invoices;
    private final CustomerClient customers;
    private final InventoryClient inventory;
    private final String currency;

    InvoiceService(InvoiceRepository invoices, CustomerClient customers, InventoryClient inventory,
                   @Value("${billing.currency}") String currency) {
        this.invoices = invoices;
        this.customers = customers;
        this.inventory = inventory;
        this.currency = currency;
    }

    @Transactional(readOnly = true)
    List<InvoiceView> list() {
        return invoices.findAllByOrderByIssuedAtDesc().stream().map(Invoice::view).toList();
    }

    @Transactional(readOnly = true)
    InvoiceView get(long id) {
        return invoices.findById(id).map(Invoice::view)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Facture introuvable"));
    }

    @Transactional
    InvoiceView create(InvoiceInput input) {
        try {
            var customer = customers.get(input.customerId());
            var lines = input.items().stream().map(item -> {
                var product = inventory.get(item.productId());
                return new InvoiceLine(product.id(), product.name(), item.quantity(), product.price());
            }).toList();
            return invoices.save(new Invoice(customer.id(), customer.name(), currency, lines)).view();
        } catch (FeignException.NotFound ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Client ou produit inconnu");
        } catch (FeignException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Catalogue indisponible");
        }
    }
}
