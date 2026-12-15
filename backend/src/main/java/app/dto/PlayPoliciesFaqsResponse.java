package app.dto;

import java.util.List;

public class PlayPoliciesFaqsResponse {

    private String vendorId;
    private String cancellationPolicy;
    private String reschedulePolicy;
    private List<PlayFaqDTO> faqs;

    public String getVendorId() {
        return vendorId;
    }

    public void setVendorId(String vendorId) {
        this.vendorId = vendorId;
    }

    public String getCancellationPolicy() {
        return cancellationPolicy;
    }

    public void setCancellationPolicy(String cancellationPolicy) {
        this.cancellationPolicy = cancellationPolicy;
    }

    public String getReschedulePolicy() {
        return reschedulePolicy;
    }

    public void setReschedulePolicy(String reschedulePolicy) {
        this.reschedulePolicy = reschedulePolicy;
    }

    public List<PlayFaqDTO> getFaqs() {
        return faqs;
    }

    public void setFaqs(List<PlayFaqDTO> faqs) {
        this.faqs = faqs;
    }
}