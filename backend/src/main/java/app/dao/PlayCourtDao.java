package app.dao;

import java.util.List;

import app.dto.PlayCourtRequest;
import app.dto.PlayCourtResponse;

public interface PlayCourtDao {

    int addCourt(PlayCourtRequest request);

    List<PlayCourtResponse> getCourts(String vendorId);

    int updateCourt(PlayCourtRequest request);

    int deleteCourt(Long courtId, String vendorId);
}