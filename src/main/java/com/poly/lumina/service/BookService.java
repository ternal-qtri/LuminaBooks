package com.poly.lumina.service;

import com.poly.lumina.entity.Book;
import com.poly.lumina.exception.NotFoundException;
import com.poly.lumina.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final CloudinaryService cloudinaryService;

    @Transactional(readOnly = true)
    public Page<Book> searchActiveBooks(String keyword, Integer categoryId,
                                       BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        return bookRepository.findByFilters(true, normalize(keyword), categoryId, minPrice, maxPrice, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Book> searchAllBooks(String keyword, Integer categoryId, Pageable pageable) {
        return bookRepository.findByFilters(false, normalize(keyword), categoryId, null, null, pageable);
    }

    @Transactional(readOnly = true)
    public Book getById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy sách #" + id));
    }

    /** Sách đang bán, dùng cho trang khách (sách đã ẩn coi như không tồn tại). */
    @Transactional(readOnly = true)
    public Book getActiveById(Long id) {
        Book book = getById(id);
        if (!Boolean.TRUE.equals(book.getIsActive())) {
            throw new NotFoundException("Sách #" + id + " không còn bán");
        }
        return book;
    }

    @Transactional(readOnly = true)
    public List<Book> getTopSellingBooks(int limit) {
        return bookRepository.findTopSellingBooks(PageRequest.of(0, limit)).getContent();
    }

    /** Thêm mới hoặc cập nhật. Khi sửa mà không chọn ảnh mới thì giữ ảnh cũ. */
    @Transactional
    public Book save(Book book, MultipartFile imageFile) throws IOException {
        if (book.getId() != null) {
            Book existing = getById(book.getId());
            book.setImage(existing.getImage());
            book.setCreatedAt(existing.getCreatedAt());
        } else {
            book.setCreatedAt(Instant.now());
        }
        if (book.getIsActive() == null) {
            book.setIsActive(true);
        }
        if (imageFile != null && !imageFile.isEmpty()) {
            book.setImage(cloudinaryService.uploadFileAndGetUrl(imageFile, "books"));
        }
        return bookRepository.save(book);
    }

    /** Ẩn sách thay vì xóa để không làm hỏng các đơn hàng cũ đang tham chiếu tới sách. */
    @Transactional
    public void hide(Long id) {
        getById(id).setIsActive(false);
    }

    private String normalize(String keyword) {
        return StringUtils.hasText(keyword) ? keyword.trim() : null;
    }
}
