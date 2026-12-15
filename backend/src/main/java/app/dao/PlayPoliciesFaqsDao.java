package app.dao;

import app.dto.PlayPoliciesFaqsRequest;
import app.dto.PlayPoliciesFaqsResponse;

public interface PlayPoliciesFaqsDao {

    int savePolicies(PlayPoliciesFaqsRequest request);

    PlayPoliciesFaqsResponse getPolicies(String vendorId);
}