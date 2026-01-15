
package com.factory.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "machine_events", indexes = {
        @Index(columnList = "machineId,eventTime")
})
public class MachineEvent {

    @Id
    private String eventId;

    private String machineId;

    private Instant eventTime;

    private Instant receivedTime;

    private long durationMs;

    private int defectCount;

    @Lob
    private String payloadHash;

    public boolean payloadEquals(MachineEvent other) {
        return Objects.equals(this.payloadHash, other.payloadHash);
    }

    // getters and setters
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public String getMachineId() { return machineId; }
    public void setMachineId(String machineId) { this.machineId = machineId; }
    public Instant getEventTime() { return eventTime; }
    public void setEventTime(Instant eventTime) { this.eventTime = eventTime; }
    public Instant getReceivedTime() { return receivedTime; }
    public void setReceivedTime(Instant receivedTime) { this.receivedTime = receivedTime; }
    public long getDurationMs() { return durationMs; }
    public void setDurationMs(long durationMs) { this.durationMs = durationMs; }
    public int getDefectCount() { return defectCount; }
    public void setDefectCount(int defectCount) { this.defectCount = defectCount; }
    public String getPayloadHash() { return payloadHash; }
    public void setPayloadHash(String payloadHash) { this.payloadHash = payloadHash; }
}
