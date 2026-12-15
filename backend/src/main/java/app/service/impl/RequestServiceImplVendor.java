
package app.service.impl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import app.dao.RequestDaoVendor;
import app.dto.RequestDto;
import app.service.RequestServiceVendor;

@Service
public class RequestServiceImplVendor
        implements RequestServiceVendor {

    private final RequestDaoVendor requestDao;

    public RequestServiceImplVendor(RequestDaoVendor requestDao) {
        this.requestDao = requestDao;
    }

    @Override
    public List<RequestDto> getRequestsByVendor(String vendorId) {

        if (vendorId == null || vendorId.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Vendor ID is required"
            );
        }

        return requestDao.getRequestsByVendor(vendorId.trim());
    }
}
