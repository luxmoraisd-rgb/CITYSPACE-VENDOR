package app.service;

import java.util.List;

import app.entity.StoreHours;

public interface StoreHoursService {

    int saveOrUpdateHours(StoreHours storeHours);

    List<StoreHours> getStoreHours(String vendorId);

    int deleteStoreHours(String vendorId);
}