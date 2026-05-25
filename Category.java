package com.finance.manager.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity representing a transaction category (default or custom).
 */
@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    /**
     * True if this is a user-created custom category; false for default system categories.
     * Named 'custom' to avoid Hibernate/Lombok isIs naming conflict.
     */
    @Column(name = "is_custom", nullable = false)
    private boolean custom;

    /**
     * Null for default/system categories; set to the owning user for custom categories.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
}
