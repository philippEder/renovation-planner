package com.renovationplanner.backend.floorplan;

import java.math.BigDecimal;
import java.util.List;

public final class FloorPlanDtos {
    private FloorPlanDtos() {
    }

    public record CreateFloorRequest(String name) { }
    public record RenameFloorRequest(String name) { }
    public record ReorderFloorsRequest(List<Long> floorIds) { }

    public record RoomRequest(
            String name,
            Integer xMm,
            Integer yMm,
            Integer widthMm,
            Integer depthMm,
            Boolean snapToGrid) { }

    public record RoomObjectRequest(
            ObjectType type,
            Integer xMm,
            Integer yMm,
            Integer widthMm,
            Integer depthMm,
            Boolean snapToGrid) { }

    public record ConnectionRequest(Long fromRoomId, Long toRoomId, ConnectionType type) { }

    public record FloorResponse(Long id, String name, int sortOrder) { }

    public record AreaTotals(BigDecimal grossAreaSqm, BigDecimal usableAreaSqm) { }

    public record RoomObjectResponse(
            Long id,
            ObjectType type,
            int xMm,
            int yMm,
            int widthMm,
            int depthMm,
            BigDecimal areaSqm) { }

    public record RoomResponse(
            Long id,
            String name,
            int xMm,
            int yMm,
            int widthMm,
            int depthMm,
            BigDecimal grossAreaSqm,
            BigDecimal usableAreaSqm,
            List<RoomObjectResponse> objects) { }

    public record ConnectionResponse(Long id, Long fromRoomId, Long toRoomId, ConnectionType type) { }

    public record OverlapWarning(Long firstRoomId, String firstRoomName, Long secondRoomId, String secondRoomName) { }

    public record FloorPlanResponse(
            FloorResponse floor,
            List<RoomResponse> rooms,
            List<ConnectionResponse> connections,
            AreaTotals totals,
            List<OverlapWarning> overlapWarnings) { }

    public record ProjectAreaResponse(AreaTotals totals, List<FloorAreaResponse> floors) { }

    public record FloorAreaResponse(Long floorId, String floorName, AreaTotals totals) { }
}
