package com.poly.lumina.controller.admin;

import com.poly.lumina.entity.Book;
import com.poly.lumina.service.BookService;
import com.poly.lumina.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminBookController {

    private static final int PAGE_SIZE = 10;

    private final BookService bookService;
    private final CategoryService categoryService;

    @GetMapping("/book-management")
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Integer categoryId,
                       @RequestParam(defaultValue = "1") int page,
                       Model model) {
        Page<Book> bookPage = bookService.searchAllBooks(keyword, categoryId,
                PageRequest.of(page - 1, PAGE_SIZE, Sort.by("id").descending()));

        model.addAttribute("bookPage", bookPage);
        model.addAttribute("categories", categoryService.getAll());
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", bookPage.getTotalPages());
        return "page/admin/book-management";
    }

    @GetMapping("/book-form")
    public String createForm(Model model) {
        return showForm(new Book(), model);
    }

    @GetMapping("/book-form/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        return showForm(bookService.getById(id), model);
    }

    @PostMapping("/book-save")
    public String save(@ModelAttribute("book") Book book,
                       @RequestParam("imageFile") MultipartFile imageFile,
                       Model model, RedirectAttributes ra) {
        try {
            bookService.save(book, imageFile);
        } catch (IOException e) {
            model.addAttribute("errorMessage", "Tải ảnh lên thất bại, vui lòng thử lại.");
            return showForm(book, model);
        }
        ra.addFlashAttribute("successMsg", "Đã lưu sách \"" + book.getTitle() + "\"");
        return "redirect:/admin/book-management";
    }

    /** "Xóa" trên giao diện = ẩn sách khỏi cửa hàng; đơn hàng cũ vẫn giữ nguyên. */
    @PostMapping("/book-delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        bookService.hide(id);
        ra.addFlashAttribute("successMsg", "Đã ẩn sách khỏi cửa hàng");
        return "redirect:/admin/book-management";
    }

    private String showForm(Book book, Model model) {
        model.addAttribute("book", book);
        model.addAttribute("categories", categoryService.getAll());
        return "page/admin/book-form";
    }
}
