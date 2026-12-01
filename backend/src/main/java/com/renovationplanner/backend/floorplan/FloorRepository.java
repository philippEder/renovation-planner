package com.renovationplanner.backend.floorplan;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface FloorRepository extends JpaRepository<Floor, Long> {
    List<Floor> findAllByOrderBySortOrderAsc();

    @Query("select max(f.sortOrder) from Floor f")
    Optional<Integer> findMaxSortOrder();
}
