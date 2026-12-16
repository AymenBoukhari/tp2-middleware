package com.app.listings.web.dto;

import com.app.listings.domain.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class ListingRequestDto {

    @NotBlank(message = "title is required")
    @Size(max = 120, message = "title must be at most 120 characters")
    private String title;

    @Size(max = 2000, message = "description must be at most 2000 characters")
    private String description;

    @NotNull(message = "price is required")
    @Positive(message = "price must be greater than 0")
    private BigDecimal price;

    @NotNull(message = "category is required")
    private Category category;

    private Boolean active;

    public ListingRequestDto() {
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public Category getCategory() { return category; }
    public Boolean getActive() { return active; }

    public ListingRequestDto withTitle(String title) { this.title = title; return this; }
    public ListingRequestDto withDescription(String description) { this.description = description; return this; }
    public ListingRequestDto withPrice(BigDecimal price) { this.price = price; return this; }
    public ListingRequestDto withCategory(Category category) { this.category = category; return this; }
    public ListingRequestDto withActive(Boolean active) { this.active = active; return this; }
}