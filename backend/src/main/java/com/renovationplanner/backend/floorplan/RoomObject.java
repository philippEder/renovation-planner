package com.renovationplanner.backend.floorplan;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "room_objects")
public class RoomObject {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ObjectType type;

    @Column(name = "x_mm", nullable = false)
    private int xMm;
    @Column(name = "y_mm", nullable = false)
    private int yMm;
    @Column(name = "width_mm", nullable = false)
    private int widthMm;
    @Column(name = "depth_mm", nullable = false)
    private int depthMm;

    protected RoomObject() {
    }

    public RoomObject(Room room, ObjectType type, int xMm, int yMm, int widthMm, int depthMm) {
        this.room = room;
        update(type, xMm, yMm, widthMm, depthMm);
    }

    public Long getId() { return id; }
    public Room getRoom() { return room; }
    public ObjectType getType() { return type; }
    public int getXmm() { return xMm; }
    public int getYmm() { return yMm; }
    public int getWidthMm() { return widthMm; }
    public int getDepthMm() { return depthMm; }

    public void update(ObjectType type, int xMm, int yMm, int widthMm, int depthMm) {
        this.type = type;
        this.xMm = xMm;
        this.yMm = yMm;
        this.widthMm = widthMm;
        this.depthMm = depthMm;
    }
}
