package com.poly.lumina.dto;

import java.math.BigDecimal;

public interface RevenueByMonth {
    Integer getMonth();
    Integer getYear();
    BigDecimal getRevenue();
}
