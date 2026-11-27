package com.poly.lumina.controller.admin;

import com.poly.lumina.entity.Category;
import com.poly.lumina.exception.BusinessException;
import com.poly.lumina.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminCategoryController {

    private static final int PAGE_SIZE = 10;

    private final CategoryService categoryService;

    @GetMapping("/category-management")
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "1") int page,
                       Model model) {
        Page<Category> categoryPage = categoryService.search(keyword, PageRequest.of(page - 1, PAGE_SIZE));

        model.addAttribute("categoryPage", categoryPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", categoryPage.getTotalPages());
        model.addAttribute("newCategory", new Category());
        return "page/admin/category-management";
    }

    @PostMapping("/category-save")
    public String save(@ModelAttribute("newCategory") Category category, RedirectAttributes ra) {
        categoryService.save(category);
        ra.addFlashAttribute("successMsg", "Đã lưu thể loại \"" + category.getName() + "\"");
        return "redirect:/admin/category-management";
    }

    @PostMapping("/category-delete/{id}")
    public String delete(@PathVariable Integer id, RedirectAttributes ra) {
        try {
            categoryService.delete(id);
            ra.addFlashAttribute("successMsg", "Đã xóa thể loại");
        } catch (BusinessException e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/admin/category-management";
    }
}
