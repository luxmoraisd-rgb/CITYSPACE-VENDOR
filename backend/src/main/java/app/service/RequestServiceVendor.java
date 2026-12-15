
package app.service;

import java.util.List;
import app.dto.RequestDto;

public interface RequestServiceVendor {

    List<RequestDto> getRequestsByVendor(String vendorId);
}
