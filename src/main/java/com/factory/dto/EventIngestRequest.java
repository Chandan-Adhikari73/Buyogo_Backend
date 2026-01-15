
package com.factory.dto;

import java.time.Instant;

public class EventIngestRequest {
    public String eventId;
    public Instant eventTime;
    public Instant receivedTime;
    public String machineId;
    public long durationMs;
    public int defectCount;
}
