
package app.dto;

public class BookingNotificationPreferenceDto {

    private String vendorId;
    private String newBookingReceived;
    private String bookingConfirmed;
    private String bookingCancelled;
    private String bookingRescheduled;
    private String bookingReminder;

    public String getVendorId() {
        return vendorId;
    }

    public void setVendorId(String vendorId) {
        this.vendorId = vendorId;
    }

    public String getNewBookingReceived() {
        return newBookingReceived;
    }

    public void setNewBookingReceived(String newBookingReceived) {
        this.newBookingReceived = newBookingReceived;
    }

    public String getBookingConfirmed() {
        return bookingConfirmed;
    }

    public void setBookingConfirmed(String bookingConfirmed) {
        this.bookingConfirmed = bookingConfirmed;
    }

    public String getBookingCancelled() {
        return bookingCancelled;
    }

    public void setBookingCancelled(String bookingCancelled) {
        this.bookingCancelled = bookingCancelled;
    }

    public String getBookingRescheduled() {
        return bookingRescheduled;
    }

    public void setBookingRescheduled(String bookingRescheduled) {
        this.bookingRescheduled = bookingRescheduled;
    }

    public String getBookingReminder() {
        return bookingReminder;
    }

    public void setBookingReminder(String bookingReminder) {
        this.bookingReminder = bookingReminder;
    }

	
}
