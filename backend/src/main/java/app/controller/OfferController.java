
package app.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.entity.Offer;
import app.service.OfferService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/offers")
@RequiredArgsConstructor
public class OfferController {

    private final OfferService offerService;

    @PostMapping
    public ResponseEntity<String> createOffer(@RequestBody Offer offer) {

        int result = offerService.createOffer(offer);

        if (result > 0) {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Offer created successfully");
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Offer creation failed");
    }

    @GetMapping
    public ResponseEntity<List<Offer>> getAllOffers() {
        return ResponseEntity.ok(offerService.getAllOffers());
    }

    @GetMapping("/{offerId}")
    public ResponseEntity<?> getOfferById(
            @PathVariable String offerId) {

        Offer offer = offerService.getOfferById(offerId);

        if (offer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Offer not found");
        }

        return ResponseEntity.ok(offer);
    }

    @GetMapping("/vendor/{vendorId}")
    public ResponseEntity<List<Offer>> getOffersByVendorId(
            @PathVariable String vendorId) {

        return ResponseEntity.ok(
                offerService.getOffersByVendorId(vendorId));
    }

    @PutMapping("/{offerId}")
    public ResponseEntity<String> updateOffer(
            @PathVariable String offerId,
            @RequestBody Offer offer) {

        offer.setOfferId(offerId);

        int result = offerService.updateOffer(offer);

        if (result > 0) {
            return ResponseEntity.ok("Offer updated successfully");
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Offer not found");
    }

    @DeleteMapping("/{offerId}")
    public ResponseEntity<String> deleteOffer(
            @PathVariable String offerId) {

        int result = offerService.deleteOffer(offerId);

        if (result > 0) {
            return ResponseEntity.ok("Offer deleted successfully");
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Offer not found");
    }
}
