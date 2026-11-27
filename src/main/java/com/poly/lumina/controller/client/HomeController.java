package com.poly.lumina.controller.client;

import com.poly.lumina.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final BookService bookService;

    @GetMapping({"/", "/index", "/home"})
    public String index(Model model) {
        model.addAttribute("topSellingBooks", bookService.getTopSellingBooks(4));
        return "page/client/index";
    }
}
