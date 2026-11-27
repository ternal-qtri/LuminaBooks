package com.poly.lumina.controller.client;

import com.poly.lumina.entity.Book;
import com.poly.lumina.service.BookService;
import com.poly.lumina.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Controller
@RequiredArgsConstructor
public class BookController {

    private static final int PAGE_SIZE = 6;
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy").withZone(ZoneId.systemDefault());

    private final BookService bookService;
    private final CategoryService categoryService;

    @GetMapping("/catalog")
    public String catalog(@RequestParam(defaultValue = "0") int page,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(required = false) Integer categoryId,
                          @RequestParam(required = false) BigDecimal minPrice,
                          @RequestParam(required = false) BigDecimal maxPrice,
                          @RequestParam(required = false) String sort,
                          Model model) {
        Sort sortBy = switch (sort == null ? "" : sort) {
            case "price_asc" -> Sort.by("price").ascending();
            case "price_desc" -> Sort.by("price").descending();
            default -> Sort.by("createdAt").descending();
        };

        model.addAttribute("bookPage", bookService.searchActiveBooks(
                keyword, categoryId, minPrice, maxPrice, PageRequest.of(page, PAGE_SIZE, sortBy)));
        model.addAttribute("categories", categoryService.getAll());
        model.addAttribute("currentKeyword", keyword);
        model.addAttribute("currentCategoryId", categoryId);
        model.addAttribute("currentMinPrice", minPrice);
        model.addAttribute("currentMaxPrice", maxPrice);
        model.addAttribute("currentSort", sort);
        return "page/client/book-catalog";
    }

    @GetMapping("/book/{id}")
    public String bookDetail(@PathVariable Long id, Model model) {
        Book book = bookService.getActiveById(id);
        model.addAttribute("book", book);
        if (book.getCreatedAt() != null) {
            model.addAttribute("formattedDate", DATE_FORMAT.format(book.getCreatedAt()));
        }
        return "page/client/book-detail";
    }
}
