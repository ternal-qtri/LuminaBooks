package com.poly.lumina.service;

import com.poly.lumina.dto.CartItem;

import java.math.BigDecimal;
import java.util.Collection;

public interface ShoppingCartService {
    void add(CartItem item);
    void remove(Long bookId);
    CartItem update(Long bookId, int quantity);
    void clear();
    Collection<CartItem> getItems();
    int getCount();
    BigDecimal getAmount();
}
