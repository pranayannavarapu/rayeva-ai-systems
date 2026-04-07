package com.rayeva.ai.model;

import jakarta.persistence.*;

@Entity
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(length = 2000)
    private String description;

    private String category;
    private String subCategory;

    @Column(length = 1000)
    private String seoTags;

    @Column(length = 1000)
    private String sustainabilityFilters;

    // Getters & Setters
    public Long getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getSubCategory() { return subCategory; }
    public void setSubCategory(String subCategory) { this.subCategory = subCategory; }

    public String getSeoTags() { return seoTags; }
    public void setSeoTags(String seoTags) { this.seoTags = seoTags; }

    public String getSustainabilityFilters() { return sustainabilityFilters; }
    public void setSustainabilityFilters(String sustainabilityFilters) {
        this.sustainabilityFilters = sustainabilityFilters;
    }
}
