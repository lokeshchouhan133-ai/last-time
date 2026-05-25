package com.finance.manager.service.impl;

import com.finance.manager.dto.request.CategoryRequest;
import com.finance.manager.dto.response.CategoryListResponse;
import com.finance.manager.dto.response.CategoryResponse;
import com.finance.manager.dto.response.MessageResponse;
import com.finance.manager.entity.Category;
import com.finance.manager.entity.User;
import com.finance.manager.exception.BadRequestException;
import com.finance.manager.exception.ConflictException;
import com.finance.manager.exception.ForbiddenException;
import com.finance.manager.exception.ResourceNotFoundException;
import com.finance.manager.repository.CategoryRepository;
import com.finance.manager.repository.TransactionRepository;
import com.finance.manager.repository.UserRepository;
import com.finance.manager.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of CategoryService handling category CRUD operations.
 */
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    @Override
    public CategoryListResponse getAllCategories(String username) {
        User user = getUser(username);
        List<CategoryResponse> categories = categoryRepository.findAllAccessibleByUser(user)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return new CategoryListResponse(categories);
    }

    @Override
    public CategoryResponse createCustomCategory(String username, CategoryRequest request) {
        User user = getUser(username);

        // Check for duplicate against user's own custom categories
        if (categoryRepository.existsByNameAndUser(request.getName(), user)) {
            throw new ConflictException("Category name already exists: " + request.getName());
        }

        // Check against default categories (case-sensitive match)
        boolean defaultExists = categoryRepository.findByCustomFalse().stream()
                .anyMatch(c -> c.getName().equalsIgnoreCase(request.getName()));
        if (defaultExists) {
            throw new ConflictException(
                    "Category name conflicts with a default category: " + request.getName());
        }

        Category category = Category.builder()
                .name(request.getName())
                .type(request.getType())
                .custom(true)
                .user(user)
                .build();
        Category saved = categoryRepository.save(category);
        return toResponse(saved);
    }

    @Override
    public MessageResponse deleteCustomCategory(String username, String categoryName) {
        User user = getUser(username);

        Category category = categoryRepository.findByNameAndUserAndCustomTrue(categoryName, user)
                .orElseThrow(() -> {
                    // Distinguish between default category (403) and not found (404)
                    boolean isDefault = categoryRepository.findByCustomFalse().stream()
                            .anyMatch(c -> c.getName().equals(categoryName));
                    if (isDefault) {
                        return new ForbiddenException(
                                "Cannot delete default category: " + categoryName);
                    }
                    return new ResourceNotFoundException(
                            "Custom category not found: " + categoryName);
                });

        if (transactionRepository.existsByCategoryAndUser(category, user)) {
            throw new BadRequestException(
                    "Cannot delete category that is referenced by existing transactions");
        }

        categoryRepository.delete(category);
        return new MessageResponse("Category deleted successfully");
    }

    private CategoryResponse toResponse(Category category) {
        return CategoryResponse.builder()
                .name(category.getName())
                .type(category.getType())
                .isCustom(category.isCustom())
                .build();
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }
}
