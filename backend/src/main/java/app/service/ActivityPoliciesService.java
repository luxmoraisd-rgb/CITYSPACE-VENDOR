
package app.service;

import app.dto.ActivityPoliciesRequest;
import app.dto.ActivityPoliciesResponse;

public interface ActivityPoliciesService {

    ActivityPoliciesResponse savePolicies(
            ActivityPoliciesRequest request);

    ActivityPoliciesResponse getPoliciesByActivityId(
            String activityId);
}
