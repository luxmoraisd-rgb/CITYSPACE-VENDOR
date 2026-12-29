package app.entity;

import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table(name = "play_policies_faqs")
public class PlayPoliciesFaqs {

    @Transient
    private Long id;
    @Id
    private String vendorId;
    private String cancellationPolicy;
    private String reschedulePolicy;
    @Transient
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