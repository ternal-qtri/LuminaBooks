package com.poly.lumina.service;

import com.poly.lumina.entity.Book;
import com.poly.lumina.repository.BookRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final CloudinaryService cloudinaryService;

    public BookService(BookRepository bookRepository, CloudinaryService cloudinaryService) {
        this.bookRepository = bookRepository;
        this.cloudinaryService = cloudinaryService;
    }

    public Page<Book> getBooks(String keyword, Integer categoryId, java.math.BigDecimal minPrice, java.math.BigDecimal maxPrice, Pageable pageable) {
        String kw = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;
        return bookRepository.findByFilters(kw, categoryId, minPrice, maxPrice, pageable);
    }

    public Book getBookById(Long id) {
        Optional<Book> optional = bookRepository.findById(id);
        return optional.orElse(null);
    }

    public Book saveBook(Book book, MultipartFile imageFile) throws IOException {
        if (imageFile != null && !imageFile.isEmpty()) {
            String imageUrl = cloudinaryService.uploadFileAndGetUrl(imageFile, "books");
            book.setImage(imageUrl);
        }
        return bookRepository.save(book);
    }

    public void deleteBook(Long id) {
        bookRepository.deleteById(id);
    }

    public java.util.List<Book> getTopSellingBooks(int limit) {
        return bookRepository.findTopSellingBooks(org.springframework.data.domain.PageRequest.of(0, limit)).getContent();
    }
}
