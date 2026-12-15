package app.service;

import app.dto.PlayAmenitiesSafetyRequest;
import app.dto.PlayAmenitiesSafetyResponse;

public interface PlayAmenitiesSafetyService {

    PlayAmenitiesSafetyResponse getAmenitiesSafety(String vendorId);

    int updateAmenitiesSafety(PlayAmenitiesSafetyRequest request);
}