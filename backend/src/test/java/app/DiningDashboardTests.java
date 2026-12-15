package app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import app.controller.DiningCategoryController;
import app.controller.VendorDiningRegistrationController;
import app.dao.impl.VendorDiningRegistrationDaoImpl;
import app.dto.DiningCategoryResponse;
import app.entity.Offer;
import app.entity.RestaurantTable;
import app.entity.TimeSlot;
import app.exception.GlobalExceptionHandler;
import app.exception.InvalidDiningRequestException;
import app.exception.RestaurantDetailsNotFoundException;
import app.mapper.OfferRowMapper;
import app.service.DiningCategoryService;
import app.service.DiningUserSyncService;
import app.service.impl.VendorDiningRegistrationServiceImpl;

class DiningDashboardTests {

    @Test
    void diningCategorySupportsMultipartAndRejectsJsonWith415() throws Exception {
        DiningCategoryService service = mock(DiningCategoryService.class);
        DiningCategoryResponse created = new DiningCategoryResponse();
        created.setCategoryId("CSCAT001");
        created.setVendorId("CSV001");
        created.setName("North Indian");
        created.setLocation("Chennai");
        created.setImage("dining/categories/test.png");
        created.setStatus("ACTIVE");
        when(service.createCategory(any())).thenReturn(created);

        DiningCategoryController controller = new DiningCategoryController();
        ReflectionTestUtils.setField(controller, "diningCategoryService", service);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        MockMultipartFile image = new MockMultipartFile(
                "image", "cat.png", "image/png", new byte[] {1, 2, 3});
        mockMvc.perform(multipart("/api/dining-categories")
                        .file(image)
                        .param("vendorId", "CSV001")
                        .param("name", "North Indian")
                        .param("location", "Chennai")
                        .param("status", "ACTIVE"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categoryId").value("CSCAT001"))
                .andExpect(jsonPath("$.image").value("dining/categories/test.png"));

        mockMvc.perform(post("/api/dining-categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vendorId\":\"CSV001\",\"name\":\"North Indian\"}"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void diningSlotsAndNotFoundExceptionsReturnProperStatus() throws Exception {
        VendorDiningRegistrationServiceImpl service = mock(VendorDiningRegistrationServiceImpl.class);
        TimeSlot slot = new TimeSlot();
        slot.setSlotId("CSTS001");
        slot.setVendorId("CSV001");
        slot.setDayOfWeek("SLOT");
        slot.setSlotStartTime("12:00");
        slot.setSlotEndTime("14:00");
        slot.setStatus("ACTIVE");
        when(service.getDiningSlots("CSV001")).thenReturn(List.of(slot));
        when(service.createDiningSlot(eq("CSV001"), any())).thenReturn(slot);
        when(service.updateDiningSlot(eq("CSTS001"), eq("CSV001"), any())).thenReturn(slot);
        when(service.deleteDiningSlot("CSTS001", "CSV001")).thenReturn(true);
        when(service.getRestaurantDetails("MISSING"))
                .thenThrow(new RestaurantDetailsNotFoundException("Restaurant details not found"));

        VendorDiningRegistrationController controller = new VendorDiningRegistrationController();
        ReflectionTestUtils.setField(controller, "vendorDiningRegistrationService", service);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mockMvc.perform(get("/api/vendor/dining-slots").param("vendorId", "CSV001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].slotId").value("CSTS001"));

        mockMvc.perform(post("/api/vendor/dining-slots")
                        .param("vendorId", "CSV001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"slotStartTime\":\"12:00\",\"slotEndTime\":\"14:00\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.slotId").value("CSTS001"));

        mockMvc.perform(put("/api/vendor/dining-slots/CSTS001")
                        .param("vendorId", "CSV001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"slotStartTime\":\"12:00\",\"slotEndTime\":\"14:00\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slotId").value("CSTS001"));

        mockMvc.perform(delete("/api/vendor/dining-slots/CSTS001").param("vendorId", "CSV001"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/vendor/menu-images").param("vendorId", "MISSING"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Restaurant details not found"));
    }

    @Test
    void diningServiceAllowsUnavailableTableStatusAndValidatesSlotTimes() {
        VendorDiningRegistrationDaoImpl dao = mock(VendorDiningRegistrationDaoImpl.class);
        DiningUserSyncService syncService = mock(DiningUserSyncService.class);
        VendorDiningRegistrationServiceImpl service = new VendorDiningRegistrationServiceImpl();
        ReflectionTestUtils.setField(service, "vendorDiningRegistrationDao", dao);
        ReflectionTestUtils.setField(service, "diningUserSyncService", syncService);

        when(dao.getLatestTableId()).thenReturn("CSTB001");
        when(dao.saveTable(any())).thenReturn(true);
        RestaurantTable table = new RestaurantTable();
        table.setVendorId("CSV001");
        table.setTableNumber("T2");
        table.setCapacity(4);
        table.setZoneName("AC Dining");
        table.setTableStatus("Unavailable");
        assertTrue(service.createTable(table));

        TimeSlot invalidSlot = new TimeSlot();
        invalidSlot.setSlotStartTime("15:00");
        invalidSlot.setSlotEndTime("14:00");
        invalidSlot.setStatus("ACTIVE");
        assertThrows(InvalidDiningRequestException.class,
                () -> service.createDiningSlot("CSV001", invalidSlot));
    }

    @Test
    void offerRowMapperHandlesDiningOfferTitleAndOfferDescriptionColumns() throws Exception {
        ResultSet rs = mock(ResultSet.class);
        ResultSetMetaData meta = mock(ResultSetMetaData.class);
        when(rs.getMetaData()).thenReturn(meta);
        List<String> cols = List.of("offer_id", "id", "offer_title", "offer_description", "status");
        when(meta.getColumnCount()).thenReturn(cols.size());
        for (int i = 0; i < cols.size(); i++) {
            when(meta.getColumnLabel(i + 1)).thenReturn(cols.get(i));
        }
        when(rs.getString("offer_id")).thenReturn("CSOF001");
        when(rs.getString("id")).thenReturn("DIN_CSV001");
        when(rs.getString("offer_title")).thenReturn("Lunch Special");
        when(rs.getString("offer_description")).thenReturn("20% off");
        when(rs.getString("status")).thenReturn("ACTIVE");

        Offer mapped = new OfferRowMapper().mapRow(rs, 0);
        assertEquals("CSOF001", mapped.getOfferId());
        assertEquals("Lunch Special", mapped.getOfferTitle());
        assertEquals("20% off", mapped.getOfferDescription());
        assertNull(mapped.getVendorId());
    }
}
