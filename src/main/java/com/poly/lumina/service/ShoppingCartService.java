package com.poly.lumina.service;

import com.poly.lumina.dto.CartItem;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/** Giỏ hàng lưu trong session: mỗi người dùng (kể cả khách chưa đăng nhập) có một giỏ riêng. */
@Service
@SessionScope
public class ShoppingCartService {

    private static final int MIN_QUANTITY = 1;
    private static final int MAX_QUANTITY = 25;

    private final Map<Long, CartItem> items = new LinkedHashMap<>();

    public void add(CartItem item) {
        CartItem existing = items.get(item.getBookId());
        if (existing != null) {
            existing.setQuantity(clamp(existing.getQuantity() + item.getQuantity()));
        } else {
            item.setQuantity(clamp(item.getQuantity()));
            items.put(item.getBookId(), item);
        }
    }

    public void update(Long bookId, int quantity) {
        CartItem item = items.get(bookId);
        if (item != null) {
            item.setQuantity(clamp(quantity));
        }
    }

    public void remove(Long bookId) {
        items.remove(bookId);
    }

    public void clear() {
        items.clear();
    }

    public Collection<CartItem> getItems() {
        return items.values();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int getCount() {
        return items.values().stream().mapToInt(CartItem::getQuantity).sum();
    }

    public BigDecimal getAmount() {
        return items.values().stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private int clamp(int quantity) {
        return Math.clamp(quantity, MIN_QUANTITY, MAX_QUANTITY);
    }
}
