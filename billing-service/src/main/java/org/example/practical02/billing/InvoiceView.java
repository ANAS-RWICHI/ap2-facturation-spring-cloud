package org.example.practical02.billing;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

record InvoiceView(long id, Instant issuedAt, long customerId, String customerName,
                   String currency, List<Item> items, BigDecimal total) {
    record Item(long productId, String productName, int quantity, BigDecimal unitPrice, BigDecimal total) {
    }
}
