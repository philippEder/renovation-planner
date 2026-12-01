package com.renovationplanner.backend.floorplan;

import static com.renovationplanner.backend.floorplan.FloorPlanDtos.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class FloorPlanServiceTests {
    @Autowired
    private FloorPlanService service;
    @Autowired
    private ConnectionRepository connections;
    @Autowired
    private RoomObjectRepository roomObjects;
    @Autowired
    private RoomRepository rooms;
    @Autowired
    private FloorRepository floors;

    @BeforeEach
    void resetDatabase() {
        connections.deleteAll();
        roomObjects.deleteAll();
        rooms.deleteAll();
        floors.deleteAll();
    }

    @Test
    void createsOrdersAndDeletesFloors() {
        FloorResponse ground = service.createFloor(new CreateFloorRequest("EG"));
        FloorResponse upper = service.createFloor(new CreateFloorRequest("OG"));

        assertThat(service.reorderFloors(new ReorderFloorsRequest(List.of(upper.id(), ground.id()))))
                .extracting(FloorResponse::name).containsExactly("OG", "EG");
        service.deleteFloor(upper.id());

        assertThat(service.listFloors()).extracting(FloorResponse::sortOrder).containsExactly(0);
        assertThat(service.listFloors()).extracting(FloorResponse::name).containsExactly("EG");
    }

    @Test
    void snapsGeometryAndRejectsInvalidGeometry() {
        FloorResponse floor = service.createFloor(new CreateFloorRequest("EG"));
        RoomResponse room = service.createRoom(floor.id(), new RoomRequest("Bad", 24, 75, 127, 176, true));

        assertThat(room.xMm()).isZero();
        assertThat(room.yMm()).isEqualTo(100);
        assertThat(room.widthMm()).isEqualTo(150);
        assertThat(room.depthMm()).isEqualTo(200);
        assertThat(room.grossAreaSqm()).isEqualByComparingTo("0.030000");
        assertThatThrownBy(() -> service.createRoom(floor.id(), new RoomRequest("Ungültig", 0, 0, 0, 200, false)))
                .isInstanceOf(FloorPlanException.class);
    }

    @Test
    void calculatesUsableAreaAndCascadesRoomContents() {
        FloorResponse floor = service.createFloor(new CreateFloorRequest("EG"));
        RoomResponse first = service.createRoom(floor.id(), new RoomRequest("Bad", 0, 0, 3000, 2400, false));
        RoomResponse second = service.createRoom(floor.id(), new RoomRequest("Diele", 3000, 0, 1000, 2400, false));
        service.createRoomObject(first.id(), new RoomObjectRequest(ObjectType.CHIMNEY, 0, 0, 1000, 1100, false));
        service.createConnection(floor.id(), new ConnectionRequest(first.id(), second.id(), ConnectionType.DOOR));

        FloorPlanResponse plan = service.getFloorPlan(floor.id());
        assertThat(plan.rooms().getFirst().usableAreaSqm()).isEqualByComparingTo("6.100000");
        service.deleteRoom(first.id());

        assertThat(roomObjects.count()).isZero();
        assertThat(connections.count()).isZero();
    }

    @Test
    void rejectsSelfAndCrossFloorConnectionsAndReportsOverlaps() {
        FloorResponse floor = service.createFloor(new CreateFloorRequest("EG"));
        RoomResponse first = service.createRoom(floor.id(), new RoomRequest("Bad", 0, 0, 3000, 2400, false));
        RoomResponse overlapping = service.createRoom(floor.id(), new RoomRequest("Diele", 2000, 0, 2000, 2400, false));
        FloorResponse otherFloor = service.createFloor(new CreateFloorRequest("OG"));
        RoomResponse upstairs = service.createRoom(otherFloor.id(), new RoomRequest("Schlafzimmer", 0, 0, 3000, 2400, false));

        assertThat(service.getFloorPlan(floor.id()).overlapWarnings()).hasSize(1);
        assertThatThrownBy(() -> service.createConnection(floor.id(), new ConnectionRequest(first.id(), first.id(), ConnectionType.DOOR)))
                .isInstanceOf(FloorPlanException.class);
        assertThatThrownBy(() -> service.createConnection(floor.id(), new ConnectionRequest(first.id(), upstairs.id(), ConnectionType.DOOR)))
                .isInstanceOf(FloorPlanException.class);
        assertThat(service.getProjectAreas().totals().grossAreaSqm()).isEqualByComparingTo(new BigDecimal("19.200000"));
        assertThat(overlapping.name()).isEqualTo("Diele");
    }
}
