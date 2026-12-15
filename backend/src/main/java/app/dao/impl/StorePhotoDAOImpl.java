
package app.dao.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.StorePhotoDAO;
import app.entity.StorePhoto;
import app.mapper.StorePhotoRowMapper;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class StorePhotoDAOImpl implements StorePhotoDAO {

    private final JdbcTemplate jdbcTemplate;

    private final StorePhotoRowMapper rowMapper;

    @Value("${store.photo.save}")
    private String saveQuery;

    @Value("${store.photo.findAll}")
    private String findAllQuery;

    @Value("${store.photo.findByPhotoId}")
    private String findByPhotoIdQuery;

    @Value("${store.photo.findByVendorId}")
    private String findByVendorIdQuery;

    @Value("${store.photo.update}")
    private String updateQuery;

    @Value("${store.photo.delete}")
    private String deleteQuery;

    @Override
    public int save(StorePhoto photo) {

        return jdbcTemplate.update(saveQuery,
                photo.getPhotoId(),
                photo.getVendorId(),
                photo.getPhotoUrl(),
                photo.getPhotoType(),
                photo.getDisplayOrder(),
                photo.getStatus(),
                photo.getOriginalFilename(),
                photo.getPublicId(),
                photo.getFileFormat(),
                photo.getFileSizeBytes(),
                photo.getImageWidth(),
                photo.getImageHeight());
    }

    @Override
    public List<StorePhoto> findAll() {
        return jdbcTemplate.query(findAllQuery, rowMapper);
    }

    @Override
    public StorePhoto findByPhotoId(String photoId) {

        List<StorePhoto> photos = jdbcTemplate.query(
                findByPhotoIdQuery, rowMapper, photoId);

        return photos.isEmpty() ? null : photos.get(0);
    }

    @Override
    public List<StorePhoto> findByVendorId(String vendorId) {
        return jdbcTemplate.query(findByVendorIdQuery, rowMapper, vendorId);
    }

    @Override
    public int update(StorePhoto photo) {

        return jdbcTemplate.update(updateQuery,
                photo.getVendorId(),
                photo.getPhotoUrl(),
                photo.getPhotoType(),
                photo.getDisplayOrder(),
                photo.getStatus(),
                photo.getPhotoId());
    }

    @Override
    public int deleteByPhotoId(String photoId) {
        return jdbcTemplate.update(deleteQuery, photoId);
    }
}
