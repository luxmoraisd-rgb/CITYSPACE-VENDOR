package app.service.impl;

import java.util.UUID;

import org.springframework.stereotype.Service;

import app.dao.VendorComplaintDao;
import app.dto.VendorComplaintRequestDto;
import app.dto.VendorComplaintResponseDto;
import app.entity.VendorComplaint;
import app.service.VendorComplaintService;

@Service
public class VendorComplaintServiceImpl implements VendorComplaintService {

    private final VendorComplaintDao complaintDao;

    public VendorComplaintServiceImpl(VendorComplaintDao complaintDao) {
        this.complaintDao = complaintDao;
    }

    @Override
    public VendorComplaintResponseDto registerComplaint(
            VendorComplaintRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("Complaint request is required");
        }

        VendorComplaint complaint = new VendorComplaint();
        complaint.setComplaintId("CMP-" + UUID.randomUUID());
        complaint.setVendorId(request.getVendorId());
        complaint.setFullName(request.getFullName());
        complaint.setEmail(request.getEmail());
        complaint.setMobileNumber(request.getMobileNumber());
        complaint.setCategory(request.getCategory());
        complaint.setDescription(request.getDescription());
        complaint.setStatus("OPEN");
        complaint.setCreatedBy(request.getVendorId());

        if (complaintDao.registerComplaint(complaint) != 1) {
            throw new IllegalStateException("Complaint could not be registered");
        }

        VendorComplaintResponseDto response = new VendorComplaintResponseDto();
        response.setMessage("Complaint registered successfully");
        response.setComplaintId(complaint.getComplaintId());
        response.setStatus(complaint.getStatus());
        return response;
    }
}
