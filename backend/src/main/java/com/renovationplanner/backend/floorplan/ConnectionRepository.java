package com.renovationplanner.backend.floorplan;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConnectionRepository extends JpaRepository<Connection, Long> {
    List<Connection> findAllByFloorIdOrderByIdAsc(Long floorId);
}
