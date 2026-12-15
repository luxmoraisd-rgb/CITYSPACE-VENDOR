package app.dto;

public class PlayVisitorsByDayDTO {

    private String day;
    private Integer visitors;

    public PlayVisitorsByDayDTO() {
    }

    public PlayVisitorsByDayDTO(String day, Integer visitors) {
        this.day = day;
        this.visitors = visitors;
    }

    public String getDay() {
        return day;
    }

    public void setDay(String day) {
        this.day = day;
    }

    public Integer getVisitors() {
        return visitors;
    }

    public void setVisitors(Integer visitors) {
        this.visitors = visitors;
    }
}