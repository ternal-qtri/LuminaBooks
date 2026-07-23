package com.poly.lumina.controller.client;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SupportController {

    @GetMapping("/chat-support")
    public String chatSupport() {
        return "page/client/chat-support";
    }
}
