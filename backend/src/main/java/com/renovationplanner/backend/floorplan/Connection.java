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
@Table(name = "connections")
public class Connection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "floor_id", nullable = false)
    private Floor floor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "from_room_id", nullable = false)
    private Room fromRoom;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "to_room_id", nullable = false)
    private Room toRoom;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ConnectionType type;

    protected Connection() {
    }

    public Connection(Floor floor, Room fromRoom, Room toRoom, ConnectionType type) {
        this.floor = floor;
        this.fromRoom = fromRoom;
        this.toRoom = toRoom;
        this.type = type;
    }

    public Long getId() { return id; }
    public Floor getFloor() { return floor; }
    public Room getFromRoom() { return fromRoom; }
    public Room getToRoom() { return toRoom; }
    public ConnectionType getType() { return type; }
    public void update(Room fromRoom, Room toRoom, ConnectionType type) {
        this.fromRoom = fromRoom;
        this.toRoom = toRoom;
        this.type = type;
    }
}
