package com.renovationplanner.backend.floorplan;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "rooms")
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "floor_id", nullable = false)
    private Floor floor;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(name = "x_mm", nullable = false)
    private int xMm;

    @Column(name = "y_mm", nullable = false)
    private int yMm;

    @Column(name = "width_mm", nullable = false)
    private int widthMm;

    @Column(name = "depth_mm", nullable = false)
    private int depthMm;

    protected Room() {
    }

    public Room(Floor floor, String name, int xMm, int yMm, int widthMm, int depthMm) {
        this.floor = floor;
        this.name = name;
        update(name, xMm, yMm, widthMm, depthMm);
    }

    public Long getId() { return id; }
    public Floor getFloor() { return floor; }
    public String getName() { return name; }
    public int getXmm() { return xMm; }
    public int getYmm() { return yMm; }
    public int getWidthMm() { return widthMm; }
    public int getDepthMm() { return depthMm; }

    public void update(String name, int xMm, int yMm, int widthMm, int depthMm) {
        this.name = name;
        this.xMm = xMm;
        this.yMm = yMm;
        this.widthMm = widthMm;
        this.depthMm = depthMm;
    }
}
