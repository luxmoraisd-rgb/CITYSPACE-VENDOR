
package app.dao;

import java.util.List;
import app.dto.RequestDto;

public interface RequestDaoVendor {

    List<RequestDto> getRequestsByVendor(String vendorId);
}
