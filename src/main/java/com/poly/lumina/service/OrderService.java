package com.poly.lumina.service;

import com.poly.lumina.dto.CartItem;
import com.poly.lumina.entity.Book;
import com.poly.lumina.entity.Order;
import com.poly.lumina.entity.OrderDetail;
import com.poly.lumina.entity.OrderStatus;
import com.poly.lumina.entity.User;
import com.poly.lumina.exception.BusinessException;
import com.poly.lumina.exception.NotFoundException;
import com.poly.lumina.repository.BookRepository;
import com.poly.lumina.repository.OrderRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;
    private final NotificationService notificationService;

    /**
     * Tạo đơn hàng từ giỏ. Giá lấy lại từ DB (không tin giá lưu trong session),
     * kiểm tra và trừ tồn kho trong cùng một transaction.
     */
    @Transactional
    public Order placeOrder(User user, String phone, String address, Collection<CartItem> cartItems) {
        if (cartItems.isEmpty()) {
            throw new BusinessException("Giỏ hàng đang trống");
        }

        Order order = new Order();
        order.setUser(user);
        order.setPhone(phone);
        order.setAddress(address);
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(Instant.now());

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cartItems) {
            Book book = bookRepository.findById(item.getBookId())
                    .filter(b -> Boolean.TRUE.equals(b.getIsActive()))
                    .orElseThrow(() -> new BusinessException("Sách \"" + item.getTitle() + "\" không còn bán"));
            if (book.getQuantity() < item.getQuantity()) {
                throw new BusinessException("Sách \"" + book.getTitle() + "\" chỉ còn " + book.getQuantity() + " cuốn");
            }
            book.setQuantity(book.getQuantity() - item.getQuantity());

            OrderDetail detail = new OrderDetail();
            detail.setBook(book);
            detail.setPrice(book.getPrice());
            detail.setQuantity(item.getQuantity());
            order.addDetail(detail);

            total = total.add(book.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }
        order.setTotalAmount(total);

        // Lần đầu đặt hàng: lưu luôn SĐT / địa chỉ vào hồ sơ để lần sau điền sẵn
        if (!StringUtils.hasText(user.getPhone())) user.setPhone(phone);
        if (!StringUtils.hasText(user.getAddress())) user.setAddress(address);

        Order saved = orderRepository.save(order);
        notificationService.send(user, "Đặt hàng thành công",
                "Đơn hàng #ORD-" + saved.getId() + " của bạn đã được ghi nhận và đang chờ xử lý.");
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Order> getOrdersOfUser(Long userId) {
        return orderRepository.findByUser_IdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public Order getById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy đơn hàng #" + id));
    }

    /** Khách chỉ xem được đơn của chính mình; đơn của người khác coi như không tồn tại. */
    @Transactional(readOnly = true)
    public Order getOrderOfUser(Long orderId, Long userId) {
        Order order = getById(orderId);
        if (!order.getUser().getId().equals(userId)) {
            throw new NotFoundException("Không tìm thấy đơn hàng #" + orderId);
        }
        return order;
    }

    @Transactional
    public void cancelByCustomer(Long orderId, Long userId) {
        Order order = getOrderOfUser(orderId, userId);
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new BusinessException("Chỉ có thể hủy đơn hàng đang chờ xác nhận");
        }
        cancel(order);
    }

    @Transactional
    public void updateStatusByAdmin(Long orderId, OrderStatus newStatus, String cancelReason) {
        Order order = getById(orderId);
        if (!order.getStatus().canTransitionTo(newStatus)) {
            throw new BusinessException("Không thể chuyển đơn từ \"" + order.getStatus().getLabel()
                    + "\" sang \"" + newStatus.getLabel() + "\"");
        }

        String content;
        if (newStatus == OrderStatus.CANCELLED) {
            cancel(order);
            content = "Đơn hàng của bạn đã bị hủy. Lý do: "
                    + (StringUtils.hasText(cancelReason) ? cancelReason : "Không có lý do cụ thể.");
        } else {
            order.setStatus(newStatus);
            content = "Đơn hàng của bạn đã được chuyển sang trạng thái: " + newStatus.getLabel();
        }
        notificationService.send(order.getUser(), "Cập nhật đơn hàng #ORD-" + order.getId(), content);
    }

    @Transactional(readOnly = true)
    public Page<Order> searchForAdmin(String keyword, String filterDate, OrderStatus status, Pageable pageable) {
        Specification<Order> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(keyword)) {
                String like = "%" + keyword.trim().toLowerCase() + "%";
                List<Predicate> any = new ArrayList<>(List.of(
                        cb.like(cb.lower(root.get("user").get("fullname")), like),
                        cb.like(cb.lower(root.get("user").get("username")), like)));
                Long id = parseOrderId(keyword);
                if (id != null) {
                    any.add(cb.equal(root.get("id"), id));
                }
                predicates.add(cb.or(any.toArray(Predicate[]::new)));
            }

            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            Instant from = startDateOf(filterDate);
            if (from != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), from));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
        return orderRepository.findAll(spec, pageable);
    }

    /** Hủy đơn và hoàn lại số lượng sách vào kho. */
    private void cancel(Order order) {
        for (OrderDetail detail : order.getDetails()) {
            Book book = detail.getBook();
            book.setQuantity(book.getQuantity() + detail.getQuantity());
        }
        order.setStatus(OrderStatus.CANCELLED);
    }

    /** Cho phép tìm theo "#ORD-12", "ORD-12" hoặc "12". */
    private Long parseOrderId(String keyword) {
        try {
            return Long.parseLong(keyword.trim().toUpperCase().replace("#", "").replace("ORD-", ""));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Instant startDateOf(String filterDate) {
        if (filterDate == null) return null;
        Instant now = Instant.now();
        return switch (filterDate) {
            case "7days" -> now.minus(7, ChronoUnit.DAYS);
            case "30days" -> now.minus(30, ChronoUnit.DAYS);
            case "this_month" -> LocalDate.now().withDayOfMonth(1).atStartOfDay(ZoneId.systemDefault()).toInstant();
            default -> null;
        };
    }
}
