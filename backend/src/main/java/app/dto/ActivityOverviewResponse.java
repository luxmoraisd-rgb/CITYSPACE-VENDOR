
package app.dto;

import java.util.Map;

public class ActivityOverviewResponse {

    private int totalBookings;
    private int activityDuration;
    private int maxParticipants;
    private String activityType;
    private Map<String, Integer> weeklyParticipants;

    public int getTotalBookings() {
        return totalBookings;
    }

    public void setTotalBookings(int totalBookings) {
        this.totalBookings = totalBookings;
    }

    public int getActivityDuration() {
        return activityDuration;
    }

    public void setActivityDuration(int activityDuration) {
        this.activityDuration = activityDuration;
    }

    public int getMaxParticipants() {
        return maxParticipants;
    }

    public void setMaxParticipants(int maxParticipants) {
        this.maxParticipants = maxParticipants;
    }

    public String getActivityType() {
        return activityType;
    }

    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }

    public Map<String, Integer> getWeeklyParticipants() {
        return weeklyParticipants;
    }

    public void setWeeklyParticipants(
            Map<String, Integer> weeklyParticipants) {
        this.weeklyParticipants = weeklyParticipants;
    }
}
