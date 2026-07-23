package com.poly.lumina.controller.client;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    private final com.poly.lumina.service.BookService bookService;

    public HomeController(com.poly.lumina.service.BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping({"/", "/index", "/home"})
    public String index(org.springframework.ui.Model model) {
        model.addAttribute("topSellingBooks", bookService.getTopSellingBooks(4));
        return "page/client/index";
    }

    @GetMapping("/404")
    public String notFound() {
        return "page/client/404";
    }
}
