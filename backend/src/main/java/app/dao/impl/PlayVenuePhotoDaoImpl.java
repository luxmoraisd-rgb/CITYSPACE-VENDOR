
package app.dao.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.PlayVenuePhotoDao;
import app.dto.PlayVenuePhotoResponse;
import app.mapper.PlayVenuePhotoMapper;

@Repository
public class PlayVenuePhotoDaoImpl implements PlayVenuePhotoDao {

    private final JdbcTemplate jdbcTemplate;
    private final PlayVenuePhotoMapper mapper;

    @Value("${play.photo.save}")
    private String saveQuery;

    @Value("${play.photo.getAll}")
    private String getQuery;

    @Value("${play.photo.delete}")
    private String deleteQuery;

    public PlayVenuePhotoDaoImpl(
            JdbcTemplate jdbcTemplate,
            PlayVenuePhotoMapper mapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.mapper = mapper;
    }

    @Override
    public int savePhoto(
            String vendorId,
            String imageName,
            String imagePath) {

        return jdbcTemplate.update(
                saveQuery,
                vendorId,
                imageName,
                imagePath
        );
    }

    @Override
    public List<PlayVenuePhotoResponse> getPhotos(
            String vendorId) {

        return jdbcTemplate.query(
                getQuery,
                mapper,
                vendorId
        );
    }

    @Override
    public int deletePhoto(
            Long photoId,
            String vendorId) {

        return jdbcTemplate.update(
                deleteQuery,
                photoId,
                vendorId
        );
    }
}
