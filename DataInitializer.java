package com.finance.manager.config;

import com.finance.manager.entity.Category;
import com.finance.manager.entity.TransactionType;
import com.finance.manager.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds the database with default categories on application startup.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements ApplicationRunner {

    private final CategoryRepository categoryRepository;

    @Override
    public void run(ApplicationArguments args) {
        if (categoryRepository.findByCustomFalse().isEmpty()) {
            List<Category> defaults = List.of(
                Category.builder().name("Salary").type(TransactionType.INCOME).custom(false).build(),
                Category.builder().name("Food").type(TransactionType.EXPENSE).custom(false).build(),
                Category.builder().name("Rent").type(TransactionType.EXPENSE).custom(false).build(),
                Category.builder().name("Transportation").type(TransactionType.EXPENSE).custom(false).build(),
                Category.builder().name("Entertainment").type(TransactionType.EXPENSE).custom(false).build(),
                Category.builder().name("Healthcare").type(TransactionType.EXPENSE).custom(false).build(),
                Category.builder().name("Utilities").type(TransactionType.EXPENSE).custom(false).build()
            );
            categoryRepository.saveAll(defaults);
            log.info("Default categories initialized.");
        }
    }
}
