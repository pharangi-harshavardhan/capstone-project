package com.epam.ecommerce.dto;

import java.math.BigDecimal;

public record CartSummaryResponse(String summary, BigDecimal total) {
}
