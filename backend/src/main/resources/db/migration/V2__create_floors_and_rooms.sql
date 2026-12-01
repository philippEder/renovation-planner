CREATE TABLE floors (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    sort_order INTEGER NOT NULL
);

CREATE INDEX floors_sort_order_idx ON floors(sort_order);

CREATE TABLE rooms (
    id BIGSERIAL PRIMARY KEY,
    floor_id BIGINT NOT NULL REFERENCES floors(id) ON DELETE CASCADE,
    name VARCHAR(120) NOT NULL,
    x_mm INTEGER NOT NULL CHECK (x_mm >= 0),
    y_mm INTEGER NOT NULL CHECK (y_mm >= 0),
    width_mm INTEGER NOT NULL CHECK (width_mm > 0),
    depth_mm INTEGER NOT NULL CHECK (depth_mm > 0)
);

CREATE INDEX rooms_floor_id_idx ON rooms(floor_id);
