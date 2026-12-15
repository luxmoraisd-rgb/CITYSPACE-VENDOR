
package app.dto;

public class VendorPaymentNotificationPreferenceDto {

    private String vendorId;
    private String paymentReceived;
    private String paymentSuccessful;
    private String paymentFailed;
    private String refundProcessed;
    private String payoutCompleted;

    public String getVendorId() {
        return vendorId;
    }

    public void setVendorId(String vendorId) {
        this.vendorId = vendorId;
    }

    public String getPaymentReceived() {
        return paymentReceived;
    }

    public void setPaymentReceived(String paymentReceived) {
        this.paymentReceived = paymentReceived;
    }

    public String getPaymentSuccessful() {
        return paymentSuccessful;
    }

    public void setPaymentSuccessful(String paymentSuccessful) {
        this.paymentSuccessful = paymentSuccessful;
    }

    public String getPaymentFailed() {
        return paymentFailed;
    }

    public void setPaymentFailed(String paymentFailed) {
        this.paymentFailed = paymentFailed;
    }

    public String getRefundProcessed() {
        return refundProcessed;
    }

    public void setRefundProcessed(String refundProcessed) {
        this.refundProcessed = refundProcessed;
    }

    public String getPayoutCompleted() {
        return payoutCompleted;
    }

    public void setPayoutCompleted(String payoutCompleted) {
        this.payoutCompleted = payoutCompleted;
    }
}
