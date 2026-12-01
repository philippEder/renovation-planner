# Spec Delta

## Purpose

Lets a DIY renovator lay out one or more floors of a home: placing rooms, adding non-usable objects inside them, connecting rooms, and seeing gross and usable areas that drive cost calculations.

## ADDED Requirements

### Requirement: Manage multiple floors
The system SHALL let the user create, rename, reorder, and delete floors in a project, and SHALL let the user switch which floor is displayed.

#### Scenario: Add a floor
- **WHEN** the user adds a floor named "OG"
- **THEN** it appears in the ordered floor list and can be selected

#### Scenario: Switch the displayed floor
- **WHEN** the user selects the "EG" floor
- **THEN** only the rooms, objects, and connections of "EG" are displayed

### Requirement: Create rooms placed on a floor
The system SHALL let the user add a room to a floor with a name, position (x, y), width, and depth in meters, and SHALL compute its gross area as width multiplied by depth.

#### Scenario: Add a room
- **WHEN** the user adds room "Bad" at x=0, y=0 with width 3.0 m and depth 2.4 m
- **THEN** the room is stored and its gross area is shown as 7.2 m²

### Requirement: Move and resize rooms on a grid
The system SHALL let the user move and resize a room by dragging on a grid and SHALL snap the room's position and size to the grid.

#### Scenario: Move a room
- **WHEN** the user drags a room and releases it
- **THEN** its position snaps to the nearest grid point

#### Scenario: Resize a room
- **WHEN** the user resizes a room by dragging a handle
- **THEN** its width and depth snap to the grid and its area is recomputed

### Requirement: Set exact room geometry numerically
The system SHALL provide numeric fields to set a room's position, width, and depth exactly, overriding grid snapping.

#### Scenario: Enter exact values
- **WHEN** the user enters x=1.25 m and width=3.2 m for a room
- **THEN** the room uses those exact values and its area is recomputed

### Requirement: Detect overlapping rooms
The system SHALL detect when two rooms on the same floor overlap and SHALL show a warning naming the overlapping rooms.

#### Scenario: Overlapping rooms
- **WHEN** the user places two rooms that intersect on the same floor
- **THEN** a warning identifies both overlapping rooms

### Requirement: Add objects inside rooms
The system SHALL let the user add objects to a room with a type (chimney, wall, column, shaft, stairs), a position, width, and depth, and SHALL display them inside the room.

#### Scenario: Add a chimney
- **WHEN** the user adds a chimney object inside room "Bad"
- **THEN** the chimney is displayed inside that room

### Requirement: Compute usable area excluding objects
The system SHALL compute a room's usable area as its gross area minus the total footprint of its objects.

#### Scenario: Useful area after objects
- **WHEN** a room has a gross area of 7.2 m² and its objects total 1.1 m²
- **THEN** its usable area is shown as 6.1 m²

### Requirement: Show per-floor and project area totals
The system SHALL show each floor's gross and usable area totals and the project's gross and usable area totals across all floors.

#### Scenario: Area totals
- **WHEN** two floors contain rooms
- **THEN** each floor and the whole project show their gross and usable area totals

### Requirement: Connect rooms
The system SHALL let the user create a connection between two rooms on the same floor with a type (door, passage, opening), and SHALL display the connection on the floor plan.

#### Scenario: Connect two rooms
- **WHEN** the user connects "Diele" to "Bad" with type door
- **THEN** the connection is displayed between the two rooms

#### Scenario: Reject a self-connection
- **WHEN** the user tries to connect a room to itself
- **THEN** the connection is rejected

### Requirement: Edit and remove rooms, objects, and connections
The system SHALL let the user edit and remove rooms, objects, and connections, and SHALL remove a room's objects and connections when the room is removed.

#### Scenario: Remove a room with contents
- **WHEN** the user removes a room
- **THEN** its objects and connections are removed as well

#### Scenario: Remove an object
- **WHEN** the user removes an object from a room
- **THEN** the room's usable area is recomputed

### Requirement: Reject invalid geometry
The system SHALL reject non-positive or non-numeric dimensions and positions and SHALL keep the affected room or object unchanged.

#### Scenario: Invalid dimension
- **WHEN** the user enters a width of 0 or a non-numeric value
- **THEN** the system reports a validation error and does not save the change
