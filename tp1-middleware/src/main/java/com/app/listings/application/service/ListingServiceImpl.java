package com.app.listings.application.service;

import com.app.listings.domain.Category;
import com.app.listings.domain.entity.Listing;
import com.app.listings.domain.exception.ResourceNotFoundException;
import com.app.listings.domain.repository.ListingRepository;
import com.app.listings.domain.repository.UserRepository;
import com.app.listings.web.dto.ListingRequestDto;
import com.app.listings.web.dto.ListingRequestDtoV2;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@Transactional
public class ListingServiceImpl implements ListingService {

    private final ListingRepository listingRepository;
    private final UserRepository userRepository;
    private final Counter creations;

    public ListingServiceImpl(ListingRepository listingRepository,
                              UserRepository userRepository,
                              MeterRegistry meterRegistry) {
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
        // Registered once, at construction: the metric exists (at 0.0) from startup
        this.creations = Counter.builder("listings.creations")
                .description("Number of listings successfully created")
                .register(meterRegistry);
    }

    @Override
    public Listing create(Long ownerId, ListingRequestDto dto) {
        Listing listing = Listing.newListing()
                .withTitle(dto.getTitle())
                .withDescription(dto.getDescription())
                .withPrice(dto.getPrice())
                .withCategory(dto.getCategory())
                .withCreationDate(Instant.now().truncatedTo(ChronoUnit.MICROS))
                .withActive(true)
                .withOwner(userRepository.getReferenceById(ownerId));
        if (dto instanceof ListingRequestDtoV2 v2) {
            applyV2Fields(listing, v2);
        }
        Listing saved = listingRepository.save(listing);
        creations.increment();   // after the save: counts listings that exist
        return saved;
    }

    /** 404 if unknown, or hidden and the caller is not the owner. */
    @Override
    @Transactional(readOnly = true)
    public Listing findById(Long id, Long requestingUserId) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Listing with id " + id + " not found"));
        if (!listing.isActive() && !isOwner(listing, requestingUserId)) {
            throw new ResourceNotFoundException("Listing with id " + id + " not found");
        }
        return listing;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Listing> list(Category category, BigDecimal maxPrice,
                              Long requestingUserId, Pageable pageable) {
        return listingRepository.search(category, maxPrice, requestingUserId, pageable);
    }

    @Override
    public Listing update(Long id, Long requestingUserId, ListingRequestDto dto) {
        Listing listing = findById(id, requestingUserId);
        checkOwner(listing, requestingUserId);
        // V1 columns: replaced by every PUT (V1 and V2)
        listing.withTitle(dto.getTitle())
                .withDescription(dto.getDescription())
                .withPrice(dto.getPrice())
                .withCategory(dto.getCategory());
        if (dto.getActive() != null) {
            listing.withActive(dto.getActive());
        }
        // V2 columns: touched only by a V2 request, and only the fields present
        if (dto instanceof ListingRequestDtoV2 v2) {
            applyV2Fields(listing, v2);
        }
        return listingRepository.save(listing);
    }

    @Override
    public void delete(Long id, Long requestingUserId) {
        Listing listing = findById(id, requestingUserId);
        checkOwner(listing, requestingUserId);
        listingRepository.delete(listing);
    }

    /** Absent or null = unchanged. */
    private void applyV2Fields(Listing listing, ListingRequestDtoV2 dto) {
        if (dto.getNegotiable() != null) listing.withNegotiable(dto.getNegotiable());
        if (dto.getStreetAddress() != null) listing.withStreetAddress(dto.getStreetAddress());
        if (dto.getCity() != null) listing.withCity(dto.getCity());
        if (dto.getPostalCode() != null) listing.withPostalCode(dto.getPostalCode());
        if (dto.getCountry() != null) listing.withCountry(dto.getCountry());
        if (dto.getLatitude() != null) listing.withLatitude(dto.getLatitude());
        if (dto.getLongitude() != null) listing.withLongitude(dto.getLongitude());
    }

    private boolean isOwner(Listing listing, Long userId) {
        return userId != null && userId.equals(listing.getOwner().getId());
    }

    private void checkOwner(Listing listing, Long userId) {
        if (!isOwner(listing, userId)) {
            throw new AccessDeniedException("Only the owner can modify this listing");
        }
    }
}