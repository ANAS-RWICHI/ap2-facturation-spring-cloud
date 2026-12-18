package org.example.practical02.billing;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

record InvoiceInput(@NotNull @Positive Long customerId,
                    @NotEmpty @Size(max = 30) List<@Valid @NotNull Item> items) {
    record Item(@NotNull @Positive Long productId, @Min(1) @Max(1000) int quantity) {
    }
}
