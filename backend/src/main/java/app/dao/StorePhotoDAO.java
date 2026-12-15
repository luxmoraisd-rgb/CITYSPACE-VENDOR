
package app.dao;

import java.util.List;

import app.entity.StorePhoto;

public interface StorePhotoDAO {

    int save(StorePhoto photo);

    List<StorePhoto> findAll();

    StorePhoto findByPhotoId(String photoId);

    List<StorePhoto> findByVendorId(String vendorId);

    int update(StorePhoto photo);

    int deleteByPhotoId(String photoId);
}
