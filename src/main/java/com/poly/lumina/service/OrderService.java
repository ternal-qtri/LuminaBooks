package com.poly.lumina.service;

import com.poly.lumina.dto.CartItem;
import com.poly.lumina.entity.Book;
import com.poly.lumina.entity.Order;
import com.poly.lumina.entity.OrderDetail;
import com.poly.lumina.entity.User;
import com.poly.lumina.repository.BookRepository;
import com.poly.lumina.repository.OrderDetailRepository;
import com.poly.lumina.repository.OrderRepository;
import com.poly.lumina.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.poly.lumina.repository.NotificationRepository;
import com.poly.lumina.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderDetailRepository orderDetailRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Transactional
    public Order placeOrder(User user, String phone, String address, Collection<CartItem> cartItems, BigDecimal totalAmount) {
        if (user.getPhone() == null || user.getPhone().isEmpty() || user.getAddress() == null || user.getAddress().isEmpty()) {
            user.setPhone(phone);
            user.setAddress(address);
            userRepository.save(user);
        }

        Order order = new Order();
        order.setUser(user);
        order.setPhone(phone);
        order.setAddress(address);
        order.setTotalAmount(totalAmount);
        order.setStatus("PENDING");
        order.setCreatedAt(Instant.now());
        
        Order savedOrder = orderRepository.save(order);

        for (CartItem item : cartItems) {
            Book book = bookRepository.findById(item.getBookId()).orElse(null);
            if (book != null) {
                OrderDetail detail = new OrderDetail();
                detail.setOrder(savedOrder);
                detail.setBook(book);
                detail.setPrice(item.getPrice());
                detail.setQuantity(item.getQuantity());
                orderDetailRepository.save(detail);
            }
        }
        
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle("Đặt hàng thành công");
        notification.setContent("Đơn hàng #ORD-" + savedOrder.getId() + " của bạn đã được ghi nhận và đang chờ xử lý.");
        notification.setIsRead(false);
        notification.setCreatedAt(Instant.now());
        notificationRepository.save(notification);
        
        return savedOrder;
    }

    @Transactional
    public boolean cancelOrder(Long orderId, String username) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order != null && order.getUser().getUsername().equals(username) && "PENDING".equals(order.getStatus())) {
            order.setStatus("CANCELLED");
            orderRepository.save(order);
            return true;
        }
        return false;
    }

    public Page<Order> getOrdersAdmin(String keyword, String filterDate, String status, Pageable pageable) {
        Specification<Order> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (keyword != null && !keyword.trim().isEmpty()) {
                String likeKeyword = "%" + keyword.trim().toLowerCase() + "%";
                Predicate namePredicate = cb.like(cb.lower(root.get("user").get("fullname")), likeKeyword);
                Predicate usernamePredicate = cb.like(cb.lower(root.get("user").get("username")), likeKeyword);
                
                try {
                    String cleanKeyword = keyword.trim().toUpperCase().replace("#ORD-", "");
                    Long idKeyword = Long.parseLong(cleanKeyword);
                    Predicate idPredicate = cb.equal(root.get("id"), idKeyword);
                    predicates.add(cb.or(namePredicate, usernamePredicate, idPredicate));
                } catch (NumberFormatException e) {
                    predicates.add(cb.or(namePredicate, usernamePredicate));
                }
            }

            if (status != null && !status.trim().isEmpty() && !status.equals("ALL")) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            if (filterDate != null && !filterDate.trim().isEmpty() && !filterDate.equals("all")) {
                Instant now = Instant.now();
                Instant startDate = null;
                
                ZonedDateTime zdtNow = ZonedDateTime.now(ZoneId.systemDefault());

                if (filterDate.equals("7days")) {
                    startDate = now.minus(7, ChronoUnit.DAYS);
                } else if (filterDate.equals("30days")) {
                    startDate = now.minus(30, ChronoUnit.DAYS);
                } else if (filterDate.equals("this_month")) {
                    startDate = zdtNow.with(TemporalAdjusters.firstDayOfMonth()).truncatedTo(ChronoUnit.DAYS).toInstant();
                }
                
                if (startDate != null) {
                    predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), startDate));
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return orderRepository.findAll(spec, pageable);
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }
    
    public List<OrderDetail> getOrderDetailsByOrderId(Long orderId) {
        return orderDetailRepository.findByOrder_Id(orderId);
    }

    @Transactional
    public boolean updateOrderStatusAdmin(Long orderId, String status, String cancelReason) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order != null) {
            if ("CANCELLED".equals(order.getStatus())) {
                return false;
            }
            
            String oldStatus = order.getStatus();
            
            order.setStatus(status);
            orderRepository.save(order);
            
            if (!oldStatus.equals(status)) {
                String statusName = status;
                switch (status) {
                    case "PENDING": statusName = "Chờ xác nhận"; break;
                    case "PROCESSING": statusName = "Đang xử lý"; break;
                    case "SHIPPING": statusName = "Đang giao hàng"; break;
                    case "COMPLETED": statusName = "Hoàn thành"; break;
                    case "CANCELLED": statusName = "Đã hủy"; break;
                }
                
                Notification notification = new Notification();
                notification.setUser(order.getUser());
                notification.setTitle("Cập nhật đơn hàng #ORD-" + order.getId());
                
                if ("CANCELLED".equals(status)) {
                    notification.setContent("Đơn hàng của bạn đã bị hủy. Lý do: " + (cancelReason != null && !cancelReason.isEmpty() ? cancelReason : "Không có lý do cụ thể."));
                } else {
                    notification.setContent("Đơn hàng của bạn đã được chuyển sang trạng thái: " + statusName);
                }
                
                notification.setIsRead(false);
                notification.setCreatedAt(Instant.now());
                notificationRepository.save(notification);
            }
            return true;
        }
        return false;
    }
}
