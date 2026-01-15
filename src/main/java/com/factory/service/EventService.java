
package com.factory.service;

import com.factory.dto.EventIngestRequest;
import com.factory.model.MachineEvent;
import com.factory.repo.MachineEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

@Service
public class EventService {

    private final MachineEventRepository repo;

    public EventService(MachineEventRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public Map<String, Object> ingest(List<EventIngestRequest> events) {
        int accepted = 0, deduped = 0, updated = 0, rejected = 0;
        List<Map<String, String>> rejections = new ArrayList<>();

        for (EventIngestRequest e : events) {
            try {
                validate(e);
                String hash = hash(e);
                Optional<MachineEvent> existingOpt = repo.findById(e.eventId);

                if (existingOpt.isPresent()) {
                    MachineEvent existing = existingOpt.get();
                    if (existing.getPayloadHash().equals(hash)) {
                        deduped++;
                    } else if (e.receivedTime.isAfter(existing.getReceivedTime())) {
                        MachineEvent updatedEv = toEntity(e, hash);
                        repo.save(updatedEv);
                        updated++;
                    } else {
                        deduped++;
                    }
                } else {
                    repo.save(toEntity(e, hash));
                    accepted++;
                }
            } catch (IllegalArgumentException ex) {
                rejected++;
                rejections.add(Map.of("eventId", e.eventId, "reason", ex.getMessage()));
            }
        }
        return Map.of(
                "accepted", accepted,
                "deduped", deduped,
                "updated", updated,
                "rejected", rejected,
                "rejections", rejections
        );
    }

    private void validate(EventIngestRequest e) {
        if (e.durationMs < 0 || e.durationMs > Duration.ofHours(6).toMillis()) {
            throw new IllegalArgumentException("INVALID_DURATION");
        }
        if (e.eventTime.isAfter(Instant.now().plus(Duration.ofMinutes(15)))) {
            throw new IllegalArgumentException("EVENT_IN_FUTURE");
        }
    }

    private MachineEvent toEntity(EventIngestRequest e, String hash) {
        MachineEvent m = new MachineEvent();
        m.setEventId(e.eventId);
        m.setMachineId(e.machineId);
        m.setEventTime(e.eventTime);
        m.setReceivedTime(Instant.now());
        m.setDurationMs(e.durationMs);
        m.setDefectCount(e.defectCount);
        m.setPayloadHash(hash);
        return m;
    }

    private String hash(EventIngestRequest e) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            String raw = e.machineId + e.eventTime + e.durationMs + e.defectCount;
            return Base64.getEncoder().encodeToString(md.digest(raw.getBytes()));
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
