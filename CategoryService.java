package com.finance.manager.service;

import com.finance.manager.dto.request.CategoryRequest;
import com.finance.manager.dto.response.CategoryListResponse;
import com.finance.manager.dto.response.CategoryResponse;
import com.finance.manager.dto.response.MessageResponse;

/**
 * Service interface for category management operations.
 */
public interface CategoryService {

    CategoryListResponse getAllCategories(String username);

    CategoryResponse createCustomCategory(String username, CategoryRequest request);

    MessageResponse deleteCustomCategory(String username, String categoryName);
}
