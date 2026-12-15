package app.service;

import app.dto.VendorBankRequest;

public interface VendorBankService {

    String submitBankDetails(VendorBankRequest request);
}