package com.renovationplanner.backend.floorplan;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomObjectRepository extends JpaRepository<RoomObject, Long> {
    List<RoomObject> findAllByRoomIdOrderByIdAsc(Long roomId);
}
