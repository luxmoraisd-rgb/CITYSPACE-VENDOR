
package app.dao;

import app.dto.ActivityPoliciesRequest;
import app.dto.ActivityPoliciesResponse;

public interface ActivityPoliciesDao {

    ActivityPoliciesResponse savePolicies(
            ActivityPoliciesRequest request);

    ActivityPoliciesResponse getPoliciesByActivityId(
            String activityId);
}
