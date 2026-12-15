
package app.dto;

import java.time.LocalDate;

public class PlayBookingListRequest {

    private String vendorId;
    private LocalDate date;

    public String getVendorId() {
        return vendorId;
    }

    public void setVendorId(String vendorId) {
        this.vendorId = vendorId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }
}
