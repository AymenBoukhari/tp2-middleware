package com.app.listings.web.dto;

import com.app.listings.domain.Category;
import com.app.listings.domain.entity.Listing;

import java.math.BigDecimal;
import java.time.Instant;

public class ListingResponseDto {

    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private Category category;
    private Instant creationDate;

    public ListingResponseDto() {
    }

    public static ListingResponseDto from(Listing listing) {
        if (listing == null) {
            return null;
        }
        return new ListingResponseDto()
                .withId(listing.getId())
                .withTitle(listing.getTitle())
                .withDescription(listing.getDescription())
                .withPrice(listing.getPrice())
                .withCategory(listing.getCategory())
                .withCreationDate(listing.getCreationDate());
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public Category getCategory() { return category; }
    public Instant getCreationDate() { return creationDate; }

    public ListingResponseDto withId(Long id) { this.id = id; return this; }
    public ListingResponseDto withTitle(String title) { this.title = title; return this; }
    public ListingResponseDto withDescription(String description) { this.description = description; return this; }
    public ListingResponseDto withPrice(BigDecimal price) { this.price = price; return this; }
    public ListingResponseDto withCategory(Category category) { this.category = category; return this; }
    public ListingResponseDto withCreationDate(Instant creationDate) { this.creationDate = creationDate; return this; }
}