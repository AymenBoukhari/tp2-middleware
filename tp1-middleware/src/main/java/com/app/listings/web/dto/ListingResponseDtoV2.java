package com.app.listings.web.dto;

import com.app.listings.domain.Category;
import com.app.listings.domain.entity.Listing;

import java.math.BigDecimal;
import java.time.Instant;

public class ListingResponseDtoV2 {

    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private Category category;
    private Instant creationDate;
    private Boolean negotiable;

    // Private fields: filled only for the owner, otherwise null (and dropped from the JSON)
    private Boolean active;
    private String streetAddress;
    private String city;
    private String postalCode;
    private String country;
    private Double latitude;
    private Double longitude;

    public static ListingResponseDtoV2 from(Listing listing, boolean owner) {
        ListingResponseDtoV2 dto = new ListingResponseDtoV2();
        dto.id = listing.getId();
        dto.title = listing.getTitle();
        dto.description = listing.getDescription();
        dto.price = listing.getPrice();
        dto.category = listing.getCategory();
        dto.creationDate = listing.getCreationDate();
        dto.negotiable = listing.getNegotiable();
        if (owner) {
            dto.active = listing.isActive();
            dto.streetAddress = listing.getStreetAddress();
            dto.city = listing.getCity();
            dto.postalCode = listing.getPostalCode();
            dto.country = listing.getCountry();
            dto.latitude = listing.getLatitude();
            dto.longitude = listing.getLongitude();
        }
        return dto;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public Category getCategory() { return category; }
    public Instant getCreationDate() { return creationDate; }
    public Boolean getNegotiable() { return negotiable; }
    public Boolean getActive() { return active; }
    public String getStreetAddress() { return streetAddress; }
    public String getCity() { return city; }
    public String getPostalCode() { return postalCode; }
    public String getCountry() { return country; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
}