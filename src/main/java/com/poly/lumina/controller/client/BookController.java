package com.poly.lumina.controller.client;

import com.poly.lumina.entity.Book;
import com.poly.lumina.entity.Category;
import com.poly.lumina.service.BookService;
import com.poly.lumina.service.CategoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class BookController {

    private final BookService bookService;
    private final CategoryService categoryService;

    public BookController(BookService bookService, CategoryService categoryService) {
        this.bookService = bookService;
        this.categoryService = categoryService;
    }

    @GetMapping("/catalog")
    public String catalog(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "categoryId", required = false) Integer categoryId,
            @RequestParam(name = "minPrice", required = false) java.math.BigDecimal minPrice,
            @RequestParam(name = "maxPrice", required = false) java.math.BigDecimal maxPrice,
            @RequestParam(name = "sort", required = false) String sort,
            Model model
    ) {
        org.springframework.data.domain.Sort sortObj = org.springframework.data.domain.Sort.unsorted();
        if ("price_asc".equals(sort)) {
            sortObj = org.springframework.data.domain.Sort.by("price").ascending();
        } else if ("price_desc".equals(sort)) {
            sortObj = org.springframework.data.domain.Sort.by("price").descending();
        }
        
        Pageable pageable = PageRequest.of(page, 6, sortObj);
        Page<Book> bookPage = bookService.getBooks(null, categoryId, minPrice, maxPrice, pageable);
        List<Category> categories = categoryService.getAllCategories();
        
        model.addAttribute("bookPage", bookPage);
        model.addAttribute("categories", categories);
        model.addAttribute("currentCategoryId", categoryId);
        model.addAttribute("currentMinPrice", minPrice);
        model.addAttribute("currentMaxPrice", maxPrice);
        model.addAttribute("currentSort", sort);
        
        return "page/client/book-catalog";
    }

    @GetMapping("/book/{id}")
    public String bookDetail(@PathVariable Long id, Model model) {
        Book book = bookService.getBookById(id);
        if (book == null) {
            return "redirect:/catalog";
        }
        model.addAttribute("book", book);
        if (book.getCreatedAt() != null) {
            String formattedDate = java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy")
                    .withZone(java.time.ZoneId.systemDefault())
                    .format(book.getCreatedAt());
            model.addAttribute("formattedDate", formattedDate);
        }
        return "page/client/book-detail";
    }

    @GetMapping("/author")
    public String author() {
        return "page/client/author";
    }
}
