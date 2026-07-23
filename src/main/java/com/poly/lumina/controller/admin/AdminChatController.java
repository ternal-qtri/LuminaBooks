package com.poly.lumina.controller.admin;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminChatController {

    @GetMapping("/chat-admin")
    public String chatAdmin() {
        return "page/admin/chat-admin";
    }
}
