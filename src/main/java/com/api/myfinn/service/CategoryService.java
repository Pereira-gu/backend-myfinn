package com.api.myfinn.service;

import com.api.myfinn.dto.CategoryRequestDTO;
import com.api.myfinn.dto.CategoryResponseDTO;
import com.api.myfinn.model.Category;
import com.api.myfinn.model.User;
import com.api.myfinn.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    // CRIAR CATEGORIA
    public CategoryResponseDTO createCategory(CategoryRequestDTO data, User loggedUser) {
        Category category = new Category();
        category.setName(data.name());
        category.setIcon(data.icon());
        category.setColor(data.color());
        category.setUser(loggedUser);
        Category savedCategory = categoryRepository.save(category);
        return new CategoryResponseDTO(savedCategory.getId(), savedCategory.getName(), savedCategory.getIcon(), savedCategory.getColor()
        );
    }

    // LISTAR CATEGORIAS DO USUÁRIO
    public List<CategoryResponseDTO> getUserCategories(User loggedUser) {
        List<Category> categories = categoryRepository.findByUserId(loggedUser.getId());
        return categories.stream()
                .map(cat -> new CategoryResponseDTO(cat.getId(), cat.getName(), cat.getIcon(), cat.getColor()))
                .collect(Collectors.toList());
    }
}