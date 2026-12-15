
package app.dto;

import java.util.List;

public class VendorReviewResponseDto {

    private VendorStoreDetailsDto vendorDetails;
    private List<ReviewResponseDto> customerReviews;

    public VendorStoreDetailsDto getVendorDetails() {
        return vendorDetails;
    }

    public void setVendorDetails(VendorStoreDetailsDto vendorDetails) {
        this.vendorDetails = vendorDetails;
    }

    public List<ReviewResponseDto> getCustomerReviews() {
        return customerReviews;
    }

    public void setCustomerReviews(
            List<ReviewResponseDto> customerReviews) {
        this.customerReviews = customerReviews;
    }
}
