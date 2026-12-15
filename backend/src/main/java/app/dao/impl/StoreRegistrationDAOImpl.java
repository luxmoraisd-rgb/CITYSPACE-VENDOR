
package app.dao.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.StoreRegistrationDAO;
import app.entity.StoreRegistration;
import app.mapper.StoreRegistrationRowMapper;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
@PropertySource("classpath:sql.properties")
public class StoreRegistrationDAOImpl implements StoreRegistrationDAO {

    private final JdbcTemplate jdbcTemplate;

    private final StoreRegistrationRowMapper rowMapper =
            new StoreRegistrationRowMapper();

    @Value("${store.registration.save}")
    private String saveQuery;

    @Value("${store.registration.findAll}")
    private String findAllQuery;

    @Value("${store.registration.findByVendorId}")
    private String findByVendorIdQuery;

    @Value("${store.registration.update}")
    private String updateQuery;

    @Value("${store.registration.delete}")
    private String deleteQuery;

    @Override
    public int save(StoreRegistration store) {

        return jdbcTemplate.update(
            saveQuery,
            store.getVendorId(),
            store.getCategoryId(),
            store.getFirstName(),
            store.getLastName(),
            store.getPhoneNumber(),
            store.getEmail(),
            store.getStoreName(),
            store.getBusinessType(),
            store.getStoreDescription(),
            store.getStoreCategory(),
            store.getMainCategory(),
            store.getOrderProcessingTime(),
            store.getReturnPolicy(),
            store.getReturnWindow(),
            store.getCancellationPolicy(),
            store.getGiftWrapping(),
            store.getStreetAddress(),
            store.getAddressType(),
            store.getCity(),
            store.getArea(),
            store.getState(),
            store.getPostalCode(),
            store.getLatitude(),
            store.getLongitude(),
            store.getStoreLogo()
        );
    }

    @Override
    public List<StoreRegistration> findAll() {

        return jdbcTemplate.query(findAllQuery, rowMapper);
    }

    @Override
    public Optional<StoreRegistration> findByVendorId(String vendorId) {

        List<StoreRegistration> stores = jdbcTemplate.query(
            findByVendorIdQuery,
            rowMapper,
            vendorId
        );

        return stores.stream().findFirst();
    }

    @Override
    public int update(StoreRegistration store) {

        return jdbcTemplate.update(
            updateQuery,
            store.getCategoryId(),
            store.getFirstName(),
            store.getLastName(),
            store.getPhoneNumber(),
            store.getEmail(),
            store.getStoreName(),
            store.getBusinessType(),
            store.getStoreDescription(),
            store.getStoreCategory(),
            store.getMainCategory(),
            store.getOrderProcessingTime(),
            store.getReturnPolicy(),
            store.getReturnWindow(),
            store.getCancellationPolicy(),
            store.getGiftWrapping(),
            store.getStreetAddress(),
            store.getAddressType(),
            store.getCity(),
            store.getArea(),
            store.getState(),
            store.getPostalCode(),
            store.getLatitude(),
            store.getLongitude(),
            store.getStoreLogo(),
            store.getVendorId()
        );
    }

    @Override
    public int deleteByVendorId(String vendorId) {

        return jdbcTemplate.update(deleteQuery, vendorId);
    }
}
