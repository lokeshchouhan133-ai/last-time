package com.finance.manager.repository;

import com.finance.manager.entity.Category;
import com.finance.manager.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Category entity persistence operations.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * Returns all default (system) categories plus all custom categories belonging to this user.
     */
    @Query("SELECT c FROM Category c WHERE c.user IS NULL OR c.user = :user")
    List<Category> findAllAccessibleByUser(@Param("user") User user);

    /**
     * Finds a category by name accessible to the given user (default or user-owned).
     */
    @Query("SELECT c FROM Category c WHERE c.name = :name AND (c.user IS NULL OR c.user = :user)")
    Optional<Category> findByNameAndUser(@Param("name") String name, @Param("user") User user);

    /**
     * Finds a custom category belonging to the given user by name.
     */
    Optional<Category> findByNameAndUserAndCustomTrue(String name, User user);

    /**
     * Checks if a custom category with this name already exists for a user.
     */
    boolean existsByNameAndUser(String name, User user);

    /**
     * Returns all default (non-custom) categories.
     */
    List<Category> findByCustomFalse();
}
