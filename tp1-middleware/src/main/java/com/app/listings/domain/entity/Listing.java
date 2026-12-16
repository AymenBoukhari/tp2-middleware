package com.app.listings.domain.entity;

import com.app.listings.domain.Category;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "listing")
public class Listing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private Category category;

    @Column(name = "creation_date", nullable = false)
    private Instant creationDate;

    @Column(nullable = false)
    private boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User owner;

    @Column(name = "user_id", insertable = false, updatable = false)
    private Long ownerId;
    // ---- V2 fields (nullable) ----

    @Column
    private Boolean negotiable;

    @Column(name = "street_address", length = 255)
    private String streetAddress;

    @Column(length = 100)
    private String city;

    @Column(name = "postal_code", length = 20)
    private String postalCode;

    @Column(length = 100)
    private String country;

    @Column
    private Double latitude;

    @Column
    private Double longitude;

    protected Listing() {
    }

    public static Listing newListing() {
        return new Listing();
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public Category getCategory() { return category; }
    public Instant getCreationDate() { return creationDate; }
    public boolean isActive() { return active; }
    public User getOwner() { return owner; }
    public Long getOwnerId() { return ownerId; }
    public Boolean getNegotiable() { return negotiable; }
    public String getStreetAddress() { return streetAddress; }
    public String getCity() { return city; }
    public String getPostalCode() { return postalCode; }
    public String getCountry() { return country; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }

    public Listing withTitle(String title) { this.title = title; return this; }
    public Listing withDescription(String description) { this.description = description; return this; }
    public Listing withPrice(BigDecimal price) { this.price = price; return this; }
    public Listing withCategory(Category category) { this.category = category; return this; }
    public Listing withCreationDate(Instant creationDate) { this.creationDate = creationDate; return this; }
    public Listing withActive(boolean active) { this.active = active; return this; }
    public Listing withOwner(User owner) { this.owner = owner; return this; }
    public Listing withNegotiable(Boolean negotiable) { this.negotiable = negotiable; return this; }
    public Listing withStreetAddress(String streetAddress) { this.streetAddress = streetAddress; return this; }
    public Listing withCity(String city) { this.city = city; return this; }
    public Listing withPostalCode(String postalCode) { this.postalCode = postalCode; return this; }
    public Listing withCountry(String country) { this.country = country; return this; }
    public Listing withLatitude(Double latitude) { this.latitude = latitude; return this; }
    public Listing withLongitude(Double longitude) { this.longitude = longitude; return this; }
}