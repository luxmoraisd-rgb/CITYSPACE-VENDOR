package app.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import app.dao.StoreRegistrationDAO;
import app.entity.StoreRegistration;
import app.exception.DuplicateVendorException;
import app.service.StoreRegistrationService;

import app.util.CloudinaryImageUtil;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StoreRegistrationServiceImpl implements StoreRegistrationService {

    private final StoreRegistrationDAO storeRegistrationDAO;
    
    private final CloudinaryImageUtil cloudinaryImageUtil;

    @Override
    public int saveStore(StoreRegistration store) {
        if (storeRegistrationDAO.findByVendorId(store.getVendorId()).isPresent()) {
            throw new DuplicateVendorException(
                    "Vendor ID already exists: " + store.getVendorId()
            );
        }

        if (store.getStoreLogo() != null && !store.getStoreLogo().isBlank()) {
            store.setStoreLogo(cloudinaryImageUtil.uploadIfDataUrl(
                    store.getStoreLogo(),
                    "cityspace/stores/" + store.getVendorId() + "/logo"
            ));
        }

        int result = storeRegistrationDAO.save(store);
        
        return result;
    }

    @Override
    public List<StoreRegistration> getAllStores() {
        List<StoreRegistration> stores = storeRegistrationDAO.findAll();
        for (StoreRegistration store : stores) {
            signStoreLogo(store);
        }
        return stores;
    }

    @Override
    public Optional<StoreRegistration> getStoreByVendorId(String vendorId) {
        Optional<StoreRegistration> store = storeRegistrationDAO.findByVendorId(vendorId);
        store.ifPresent(this::signStoreLogo);
        return store;
    }

    @Override
    public int updateStore(StoreRegistration store) {
        if (store.getStoreLogo() != null && !store.getStoreLogo().isBlank()) {
            store.setStoreLogo(cloudinaryImageUtil.uploadIfDataUrl(
                    store.getStoreLogo(),
                    "cityspace/stores/" + store.getVendorId() + "/logo"
            ));
        }

        int result = storeRegistrationDAO.update(store);
        
        return result;
    }

    @Override
    public int deleteStore(String vendorId) {
        return storeRegistrationDAO.deleteByVendorId(vendorId);
    }

    private void signStoreLogo(StoreRegistration store) {
        if (store != null && store.getStoreLogo() != null && !store.getStoreLogo().isBlank()) {
            store.setStoreLogo(cloudinaryImageUtil.toSignedUrl(store.getStoreLogo()));
        }
    }
}
