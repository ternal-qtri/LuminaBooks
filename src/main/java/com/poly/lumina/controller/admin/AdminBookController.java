package com.poly.lumina.controller.admin;

import com.poly.lumina.entity.Book;
import com.poly.lumina.service.BookService;
import com.poly.lumina.service.CategoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Controller
@RequestMapping("/admin")
public class AdminBookController {

    private final BookService bookService;
    private final CategoryService categoryService;

    public AdminBookController(BookService bookService, CategoryService categoryService) {
        this.bookService = bookService;
        this.categoryService = categoryService;
    }

    @GetMapping("/book-management")
    public String bookManagement(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "categoryId", required = false) Integer categoryId,
            @RequestParam(name = "page", defaultValue = "1") int page,
            Model model) {

        int pageSize = 10;
        Pageable pageable = PageRequest.of(page - 1, pageSize);
        Page<Book> bookPage = bookService.getBooks(keyword, categoryId, null, null, pageable);

        model.addAttribute("bookPage", bookPage);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", bookPage.getTotalPages());

        return "page/admin/book-management";
    }

    @GetMapping("/book-form")
    public String bookForm(Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "page/admin/book-form";
    }

    @GetMapping("/book-form/{id}")
    public String bookFormEdit(@PathVariable("id") Long id, Model model) {
        Book book = bookService.getBookById(id);
        if (book == null) {
            return "redirect:/admin/book-management";
        }
        model.addAttribute("book", book);
        model.addAttribute("categories", categoryService.getAllCategories());
        return "page/admin/book-form";
    }

    @PostMapping("/book-save")
    public String saveBook(@ModelAttribute("book") Book book,
                           @RequestParam("imageFile") MultipartFile imageFile) {
        try {
            if (book.getCreatedAt() == null) {
                book.setCreatedAt(java.time.Instant.now());
            }
            if (book.getIsActive() == null) {
                book.setIsActive(true);
            }
            // If editing and no new image is provided, keep the old one (managed inside form logic or here)
            if (book.getId() != null && (imageFile == null || imageFile.isEmpty())) {
                Book existingBook = bookService.getBookById(book.getId());
                if (existingBook != null) {
                    book.setImage(existingBook.getImage());
                    book.setCreatedAt(existingBook.getCreatedAt());
                }
            }

            bookService.saveBook(book, imageFile);
        } catch (IOException e) {
            e.printStackTrace();
            // Handle error, maybe add flash attribute
        }
        return "redirect:/admin/book-management";
    }

    @GetMapping("/book-delete/{id}")
    public String deleteBook(@PathVariable("id") Long id) {
        bookService.deleteBook(id);
        return "redirect:/admin/book-management";
    }
}
