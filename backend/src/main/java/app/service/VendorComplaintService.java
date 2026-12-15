package app.service;

import app.dto.VendorComplaintRequestDto;
import app.dto.VendorComplaintResponseDto;

public interface VendorComplaintService {

    VendorComplaintResponseDto registerComplaint(
            VendorComplaintRequestDto request);
}