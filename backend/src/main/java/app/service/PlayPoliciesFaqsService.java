package app.service;

import app.dto.PlayPoliciesFaqsRequest;
import app.dto.PlayPoliciesFaqsResponse;

public interface PlayPoliciesFaqsService {

    int savePolicies(PlayPoliciesFaqsRequest request);

    PlayPoliciesFaqsResponse getPolicies(String vendorId);
}