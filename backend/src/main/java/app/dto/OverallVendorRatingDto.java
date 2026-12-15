package app.dto;

import lombok.Data;

@Data
public class OverallVendorRatingDto {

    private String vendorId;
    private Double overallRating;
    private Integer totalReviews;

    private Integer fiveStar;
    private Integer fourStar;
    private Integer threeStar;
    private Integer twoStar;
    private Integer oneStar;
	public String getVendorId() {
		return vendorId;
	}
	public void setVendorId(String vendorId) {
		this.vendorId = vendorId;
	}
	public Double getOverallRating() {
		return overallRating;
	}
	public void setOverallRating(Double overallRating) {
		this.overallRating = overallRating;
	}
	public Integer getTotalReviews() {
		return totalReviews;
	}
	public void setTotalReviews(Integer totalReviews) {
		this.totalReviews = totalReviews;
	}
	public Integer getFiveStar() {
		return fiveStar;
	}
	public void setFiveStar(Integer fiveStar) {
		this.fiveStar = fiveStar;
	}
	public Integer getFourStar() {
		return fourStar;
	}
	public void setFourStar(Integer fourStar) {
		this.fourStar = fourStar;
	}
	public Integer getThreeStar() {
		return threeStar;
	}
	public void setThreeStar(Integer threeStar) {
		this.threeStar = threeStar;
	}
	public Integer getTwoStar() {
		return twoStar;
	}
	public void setTwoStar(Integer twoStar) {
		this.twoStar = twoStar;
	}
	public Integer getOneStar() {
		return oneStar;
	}
	public void setOneStar(Integer oneStar) {
		this.oneStar = oneStar;
	}
    
    
    
}