package app.entity;

import java.util.List;

public class PlayPoliciesFaqs {

    private Long id;
    private String vendorId;
    private String cancellationPolicy;
    private String reschedulePolicy;
    private List<PlayFaq> faqs;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public List<PlayFaq> getFaqs() {
        return faqs;
    }

    public void setFaqs(List<PlayFaq> faqs) {
        this.faqs = faqs;
    }
}