package com.app.listings.web.controller;

import com.app.listings.application.service.ListingService;
import com.app.listings.application.service.UserService;
import com.app.listings.domain.Category;
import com.app.listings.domain.entity.Listing;
import com.app.listings.web.dto.ListingRequestDto;
import com.app.listings.web.dto.ListingRequestDtoV2;
import com.app.listings.web.dto.ListingResponseDto;
import com.app.listings.web.dto.ListingResponseDtoV2;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;

@RestController
@RequestMapping("/listings")
public class ListingController {

    private final ListingService listingService;
    private final UserService userService;

    public ListingController(ListingService listingService, UserService userService) {
        this.listingService = listingService;
        this.userService = userService;
    }

    /** Anonymous caller (no credentials) -> null. */
    private Long callerId(Authentication authentication) {
        if (authentication == null) {
            return null;
        }
        return userService.findByEmail(authentication.getName()).getId();
    }

    private boolean isOwner(Listing listing, Long callerId) {
        return callerId != null && callerId.equals(listing.getOwnerId());
    }

    private URI location(Listing created) {
        return ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
    }

    // ----------------------------- V1 -----------------------------

    @PostMapping(version = "1")
    public ResponseEntity<ListingResponseDto> create(@Valid @RequestBody ListingRequestDto request,
                                                     Authentication authentication) {
        Listing created = listingService.create(callerId(authentication), request);
        return ResponseEntity.created(location(created)).body(ListingResponseDto.from(created));
    }

    @GetMapping(version = "1")
    public Page<ListingResponseDto> list(@RequestParam(required = false) Category category,
                                         @RequestParam(required = false) BigDecimal maxPrice,
                                         @PageableDefault(size = 20) Pageable pageable,
                                         Authentication authentication) {
        return listingService.list(category, maxPrice, callerId(authentication), pageable)
                .map(ListingResponseDto::from);
    }

    @GetMapping(value = "/{id}", version = "1")
    public ListingResponseDto get(@PathVariable Long id, Authentication authentication) {
        return ListingResponseDto.from(listingService.findById(id, callerId(authentication)));
    }

    @PutMapping(value = "/{id}", version = "1")
    public ListingResponseDto update(@PathVariable Long id,
                                     @Valid @RequestBody ListingRequestDto request,
                                     Authentication authentication) {
        return ListingResponseDto.from(
                listingService.update(id, callerId(authentication), request));
    }

    // ----------------------------- V2 -----------------------------

    @PostMapping(version = "2")
    public ResponseEntity<ListingResponseDtoV2> createV2(@Valid @RequestBody ListingRequestDtoV2 request,
                                                         Authentication authentication) {
        Listing created = listingService.create(callerId(authentication), request);
        // the creator is the owner by definition
        return ResponseEntity.created(location(created)).body(ListingResponseDtoV2.from(created, true));
    }

    @GetMapping(version = "2")
    public Page<ListingResponseDtoV2> listV2(@RequestParam(required = false) Category category,
                                             @RequestParam(required = false) BigDecimal maxPrice,
                                             @PageableDefault(size = 20) Pageable pageable,
                                             Authentication authentication) {
        Long caller = callerId(authentication);
        return listingService.list(category, maxPrice, caller, pageable)
                .map(l -> ListingResponseDtoV2.from(l, isOwner(l, caller)));
    }

    @GetMapping(value = "/{id}", version = "2")
    public ListingResponseDtoV2 getV2(@PathVariable Long id, Authentication authentication) {
        Long caller = callerId(authentication);
        Listing listing = listingService.findById(id, caller);
        return ListingResponseDtoV2.from(listing, isOwner(listing, caller));
    }

    @PutMapping(value = "/{id}", version = "2")
    public ListingResponseDtoV2 updateV2(@PathVariable Long id,
                                         @Valid @RequestBody ListingRequestDtoV2 request,
                                         Authentication authentication) {
        Long caller = callerId(authentication);
        Listing updated = listingService.update(id, caller, request);
        // update succeeded, so the caller is the owner
        return ListingResponseDtoV2.from(updated, true);
    }

    // ------------------- same for both versions -------------------

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Authentication authentication) {
        listingService.delete(id, callerId(authentication));
    }
}