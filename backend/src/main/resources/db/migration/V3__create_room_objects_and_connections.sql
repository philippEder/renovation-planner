CREATE TABLE room_objects (
    id BIGSERIAL PRIMARY KEY,
    room_id BIGINT NOT NULL REFERENCES rooms(id) ON DELETE CASCADE,
    type VARCHAR(20) NOT NULL CHECK (type IN ('CHIMNEY', 'WALL', 'COLUMN', 'SHAFT', 'STAIRS')),
    x_mm INTEGER NOT NULL CHECK (x_mm >= 0),
    y_mm INTEGER NOT NULL CHECK (y_mm >= 0),
    width_mm INTEGER NOT NULL CHECK (width_mm > 0),
    depth_mm INTEGER NOT NULL CHECK (depth_mm > 0)
);

CREATE INDEX room_objects_room_id_idx ON room_objects(room_id);

CREATE TABLE connections (
    id BIGSERIAL PRIMARY KEY,
    floor_id BIGINT NOT NULL REFERENCES floors(id) ON DELETE CASCADE,
    from_room_id BIGINT NOT NULL REFERENCES rooms(id) ON DELETE CASCADE,
    to_room_id BIGINT NOT NULL REFERENCES rooms(id) ON DELETE CASCADE,
    type VARCHAR(20) NOT NULL CHECK (type IN ('DOOR', 'PASSAGE', 'OPENING')),
    CHECK (from_room_id <> to_room_id)
);

CREATE INDEX connections_floor_id_idx ON connections(floor_id);
