package org.example.practical02.billing;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
class Invoice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Instant issuedAt;
    private long customerId;
    @Column(nullable = false)
    private String customerName;
    @Column(nullable = false, length = 3)
    private String currency;

    @ElementCollection
    @OrderColumn
    private List<InvoiceLine> lines = new ArrayList<>();

    protected Invoice() {
    }

    Invoice(long customerId, String customerName, String currency, List<InvoiceLine> lines) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.currency = currency;
        this.lines.addAll(lines);
        this.issuedAt = Instant.now();
    }

    InvoiceView view() {
        var items = lines.stream().map(InvoiceLine::view).toList();
        var total = items.stream().map(InvoiceView.Item::total).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new InvoiceView(id, issuedAt, customerId, customerName, currency, items, total);
    }
}
