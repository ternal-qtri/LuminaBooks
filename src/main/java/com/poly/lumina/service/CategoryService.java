package com.poly.lumina.service;

import com.poly.lumina.entity.Category;
import com.poly.lumina.exception.BusinessException;
import com.poly.lumina.repository.BookRepository;
import com.poly.lumina.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;

    @Transactional(readOnly = true)
    public Page<Category> search(String keyword, Pageable pageable) {
        if (StringUtils.hasText(keyword)) {
            return categoryRepository.findByNameContainingIgnoreCase(keyword.trim(), pageable);
        }
        return categoryRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public List<Category> getAll() {
        return categoryRepository.findAll();
    }

    @Transactional
    public Category save(Category category) {
        return categoryRepository.save(category);
    }

    @Transactional
    public void delete(Integer id) {
        if (bookRepository.existsByCategory_Id(id)) {
            throw new BusinessException("Không thể xóa thể loại đang có sách. Hãy chuyển sách sang thể loại khác trước.");
        }
        categoryRepository.deleteById(id);
    }
}
