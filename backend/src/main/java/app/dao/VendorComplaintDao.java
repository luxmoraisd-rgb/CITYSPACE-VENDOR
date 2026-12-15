package app.dao;

import app.entity.VendorComplaint;

public interface VendorComplaintDao {

    int registerComplaint(VendorComplaint complaint);

    int getComplaintCount(String prefix);
}