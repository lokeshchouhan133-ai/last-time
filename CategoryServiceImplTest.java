package com.finance.manager.service;

import com.finance.manager.dto.request.CategoryRequest;
import com.finance.manager.dto.response.CategoryListResponse;
import com.finance.manager.dto.response.CategoryResponse;
import com.finance.manager.dto.response.MessageResponse;
import com.finance.manager.entity.Category;
import com.finance.manager.entity.TransactionType;
import com.finance.manager.entity.User;
import com.finance.manager.exception.BadRequestException;
import com.finance.manager.exception.ConflictException;
import com.finance.manager.exception.ForbiddenException;
import com.finance.manager.repository.CategoryRepository;
import com.finance.manager.repository.TransactionRepository;
import com.finance.manager.repository.UserRepository;
import com.finance.manager.service.impl.CategoryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock private CategoryRepository categoryRepository;
    @Mock private UserRepository userRepository;
    @Mock private TransactionRepository transactionRepository;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    private User user;
    private Category defaultCategory;
    private Category customCategory;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).username("test@example.com").build();
        defaultCategory = Category.builder().id(1L).name("Salary")
                .type(TransactionType.INCOME).custom(false).build();
        customCategory = Category.builder().id(2L).name("Freelance")
                .type(TransactionType.INCOME).custom(true).user(user).build();
    }

    @Test
    void getAllCategories_returnsAll() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(categoryRepository.findAllAccessibleByUser(user))
                .thenReturn(List.of(defaultCategory, customCategory));

        CategoryListResponse response = categoryService.getAllCategories("test@example.com");

        assertThat(response.getCategories()).hasSize(2);
    }

    @Test
    void createCustomCategory_success() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(categoryRepository.existsByNameAndUser(anyString(), any())).thenReturn(false);
        when(categoryRepository.findByCustomFalse()).thenReturn(List.of(defaultCategory));
        when(categoryRepository.save(any(Category.class))).thenReturn(customCategory);

        CategoryRequest request = new CategoryRequest();
        request.setName("Freelance");
        request.setType(TransactionType.INCOME);

        CategoryResponse response = categoryService.createCustomCategory("test@example.com", request);

        assertThat(response.getName()).isEqualTo("Freelance");
        assertThat(response.isCustom()).isTrue();
    }

    @Test
    void createCustomCategory_duplicate_throwsConflict() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(categoryRepository.existsByNameAndUser(anyString(), any())).thenReturn(true);

        CategoryRequest request = new CategoryRequest();
        request.setName("Freelance");
        request.setType(TransactionType.INCOME);

        assertThatThrownBy(() -> categoryService.createCustomCategory("test@example.com", request))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void createCustomCategory_conflictsWithDefault_throwsConflict() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(categoryRepository.existsByNameAndUser(anyString(), any())).thenReturn(false);
        when(categoryRepository.findByCustomFalse()).thenReturn(List.of(defaultCategory));

        CategoryRequest request = new CategoryRequest();
        request.setName("salary"); // case-insensitive match
        request.setType(TransactionType.INCOME);

        assertThatThrownBy(() -> categoryService.createCustomCategory("test@example.com", request))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void deleteCustomCategory_success() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(categoryRepository.findByNameAndUserAndCustomTrue(anyString(), any()))
                .thenReturn(Optional.of(customCategory));
        when(transactionRepository.existsByCategoryAndUser(any(), any())).thenReturn(false);

        MessageResponse response = categoryService.deleteCustomCategory("test@example.com", "Freelance");

        assertThat(response.getMessage()).isEqualTo("Category deleted successfully");
        verify(categoryRepository).delete(customCategory);
    }

    @Test
    void deleteCustomCategory_hasTransactions_throwsBadRequest() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(categoryRepository.findByNameAndUserAndCustomTrue(anyString(), any()))
                .thenReturn(Optional.of(customCategory));
        when(transactionRepository.existsByCategoryAndUser(any(), any())).thenReturn(true);

        assertThatThrownBy(() -> categoryService.deleteCustomCategory("test@example.com", "Freelance"))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void deleteCustomCategory_defaultCategory_throwsForbidden() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(categoryRepository.findByNameAndUserAndCustomTrue(anyString(), any()))
                .thenReturn(Optional.empty());
        when(categoryRepository.findByCustomFalse()).thenReturn(List.of(defaultCategory));

        assertThatThrownBy(() -> categoryService.deleteCustomCategory("test@example.com", "Salary"))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void deleteCustomCategory_notFound_throwsNotFound() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(categoryRepository.findByNameAndUserAndCustomTrue(anyString(), any()))
                .thenReturn(Optional.empty());
        when(categoryRepository.findByCustomFalse()).thenReturn(List.of(defaultCategory));

        assertThatThrownBy(() -> categoryService.deleteCustomCategory("test@example.com", "Ghost"))
                .isInstanceOf(com.finance.manager.exception.ResourceNotFoundException.class);
    }
}
