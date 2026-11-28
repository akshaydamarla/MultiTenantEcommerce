package soa.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import soa.entity.Vendor;
import soa.service.VendorService;

@RestController
@RequestMapping("/vendors")
public class VendorController {

    private final VendorService service;

    public VendorController(VendorService service) {
        this.service = service;
    }

    private Long getUserId(Authentication authentication) {

        JwtAuthenticationToken jwtAuth =
            (JwtAuthenticationToken) authentication;

        Object userId = jwtAuth.getToken().getClaims().get("userId");

        if (!(userId instanceof Number)) {
            throw new org.springframework.web.server.ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "User ID missing from JWT"
            );
        }

        return ((Number) userId).longValue();
    }

    private boolean isAdmin(Authentication authentication) {
        JwtAuthenticationToken jwtAuth =
            (JwtAuthenticationToken) authentication;

        return "ADMIN".equals(jwtAuth.getToken().getClaimAsString("role"));
    }

    @PostMapping
    public ResponseEntity<Vendor> createVendor(
            @Valid @RequestBody Vendor vendor,
            Authentication authentication) {

        Vendor created = service.createVendor(
            vendor,
            getUserId(authentication)
        );

        return ResponseEntity
            .created(URI.create("/vendors/" + created.getVendorId()))
            .body(created);
    }

    @GetMapping
    public List<Vendor> getAllVendors() {
        return service.getAllVendors();
    }

    @GetMapping("/{id}")
    public Vendor getVendorById(@PathVariable Long id) {
        return service.getVendorById(id);
    }

    @GetMapping("/me")
    public Vendor getMyVendor(Authentication authentication) {
        return service.getVendorByUserId(getUserId(authentication));
    }

    @PutMapping("/{id}")
    public Vendor updateVendor(
            @PathVariable Long id,
            @Valid @RequestBody Vendor vendor,
            Authentication authentication) {

        return service.updateVendor(
            id,
            vendor,
            getUserId(authentication)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVendor(
            @PathVariable Long id,
            Authentication authentication) {

        service.deleteVendor(
            id,
            getUserId(authentication),
            isAdmin(authentication)
        );

        return ResponseEntity.noContent().build();
    }
}