package com.renovationplanner.backend.floorplan;

import static com.renovationplanner.backend.floorplan.FloorPlanDtos.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class FloorPlanService {
    public static final int GRID_SIZE_MM = 50;

    private final FloorRepository floors;
    private final RoomRepository rooms;
    private final RoomObjectRepository roomObjects;
    private final ConnectionRepository connections;

    public FloorPlanService(FloorRepository floors, RoomRepository rooms,
            RoomObjectRepository roomObjects, ConnectionRepository connections) {
        this.floors = floors;
        this.rooms = rooms;
        this.roomObjects = roomObjects;
        this.connections = connections;
    }

    @Transactional(readOnly = true)
    public List<FloorResponse> listFloors() {
        return floors.findAllByOrderBySortOrderAsc().stream().map(this::floorResponse).toList();
    }

    public FloorResponse createFloor(CreateFloorRequest request) {
        String name = requiredName(request == null ? null : request.name(), "name");
        int nextOrder = floors.findMaxSortOrder().map(order -> order + 1).orElse(0);
        return floorResponse(floors.save(new Floor(name, nextOrder)));
    }

    public FloorResponse renameFloor(long floorId, RenameFloorRequest request) {
        Floor floor = requiredFloor(floorId);
        floor.rename(requiredName(request == null ? null : request.name(), "name"));
        return floorResponse(floor);
    }

    public List<FloorResponse> reorderFloors(ReorderFloorsRequest request) {
        List<Long> requestedIds = request == null ? null : request.floorIds();
        List<Floor> existing = floors.findAllByOrderBySortOrderAsc();
        if (requestedIds == null || requestedIds.size() != existing.size()
                || new HashSet<>(requestedIds).size() != existing.size()
                || !new HashSet<>(requestedIds).equals(existing.stream().map(Floor::getId).collect(java.util.stream.Collectors.toSet()))) {
            throw invalid("floorIds", "The reordered floor list must contain every floor exactly once.");
        }
        for (int index = 0; index < requestedIds.size(); index++) {
            requiredFloor(requestedIds.get(index)).setSortOrder(index);
        }
        return listFloors();
    }

    public void deleteFloor(long floorId) {
        floors.delete(requiredFloor(floorId));
        floors.flush();
        List<Floor> remaining = floors.findAllByOrderBySortOrderAsc();
        for (int index = 0; index < remaining.size(); index++) {
            remaining.get(index).setSortOrder(index);
        }
    }

    public RoomResponse createRoom(long floorId, RoomRequest request) {
        Floor floor = requiredFloor(floorId);
        Geometry geometry = geometry(request == null ? null : request.xMm(), request == null ? null : request.yMm(),
                request == null ? null : request.widthMm(), request == null ? null : request.depthMm(),
                request == null ? null : request.snapToGrid());
        Room room = rooms.save(new Room(floor, requiredName(request == null ? null : request.name(), "name"),
                geometry.xMm(), geometry.yMm(), geometry.widthMm(), geometry.depthMm()));
        return roomResponse(room);
    }

    @Transactional(readOnly = true)
    public List<RoomResponse> listRooms(long floorId) {
        requiredFloor(floorId);
        return rooms.findAllByFloorIdOrderByIdAsc(floorId).stream().map(this::roomResponse).toList();
    }

    public RoomResponse updateRoom(long roomId, RoomRequest request) {
        Room room = requiredRoom(roomId);
        Geometry geometry = geometry(request == null ? null : request.xMm(), request == null ? null : request.yMm(),
                request == null ? null : request.widthMm(), request == null ? null : request.depthMm(),
                request == null ? null : request.snapToGrid());
        room.update(requiredName(request == null ? null : request.name(), "name"), geometry.xMm(), geometry.yMm(),
                geometry.widthMm(), geometry.depthMm());
        return roomResponse(room);
    }

    public void deleteRoom(long roomId) {
        rooms.delete(requiredRoom(roomId));
        rooms.flush();
    }

    public RoomObjectResponse createRoomObject(long roomId, RoomObjectRequest request) {
        Room room = requiredRoom(roomId);
        if (request == null || request.type() == null) {
            throw invalid("type", "An object type is required.");
        }
        Geometry geometry = geometry(request.xMm(), request.yMm(), request.widthMm(), request.depthMm(), request.snapToGrid());
        return roomObjectResponse(roomObjects.save(new RoomObject(room, request.type(), geometry.xMm(), geometry.yMm(),
                geometry.widthMm(), geometry.depthMm())));
    }

    public RoomObjectResponse updateRoomObject(long objectId, RoomObjectRequest request) {
        RoomObject roomObject = roomObjects.findById(objectId)
                .orElseThrow(() -> notFound("room object", objectId));
        if (request == null || request.type() == null) {
            throw invalid("type", "An object type is required.");
        }
        Geometry geometry = geometry(request.xMm(), request.yMm(), request.widthMm(), request.depthMm(), request.snapToGrid());
        roomObject.update(request.type(), geometry.xMm(), geometry.yMm(), geometry.widthMm(), geometry.depthMm());
        return roomObjectResponse(roomObject);
    }

    public void deleteRoomObject(long objectId) {
        if (!roomObjects.existsById(objectId)) {
            throw notFound("room object", objectId);
        }
        roomObjects.deleteById(objectId);
    }

    public ConnectionResponse createConnection(long floorId, ConnectionRequest request) {
        Floor floor = requiredFloor(floorId);
        ConnectionParts parts = connectionParts(floor, request);
        return connectionResponse(connections.save(new Connection(floor, parts.fromRoom(), parts.toRoom(), parts.type())));
    }

    public ConnectionResponse updateConnection(long connectionId, ConnectionRequest request) {
        Connection connection = connections.findById(connectionId)
                .orElseThrow(() -> notFound("connection", connectionId));
        ConnectionParts parts = connectionParts(connection.getFloor(), request);
        connection.update(parts.fromRoom(), parts.toRoom(), parts.type());
        return connectionResponse(connection);
    }

    public void deleteConnection(long connectionId) {
        if (!connections.existsById(connectionId)) {
            throw notFound("connection", connectionId);
        }
        connections.deleteById(connectionId);
    }

    @Transactional(readOnly = true)
    public FloorPlanResponse getFloorPlan(long floorId) {
        Floor floor = requiredFloor(floorId);
        List<Room> floorRooms = rooms.findAllByFloorIdOrderByIdAsc(floorId);
        List<RoomResponse> roomResponses = floorRooms.stream().map(this::roomResponse).toList();
        return new FloorPlanResponse(floorResponse(floor), roomResponses,
                connections.findAllByFloorIdOrderByIdAsc(floorId).stream().map(this::connectionResponse).toList(),
                totals(roomResponses), overlapWarnings(floorRooms));
    }

    @Transactional(readOnly = true)
    public ProjectAreaResponse getProjectAreas() {
        List<FloorAreaResponse> floorAreas = floors.findAllByOrderBySortOrderAsc().stream().map(floor -> {
            List<RoomResponse> floorRooms = listRooms(floor.getId());
            return new FloorAreaResponse(floor.getId(), floor.getName(), totals(floorRooms));
        }).toList();
        BigDecimal gross = floorAreas.stream().map(area -> area.totals().grossAreaSqm()).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal usable = floorAreas.stream().map(area -> area.totals().usableAreaSqm()).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new ProjectAreaResponse(new AreaTotals(gross, usable), floorAreas);
    }

    private ConnectionParts connectionParts(Floor floor, ConnectionRequest request) {
        if (request == null || request.fromRoomId() == null || request.toRoomId() == null) {
            throw invalid("roomIds", "Both rooms are required.");
        }
        if (Objects.equals(request.fromRoomId(), request.toRoomId())) {
            throw invalid("toRoomId", "A room cannot be connected to itself.");
        }
        if (request.type() == null) {
            throw invalid("type", "A connection type is required.");
        }
        Room fromRoom = requiredRoom(request.fromRoomId());
        Room toRoom = requiredRoom(request.toRoomId());
        if (!Objects.equals(fromRoom.getFloor().getId(), floor.getId()) || !Objects.equals(toRoom.getFloor().getId(), floor.getId())) {
            throw invalid("roomIds", "Connections can only join rooms on the selected floor.");
        }
        return new ConnectionParts(fromRoom, toRoom, request.type());
    }

    private Geometry geometry(Integer xMm, Integer yMm, Integer widthMm, Integer depthMm, Boolean snapToGrid) {
        if (xMm == null || yMm == null || widthMm == null || depthMm == null) {
            throw invalid("geometry", "Position, width, and depth are required.");
        }
        if (xMm < 0 || yMm < 0) {
            throw invalid("position", "Positions must be zero or greater.");
        }
        if (widthMm <= 0 || depthMm <= 0) {
            throw invalid("dimensions", "Width and depth must be greater than zero.");
        }
        boolean snap = !Boolean.FALSE.equals(snapToGrid);
        return snap
                ? new Geometry(snap(xMm), snap(yMm), snap(widthMm), snap(depthMm))
                : new Geometry(xMm, yMm, widthMm, depthMm);
    }

    private int snap(int value) {
        return Math.toIntExact(Math.round(value / (double) GRID_SIZE_MM) * GRID_SIZE_MM);
    }

    private List<OverlapWarning> overlapWarnings(List<Room> floorRooms) {
        List<OverlapWarning> warnings = new ArrayList<>();
        for (int first = 0; first < floorRooms.size(); first++) {
            for (int second = first + 1; second < floorRooms.size(); second++) {
                Room a = floorRooms.get(first);
                Room b = floorRooms.get(second);
                if (a.getXmm() < b.getXmm() + b.getWidthMm() && a.getXmm() + a.getWidthMm() > b.getXmm()
                        && a.getYmm() < b.getYmm() + b.getDepthMm() && a.getYmm() + a.getDepthMm() > b.getYmm()) {
                    warnings.add(new OverlapWarning(a.getId(), a.getName(), b.getId(), b.getName()));
                }
            }
        }
        return warnings;
    }

    private AreaTotals totals(List<RoomResponse> roomResponses) {
        BigDecimal gross = roomResponses.stream().map(RoomResponse::grossAreaSqm).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal usable = roomResponses.stream().map(RoomResponse::usableAreaSqm).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new AreaTotals(gross, usable);
    }

    private FloorResponse floorResponse(Floor floor) {
        return new FloorResponse(floor.getId(), floor.getName(), floor.getSortOrder());
    }

    private RoomResponse roomResponse(Room room) {
        List<RoomObjectResponse> objects = roomObjects.findAllByRoomIdOrderByIdAsc(room.getId()).stream()
                .map(this::roomObjectResponse).toList();
        BigDecimal gross = area(room.getWidthMm(), room.getDepthMm());
        BigDecimal obstructed = objects.stream().map(RoomObjectResponse::areaSqm).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new RoomResponse(room.getId(), room.getName(), room.getXmm(), room.getYmm(), room.getWidthMm(), room.getDepthMm(),
                gross, gross.subtract(obstructed).max(BigDecimal.ZERO), objects);
    }

    private RoomObjectResponse roomObjectResponse(RoomObject object) {
        return new RoomObjectResponse(object.getId(), object.getType(), object.getXmm(), object.getYmm(), object.getWidthMm(),
                object.getDepthMm(), area(object.getWidthMm(), object.getDepthMm()));
    }

    private ConnectionResponse connectionResponse(Connection connection) {
        return new ConnectionResponse(connection.getId(), connection.getFromRoom().getId(), connection.getToRoom().getId(), connection.getType());
    }

    private BigDecimal area(int widthMm, int depthMm) {
        return BigDecimal.valueOf((long) widthMm * depthMm, 6).setScale(6, RoundingMode.UNNECESSARY);
    }

    private Floor requiredFloor(long id) {
        return floors.findById(id).orElseThrow(() -> notFound("floor", id));
    }

    private Room requiredRoom(long id) {
        return rooms.findById(id).orElseThrow(() -> notFound("room", id));
    }

    private String requiredName(String value, String field) {
        if (value == null || value.isBlank()) {
            throw invalid(field, "A name is required.");
        }
        return value.trim();
    }

    private FloorPlanException invalid(String field, String message) {
        return new FloorPlanException("VALIDATION_ERROR", field, message);
    }

    private FloorPlanException notFound(String resource, long id) {
        return new FloorPlanException("NOT_FOUND", null, "No " + resource + " exists with id " + id + ".");
    }

    private record Geometry(int xMm, int yMm, int widthMm, int depthMm) { }
    private record ConnectionParts(Room fromRoom, Room toRoom, ConnectionType type) { }
}
