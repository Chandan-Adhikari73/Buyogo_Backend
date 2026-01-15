
package com.factory.controller;

import com.factory.dto.EventIngestRequest;
import com.factory.service.EventService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/events")
public class EventController {

    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    @PostMapping("/batch")
    public Map<String, Object> ingest(@RequestBody List<EventIngestRequest> events) {
        return service.ingest(events);
    }
}
