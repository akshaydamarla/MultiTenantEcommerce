package soa.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import soa.entity.Vendor;
import soa.repository.VendorRepository;

@Service
public class VendorService {

    private final VendorRepository repository;

    public VendorService(VendorRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Vendor createVendor(Vendor vendor, Long userId) {

        if (repository.existsByUserId(userId)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "User already has a vendor profile"
            );
        }

        vendor.setVendorId(null);
        vendor.setUserId(userId);

        return repository.save(vendor);
    }

    @Transactional(readOnly = true)
    public List<Vendor> getAllVendors() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Vendor getVendorById(Long id) {

        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Vendor not found"
            ));
    }

    @Transactional(readOnly = true)
    public Vendor getVendorByUserId(Long userId) {

        return repository.findByUserId(userId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Vendor profile not found"
            ));
    }

    @Transactional
    public Vendor updateVendor(Long id, Vendor updatedVendor, Long authenticatedUserId) {

        Vendor existingVendor = getVendorById(id);

        if (!existingVendor.getUserId().equals(authenticatedUserId)) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You cannot update another vendor's profile"
            );
        }

        existingVendor.setName(updatedVendor.getName());
        existingVendor.setEmail(updatedVendor.getEmail());
        existingVendor.setContactNumber(updatedVendor.getContactNumber());

        return repository.save(existingVendor);
    }

    @Transactional
    public void deleteVendor(Long id, Long authenticatedUserId, boolean isAdmin) {

        Vendor vendor = getVendorById(id);

        if (!isAdmin && !vendor.getUserId().equals(authenticatedUserId)) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You cannot delete another vendor's profile"
            );
        }

        repository.delete(vendor);
    }
}