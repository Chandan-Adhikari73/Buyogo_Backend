
package com.factory.repo;

import com.factory.model.MachineEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface MachineEventRepository extends JpaRepository<MachineEvent, String> {
    List<MachineEvent> findByMachineIdAndEventTimeGreaterThanEqualAndEventTimeLessThan(
            String machineId, Instant start, Instant end);
}
