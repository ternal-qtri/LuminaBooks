package com.poly.lumina.controller.client;

import com.poly.lumina.dto.CartItem;
import com.poly.lumina.entity.Book;
import com.poly.lumina.service.BookService;
import com.poly.lumina.service.ShoppingCartService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private ShoppingCartService cartService;

    @Autowired
    private BookService bookService;

    @GetMapping
    public String cart(Model model) {
        model.addAttribute("cartItems", cartService.getItems());
        model.addAttribute("totalAmount", cartService.getAmount());
        return "page/client/cart";
    }

    @PostMapping("/add")
    public String add(@RequestParam("bookId") Long bookId, @RequestParam(value = "quantity", defaultValue = "1") int quantity, HttpServletRequest request) {
        Book book = bookService.getBookById(bookId);
        if (book != null) {
            CartItem item = new CartItem(book.getId(), book.getTitle(), book.getImage(), book.getPrice(), quantity);
            cartService.add(item);
        }
        String referer = request.getHeader("Referer");
        if (referer != null) {
            return "redirect:" + referer;
        }
        return "redirect:/cart";
    }

    @PostMapping("/update")
    public String update(@RequestParam("bookId") Long bookId, @RequestParam("quantity") int quantity) {
        cartService.update(bookId, quantity);
        return "redirect:/cart";
    }

    @GetMapping("/remove/{bookId}")
    public String remove(@PathVariable("bookId") Long bookId) {
        cartService.remove(bookId);
        return "redirect:/cart";
    }

    @Autowired
    private com.poly.lumina.repository.UserRepository userRepository;

    @GetMapping("/checkout")
    public String checkout(Model model, org.springframework.security.core.Authentication authentication, org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        if (cartService.getItems().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Giỏ hàng đang trống");
            return "redirect:/cart";
        }
        
        if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_STAFF") || a.getAuthority().equals("ROLE_ADMIN"))) {
            redirectAttributes.addFlashAttribute("error", "Tài khoản quản trị không được phép mua hàng");
            return "redirect:/cart";
        }

        if (authentication != null) {
            String username = authentication.getName();
            com.poly.lumina.entity.User user = userRepository.findByUsername(username).orElse(null);
            if (user != null) {
                model.addAttribute("phone", user.getPhone());
                model.addAttribute("address", user.getAddress());
                
                String[] names = user.getFullname().split(" ", 2);
                if (names.length > 1) {
                    model.addAttribute("firstName", names[0]);
                    model.addAttribute("lastName", names[1]);
                } else {
                    model.addAttribute("firstName", user.getFullname());
                    model.addAttribute("lastName", "");
                }
                model.addAttribute("email", user.getEmail());
            }
        }

        model.addAttribute("cartItems", cartService.getItems());
        model.addAttribute("totalAmount", cartService.getAmount());
        return "page/client/checkout";
    }

    @Autowired
    private com.poly.lumina.service.OrderService orderService;

    @PostMapping("/checkout")
    public String processCheckout(@RequestParam("phone") String phone, @RequestParam("address") String address, org.springframework.security.core.Authentication authentication, org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        if (cartService.getItems().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Giỏ hàng đang trống");
            return "redirect:/cart";
        }
        
        if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_STAFF") || a.getAuthority().equals("ROLE_ADMIN"))) {
            redirectAttributes.addFlashAttribute("error", "Tài khoản quản trị không được phép mua hàng");
            return "redirect:/cart";
        }

        if (authentication != null) {
            String username = authentication.getName();
            com.poly.lumina.entity.User user = userRepository.findByUsername(username).orElse(null);
            if (user != null) {
                orderService.placeOrder(user, phone, address, cartService.getItems(), cartService.getAmount());
                cartService.clear();
                return "redirect:/order-success";
            }
        }
        return "redirect:/auth/login";
    }
}
