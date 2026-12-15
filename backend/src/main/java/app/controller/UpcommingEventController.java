
package app.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import app.dto.UpcommingEventDto;
import app.service.UpcommingEventService;

@RestController
@RequestMapping("/api/vendor")
@CrossOrigin
public class UpcommingEventController {

    @Autowired
    private UpcommingEventService upcommingEventService;

    @GetMapping("/upcoming-events")
    public ResponseEntity<List<UpcommingEventDto>> getUpcomingEvents(
            @RequestParam("id") String vendorId,
            @RequestParam(required = false) Integer year,

            @RequestParam(required = false) Integer month,

            @RequestParam(required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            
    		LocalDate date) {

        List<UpcommingEventDto> response =
                upcommingEventService.getUpcomingEvents(vendorId, year, month, date);

        return ResponseEntity.ok(response);
    
    }
}
