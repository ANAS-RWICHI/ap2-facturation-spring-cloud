package org.example.practical02.billing;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.math.BigDecimal;

@Embeddable
class InvoiceLine {
    private long productId;
    @Column(nullable = false)
    private String productName;
    private int quantity;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    protected InvoiceLine() {
    }

    InvoiceLine(long productId, String productName, int quantity, BigDecimal unitPrice) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    InvoiceView.Item view() {
        return new InvoiceView.Item(productId, productName, quantity, unitPrice,
                unitPrice.multiply(BigDecimal.valueOf(quantity)));
    }
}
