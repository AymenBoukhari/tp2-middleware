package com.app.listings.web.dto;

import jakarta.validation.constraints.Size;

public class ListingRequestDtoV2 extends ListingRequestDto {

    private Boolean negotiable;

    @Size(max = 255, message = "streetAddress must be at most 255 characters")
    private String streetAddress;

    @Size(max = 100, message = "city must be at most 100 characters")
    private String city;

    @Size(max = 20, message = "postalCode must be at most 20 characters")
    private String postalCode;

    @Size(max = 100, message = "country must be at most 100 characters")
    private String country;

    private Double latitude;
    private Double longitude;

    public ListingRequestDtoV2() {
    }

    public Boolean getNegotiable() { return negotiable; }
    public String getStreetAddress() { return streetAddress; }
    public String getCity() { return city; }
    public String getPostalCode() { return postalCode; }
    public String getCountry() { return country; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
}