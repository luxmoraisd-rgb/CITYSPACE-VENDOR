package app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.InputStream;
import java.sql.ResultSet;
import java.sql.Time;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import app.controller.ActivityOfferController;
import app.controller.ActivityPoliciesController;
import app.controller.ActivityWorkingHoursController;
import app.dao.ActivityPoliciesDao;
import app.dao.ActivityWorkingHoursDao;
import app.dao.impl.ActivityPoliciesDaoImpl;
import app.dao.impl.PlayBookingDaoImpl;
import app.dao.impl.PlayDashboardOverviewDaoImpl;
import app.dto.ActivityPoliciesResponse;
import app.dto.ActivityWorkingHoursRequest;
import app.dto.ActivityWorkingHoursResponse;
import app.dto.PlayBookingListRequest;
import app.dto.PlayDashboardOverviewRequest;
import app.exception.GlobalExceptionHandler;
import app.exception.ResourceNotFoundException;
import app.mapper.ActivityPoliciesMapper;
import app.mapper.ActivityWorkingHoursMapper;
import app.mapper.PlayBookingMapper;
import app.mapper.PlayDashboardOverviewMapper;
import app.service.ActivityOfferService;
import app.service.impl.ActivityPoliciesServiceImpl;
import app.service.impl.ActivityWorkingHoursServiceImpl;
import java.time.LocalDate;

class ActivityPoliciesAndHoursTests {

    @Test
    void activityPoliciesDaoReturnsNullWhenMissingAndControllerReturns404() throws Exception {
        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        when(jdbcTemplate.query(anyString(), any(RowMapper.class), eq("CSACT001")))
                .thenReturn(Collections.emptyList());

        ActivityPoliciesDaoImpl dao = new ActivityPoliciesDaoImpl(jdbcTemplate, new ActivityPoliciesMapper());
        ReflectionTestUtils.setField(dao, "getPoliciesByActivityIdQuery",
                "SELECT activity_id, inclusions, guidelines, free_cancellation_hours, refund_percentage FROM activity_policies WHERE activity_id = ?");
        assertNull(dao.getPoliciesByActivityId("CSACT001"));

        ActivityPoliciesServiceImpl service = new ActivityPoliciesServiceImpl(dao);
        ActivityPoliciesController controller = new ActivityPoliciesController(service);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mockMvc.perform(get("/api/activities/policies/CSACT001"))
                .andExpect(status().isNotFound());
    }

    @Test
    void activityPoliciesControllerReturns200WhenFound() throws Exception {
        ActivityPoliciesDao dao = mock(ActivityPoliciesDao.class);
        ActivityPoliciesResponse response = new ActivityPoliciesResponse();
        response.setActivityId("CSACT001");
        response.setInclusions(List.of("Life jacket"));
        response.setGuidelines(List.of("Arrive 15 mins early"));
        when(dao.getPoliciesByActivityId("CSACT001")).thenReturn(response);

        ActivityPoliciesController controller = new ActivityPoliciesController(new ActivityPoliciesServiceImpl(dao));
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mockMvc.perform(get("/api/activities/policies/CSACT001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activityId").value("CSACT001"))
                .andExpect(jsonPath("$.inclusions[0]").value("Life jacket"));
    }

    @Test
    void activityWorkingHoursSupportsStringActivityIdAndUppercaseDays() throws Exception {
        ActivityWorkingHoursDao dao = mock(ActivityWorkingHoursDao.class);
        when(dao.getWorkingHours("CSACT001")).thenReturn(Collections.emptyList());
        when(dao.activityExists("CSACT001")).thenReturn(true);
        when(dao.activityExists("MISSING")).thenReturn(false);

        ActivityWorkingHoursResponse savedMon = new ActivityWorkingHoursResponse();
        savedMon.setWorkingHoursId(1L);
        savedMon.setActivityId("CSACT001");
        savedMon.setDayOfWeek("MONDAY");
        savedMon.setOpenTime(LocalTime.of(9, 0));
        savedMon.setCloseTime(LocalTime.of(22, 0));
        savedMon.setClosed(false);

        ActivityWorkingHoursResponse savedSun = new ActivityWorkingHoursResponse();
        savedSun.setWorkingHoursId(2L);
        savedSun.setActivityId("CSACT001");
        savedSun.setDayOfWeek("SUNDAY");
        savedSun.setClosed(true);

        when(dao.saveWorkingHours(eq("CSACT001"), anyList()))
                .thenReturn(List.of(savedMon, savedSun));

        ActivityWorkingHoursServiceImpl service = new ActivityWorkingHoursServiceImpl(dao);
        ActivityWorkingHoursController controller = new ActivityWorkingHoursController(service);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mockMvc.perform(get("/api/activities/working-hours/CSACT001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(post("/api/activities/working-hours/CSACT001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[{\"dayOfWeek\":\"MONDAY\",\"openTime\":\"09:00\",\"closeTime\":\"22:00\",\"closed\":false},{\"dayOfWeek\":\"Sunday\",\"openTime\":null,\"closeTime\":null,\"closed\":true}]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].activityId").value("CSACT001"))
                .andExpect(jsonPath("$[0].dayOfWeek").value("MONDAY"))
                .andExpect(jsonPath("$[1].closed").value(true));

        ActivityWorkingHoursRequest invalidDay = new ActivityWorkingHoursRequest();
        invalidDay.setDayOfWeek("FUNDAY");
        invalidDay.setClosed(true);
        assertThrows(IllegalArgumentException.class,
                () -> service.saveWorkingHours("CSACT001", List.of(invalidDay)));

        ActivityWorkingHoursRequest missingActReq = new ActivityWorkingHoursRequest();
        missingActReq.setDayOfWeek("MONDAY");
        missingActReq.setOpenTime(LocalTime.of(9, 0));
        missingActReq.setCloseTime(LocalTime.of(18, 0));
        assertThrows(ResourceNotFoundException.class,
                () -> service.saveWorkingHours("MISSING", List.of(missingActReq)));
    }

    @Test
    void activityWorkingHoursMapperMapsActivityIdAndTimes() throws Exception {
        ResultSet rs = mock(ResultSet.class);
        when(rs.getLong("working_hours_id")).thenReturn(10L);
        when(rs.getString("activity_id")).thenReturn("CSACT001");
        when(rs.getString("day_of_week")).thenReturn("MONDAY");
        when(rs.getTime("open_time")).thenReturn(Time.valueOf("09:00:00"));
        when(rs.getTime("close_time")).thenReturn(Time.valueOf("22:00:00"));
        when(rs.getBoolean("closed")).thenReturn(false);

        ActivityWorkingHoursResponse mapped = new ActivityWorkingHoursMapper().mapRow(rs, 0);
        assertEquals(10L, mapped.getWorkingHoursId());
        assertEquals("CSACT001", mapped.getActivityId());
        assertEquals("MONDAY", mapped.getDayOfWeek());
        assertEquals(LocalTime.of(9, 0), mapped.getOpenTime());
        assertEquals(LocalTime.of(22, 0), mapped.getCloseTime());
        assertTrue(!mapped.isClosed());
    }

    @Test
    void typeMismatchReturns400InsteadOf500() throws Exception {
        ActivityOfferService offerService = mock(ActivityOfferService.class);
        ActivityOfferController controller = new ActivityOfferController(offerService);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mockMvc.perform(get("/api/activities/offers/not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void storeOfferSqlQueriesTargetStoreOffersTable() throws Exception {
        Properties sql = new Properties();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("sql.properties")) {
            sql.load(in);
        }
        assertTrue(sql.getProperty("offer.save", "").contains("INTO store_offers"));
        assertTrue(sql.getProperty("offer.findAll", "").contains("FROM store_offers"));
        assertTrue(sql.getProperty("offer.findByOfferId", "").contains("FROM store_offers"));
        assertTrue(sql.getProperty("offer.findByVendorId", "").contains("FROM store_offers WHERE vendor_id = ?"));
        assertTrue(sql.getProperty("offer.update", "").contains("UPDATE store_offers"));
        assertTrue(sql.getProperty("offer.delete", "").contains("DELETE FROM store_offers"));
    }

    @Test
    void playBookingsAndDashboardSqlBindAllParametersIncludingPlayPrefix() throws Exception {
        Properties sql = new Properties();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("sql.properties")) {
            sql.load(in);
        }
        String getAllSql = sql.getProperty("play.booking.getAll", "");
        String getBookingsCountSql = sql.getProperty("play.dashboard.getBookings", "");
        assertEquals(8, getAllSql.chars().filter(c -> c == '?').count());
        assertEquals(6, getBookingsCountSql.chars().filter(c -> c == '?').count());
        assertTrue(getAllSql.contains("LEFT(COALESCE(b.id, ''), 5) = 'PLAY_'"));

        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        when(jdbcTemplate.query(
                eq(getAllSql),
                any(PlayBookingMapper.class),
                eq("CSV001"), eq("CSV001"), eq("CSV001"),
                any(), any(),
                eq("CSV001"),
                any(), any()))
                .thenReturn(Collections.emptyList());

        PlayBookingDaoImpl bookingDao = new PlayBookingDaoImpl(jdbcTemplate, new PlayBookingMapper());
        ReflectionTestUtils.setField(bookingDao, "getAllBookings", getAllSql);
        PlayBookingListRequest listReq = new PlayBookingListRequest();
        listReq.setVendorId("CSV001");
        listReq.setDate(null);
        assertEquals(0, bookingDao.getBookings(listReq).size());

        when(jdbcTemplate.queryForList(anyString(), eq("CSV001"))).thenReturn(Collections.emptyList());
        when(jdbcTemplate.queryForObject(
                eq(getBookingsCountSql),
                eq(Integer.class),
                eq("CSV001"), eq(LocalDate.of(2026, 12, 15)),
                eq("CSV001"), eq("CSV001"), eq("CSV001"),
                eq(LocalDate.of(2026, 12, 15))))
                .thenReturn(2);

        PlayDashboardOverviewDaoImpl overviewDao = new PlayDashboardOverviewDaoImpl(
                jdbcTemplate, new PlayDashboardOverviewMapper());
        ReflectionTestUtils.setField(overviewDao, "getVenueQuery", sql.getProperty("play.dashboard.getVenue"));
        ReflectionTestUtils.setField(overviewDao, "getBookingsQuery", getBookingsCountSql);
        PlayDashboardOverviewRequest ovReq = new PlayDashboardOverviewRequest();
        ovReq.setVendorId("CSV001");
        ovReq.setDate(LocalDate.of(2026, 12, 15));
        assertEquals(2, overviewDao.getOverview(ovReq).getBookings());
    }
}
