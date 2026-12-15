
package app.dao.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.ActivitiesSettingsDao;
import app.dto.ActivitiesSettingsResponse;
import app.mapper.ActivitiesSettingsMapper;

@Repository
public class ActivitiesSettingsDaoImpl implements ActivitiesSettingsDao {

    private final JdbcTemplate jdbcTemplate;

    private final ActivitiesSettingsMapper mapper;

    @Value("${activities.settings.contact.select}")
    private String contactSelectQuery;

    @Value("${activities.settings.location.select}")
    private String locationSelectQuery;

    @Value("${activities.settings.hours.select}")
    private String hoursSelectQuery;

    public ActivitiesSettingsDaoImpl(
            JdbcTemplate jdbcTemplate,
            ActivitiesSettingsMapper mapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.mapper = mapper;
    }

    @Override
    public ActivitiesSettingsResponse.ContactInformation getContactInformation(
            Long vendorCategoryId) {

        List<ActivitiesSettingsResponse.ContactInformation> result =
                jdbcTemplate.query(
                        contactSelectQuery,
                        mapper.contactInformationMapper(),
                        vendorCategoryId
                );

        return result.isEmpty() ? null : result.get(0);
    }

    @Override
    public ActivitiesSettingsResponse.BusinessLocation getBusinessLocation(
            Long vendorCategoryId) {

        List<ActivitiesSettingsResponse.BusinessLocation> result =
                jdbcTemplate.query(
                        locationSelectQuery,
                        mapper.businessLocationMapper(),
                        vendorCategoryId
                );

        return result.isEmpty() ? null : result.get(0);
    }

    @Override
    public List<ActivitiesSettingsResponse.BusinessHours> getBusinessHours(
            Long vendorCategoryId) {

        return jdbcTemplate.query(
                hoursSelectQuery,
                mapper.businessHoursMapper(),
                vendorCategoryId
        );
    }
}
