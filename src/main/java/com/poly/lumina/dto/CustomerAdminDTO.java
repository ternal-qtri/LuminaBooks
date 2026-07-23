package com.poly.lumina.dto;

import com.poly.lumina.entity.User;
import java.math.BigDecimal;

public interface CustomerAdminDTO {
    User getUser();
    Long getTotalOrders();
    BigDecimal getTotalSpending();
}
