
package com.factory.controller;

import com.factory.model.MachineEvent;
import com.factory.repo.MachineEventRepository;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/stats")
public class StatsController {

    private final MachineEventRepository repo;

    public StatsController(MachineEventRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public Map<String, Object> stats(@RequestParam String machineId,
                                     @RequestParam Instant start,
                                     @RequestParam Instant end) {

        List<MachineEvent> events =
                repo.findByMachineIdAndEventTimeGreaterThanEqualAndEventTimeLessThan(machineId, start, end);

        long eventsCount = events.size();
        long defects = events.stream()
                .filter(e -> e.getDefectCount() >= 0)
                .mapToLong(MachineEvent::getDefectCount)
                .sum();

        double hours = Duration.between(start, end).toSeconds() / 3600.0;
        double rate = hours == 0 ? 0 : defects / hours;

        return Map.of(
                "machineId", machineId,
                "start", start,
                "end", end,
                "eventsCount", eventsCount,
                "defectsCount", defects,
                "avgDefectRate", rate,
                "status", rate < 2.0 ? "Healthy" : "Warning"
        );
    }
}
