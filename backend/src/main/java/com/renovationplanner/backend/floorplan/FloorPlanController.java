package com.renovationplanner.backend.floorplan;

import static com.renovationplanner.backend.floorplan.FloorPlanDtos.*;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class FloorPlanController {
    private final FloorPlanService floorPlan;

    public FloorPlanController(FloorPlanService floorPlan) {
        this.floorPlan = floorPlan;
    }

    @GetMapping("/floors")
    public List<FloorResponse> listFloors() { return floorPlan.listFloors(); }

    @PostMapping("/floors")
    @ResponseStatus(HttpStatus.CREATED)
    public FloorResponse createFloor(@RequestBody CreateFloorRequest request) { return floorPlan.createFloor(request); }

    @PutMapping("/floors/{floorId}")
    public FloorResponse renameFloor(@PathVariable long floorId, @RequestBody RenameFloorRequest request) {
        return floorPlan.renameFloor(floorId, request);
    }

    @PutMapping("/floors/reorder")
    public List<FloorResponse> reorderFloors(@RequestBody ReorderFloorsRequest request) {
        return floorPlan.reorderFloors(request);
    }

    @DeleteMapping("/floors/{floorId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFloor(@PathVariable long floorId) { floorPlan.deleteFloor(floorId); }

    @GetMapping("/floors/{floorId}/plan")
    public FloorPlanResponse floorPlan(@PathVariable long floorId) { return floorPlan.getFloorPlan(floorId); }

    @GetMapping("/project/areas")
    public ProjectAreaResponse projectAreas() { return floorPlan.getProjectAreas(); }

    @GetMapping("/floors/{floorId}/rooms")
    public List<RoomResponse> listRooms(@PathVariable long floorId) { return floorPlan.listRooms(floorId); }

    @PostMapping("/floors/{floorId}/rooms")
    @ResponseStatus(HttpStatus.CREATED)
    public RoomResponse createRoom(@PathVariable long floorId, @RequestBody RoomRequest request) {
        return floorPlan.createRoom(floorId, request);
    }

    @PutMapping("/rooms/{roomId}")
    public RoomResponse updateRoom(@PathVariable long roomId, @RequestBody RoomRequest request) {
        return floorPlan.updateRoom(roomId, request);
    }

    @DeleteMapping("/rooms/{roomId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRoom(@PathVariable long roomId) { floorPlan.deleteRoom(roomId); }

    @PostMapping("/rooms/{roomId}/objects")
    @ResponseStatus(HttpStatus.CREATED)
    public RoomObjectResponse createRoomObject(@PathVariable long roomId, @RequestBody RoomObjectRequest request) {
        return floorPlan.createRoomObject(roomId, request);
    }

    @PutMapping("/room-objects/{objectId}")
    public RoomObjectResponse updateRoomObject(@PathVariable long objectId, @RequestBody RoomObjectRequest request) {
        return floorPlan.updateRoomObject(objectId, request);
    }

    @DeleteMapping("/room-objects/{objectId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRoomObject(@PathVariable long objectId) { floorPlan.deleteRoomObject(objectId); }

    @PostMapping("/floors/{floorId}/connections")
    @ResponseStatus(HttpStatus.CREATED)
    public ConnectionResponse createConnection(@PathVariable long floorId, @RequestBody ConnectionRequest request) {
        return floorPlan.createConnection(floorId, request);
    }

    @PutMapping("/connections/{connectionId}")
    public ConnectionResponse updateConnection(@PathVariable long connectionId, @RequestBody ConnectionRequest request) {
        return floorPlan.updateConnection(connectionId, request);
    }

    @DeleteMapping("/connections/{connectionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteConnection(@PathVariable long connectionId) { floorPlan.deleteConnection(connectionId); }
}
