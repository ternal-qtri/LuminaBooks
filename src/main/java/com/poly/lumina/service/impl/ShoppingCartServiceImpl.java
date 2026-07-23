package com.poly.lumina.service.impl;

import com.poly.lumina.dto.CartItem;
import com.poly.lumina.service.ShoppingCartService;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@SessionScope
@Service
public class ShoppingCartServiceImpl implements ShoppingCartService {

    private Map<Long, CartItem> map = new HashMap<>();

    @Override
    public void add(CartItem item) {
        CartItem existedItem = map.get(item.getBookId());
        if (existedItem != null) {
            int newQty = existedItem.getQuantity() + item.getQuantity();
            if (newQty < 1) newQty = 1;
            if (newQty > 25) newQty = 25;
            existedItem.setQuantity(newQty);
        } else {
            if (item.getQuantity() < 1) item.setQuantity(1);
            if (item.getQuantity() > 25) item.setQuantity(25);
            map.put(item.getBookId(), item);
        }
    }

    @Override
    public void remove(Long bookId) {
        map.remove(bookId);
    }

    @Override
    public CartItem update(Long bookId, int quantity) {
        CartItem item = map.get(bookId);
        if (item != null) {
            if (quantity < 1) quantity = 1;
            if (quantity > 25) quantity = 25;
            item.setQuantity(quantity);
        }
        return item;
    }

    @Override
    public void clear() {
        map.clear();
    }

    @Override
    public Collection<CartItem> getItems() {
        return map.values();
    }

    @Override
    public int getCount() {
        return map.values().stream().mapToInt(CartItem::getQuantity).sum();
    }

    @Override
    public BigDecimal getAmount() {
        return map.values().stream()
                .map(item -> item.getPrice().multiply(new BigDecimal(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
