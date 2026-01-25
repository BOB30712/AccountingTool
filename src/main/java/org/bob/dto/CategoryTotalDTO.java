package org.bob.dto;

import java.math.BigDecimal;

public record CategoryTotalDTO(
        Long id,
        String name,
        BigDecimal totalAmount,
        BigDecimal maxAmount
) {
}
