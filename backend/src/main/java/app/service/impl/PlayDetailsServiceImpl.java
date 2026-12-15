
package app.service.impl;

import app.dao.PlayDetailsDao;
import app.dto.PlayDetailsRequest;
import app.service.PlayDetailsService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlayDetailsServiceImpl implements PlayDetailsService {

    private final PlayDetailsDao playDetailsDao;

    public PlayDetailsServiceImpl(PlayDetailsDao playDetailsDao) {
        this.playDetailsDao = playDetailsDao;
    }

    @Override
    @Transactional
    public boolean updatePlayDetails(
            String vendorId,
            PlayDetailsRequest request) {

        if (vendorId == null || vendorId.isBlank()) {
            throw new IllegalArgumentException("Vendor ID is required");
        }

        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        if (request.playName() == null ||
                request.playName().isBlank()) {
            throw new IllegalArgumentException("Play name is required");
        }

        if (request.playCategory() == null ||
                request.playCategory().isBlank()) {
            throw new IllegalArgumentException("Play category is required");
        }

        if (request.capacity() == null || request.capacity() <= 0) {
            throw new IllegalArgumentException("Valid capacity is required");
        }

        if (request.minimumAge() == null || request.minimumAge() < 0) {
            throw new IllegalArgumentException("Valid minimum age is required");
        }

        int rowsUpdated = playDetailsDao.updatePlayDetails(
                vendorId, request
        );

        if (rowsUpdated == 0 &&
                !playDetailsDao.existsByVendorId(vendorId)) {
            throw new IllegalArgumentException(
                    "Play details not found for vendor ID: " + vendorId
            );
        }

        return true;
    }
}
