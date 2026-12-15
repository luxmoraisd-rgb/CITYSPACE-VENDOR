package app.dto;

import java.util.List;

public class PlayDashboardOverviewResponse {

    private Integer bookings;
    private Integer capacity;
    private String suitableAges;
    private String venueType;
    private List<PlayVisitorsByDayDTO> visitorsThisWeek;

    public Integer getBookings() {
        return bookings;
    }

    public void setBookings(Integer bookings) {
        this.bookings = bookings;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public String getSuitableAges() {
        return suitableAges;
    }

    public void setSuitableAges(String suitableAges) {
        this.suitableAges = suitableAges;
    }

    public String getVenueType() {
        return venueType;
    }

    public void setVenueType(String venueType) {
        this.venueType = venueType;
    }

    public List<PlayVisitorsByDayDTO> getVisitorsThisWeek() {
        return visitorsThisWeek;
    }

    public void setVisitorsThisWeek(List<PlayVisitorsByDayDTO> visitorsThisWeek) {
        this.visitorsThisWeek = visitorsThisWeek;
    }
}