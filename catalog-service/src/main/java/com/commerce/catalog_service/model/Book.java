package com.commerce.catalog_service.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "books")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(unique = true)
    private String isbn;

    @Column
    private String title;

    @Column
    private String author;

    @Column
    private String description;

    @Column
    private BigDecimal price;

    @Column
    private Integer stock;

    @Column
    private String imageUrl;
}
