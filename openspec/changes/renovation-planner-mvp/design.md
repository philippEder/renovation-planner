# Design

## Context

Greenfield app: Angular frontend, Spring Boot backend, PostgreSQL. See `proposal.md` for motivation and `specs/` for required behavior. The design must support a general DIY-renovator workflow: a multi-floor layout (rooms, non-usable objects, room connections) whose usable areas drive task quantities, plus selectable task variants and a generic phase guide.

## Goals / Non-Goals

**Goals:**
- A domain model where a project has ordered floors, each floor holds placed rooms and connections, and rooms hold objects that reduce usable area.
- Usable room areas flow into task quantities and variant prices.
- An easy-to-use 2D floor editor (Level B) without building a CAD application.
- Costs computed from stored inputs (not manually typed totals), so variant comparison stays correct.
- A generic, project-scoped model that works for any home, not one specific house.

**Non-Goals:**
- Level C editing: free-form polygons, rotation, arbitrary shapes, or sub-grid precision. v1 uses axis-aligned rectangles on a fixed grid.
- Cross-floor structural links (e.g. a stair connection between floors); stairs are modeled as a room object for now.
- Engineering calculators (Heizlast, U-values, material take-off); the app computes only arithmetic (area, quantity x unit price).
- Authentication, multi-user sharing, and roles (deferred; see Open Questions).
- Scheduling/Gantt, quotes, and documents (not part of this change's specs).

## Decisions

### Monorepo with `frontend/` and `backend/`
Angular and Spring Boot live in one repository as separate build units.
- Alternative: separate repos. Rejected for a solo DIY project; a single checkout keeps specs, code, and migrations together.

### Domain model (project-scoped, multi-floor)
```
Project 1---* Floor(id, name, sortOrder)
Floor   1---* Room(id, name, xMm, yMm, widthMm, depthMm)
Room    1---* RoomObject(id, type, xMm, yMm, widthMm, depthMm)   // position relative to room
Floor   1---* Connection(id, fromRoomId, toRoomId, type)         // same floor only
Project 1---* Task(id, title, status, phase?, room?)
Task    1---* Variant(id, name, unitPrice, quantityMode, manualQuantity?)
Project 1---* Phase(order, title, guidance)                      // seeded reference data
Project 1---1 reservePercent
```
- A room's gross `area = widthMm * depthMm`; `usableArea = grossArea - sum(object footprints)`. Both are derived, not stored.
- A task's `ROOM_AREA` quantity uses the linked room's **usable** area, so objects (chimneys, walls) reduce cost-driving quantities.
- A task's cost = active variant quantity x unit price.

### Level B interaction: grid + snap, drawn with SVG
Rooms and objects are axis-aligned rectangles moved and resized by dragging on a grid, with snapping, plus numeric fields for exact values. Rendering uses SVG in Angular.
- Alternative: HTML canvas. Rejected for MVP; SVG gives simpler hit-testing, accessible elements, and easy labels for this element count. Canvas can replace it later if plans grow large.
- Alternative: Level A (numeric only). Rejected per user choice; drag/resize is the requested "easily adjustable" feel.

### Geometry stored as integer millimetres
Positions and sizes are stored as integer millimetres; the grid is 50 mm and the UI displays metres. Areas are derived in m².
- Alternative: floating-point metres. Rejected because snapping and repeated drag/resize invite rounding drift; integers make the grid exact.

### Objects belong to a room and move with it
An object's position is relative to its room's origin, so moving or resizing a room carries its objects.
- Alternative: floor-absolute objects. Rejected for MVP; it complicates moving rooms and connection of ownership. Objects that span two rooms (a shared wall) are modeled as a thin object inside one room until floor-level objects exist.

### Connections are room-to-room links
A connection stores two room references and a type (door, passage, opening); it renders as a labeled link between the two rooms. It does not store a wall position.
- Alternative: store a position along the shared wall. Deferred; it is cosmetic for v1 and can be added without changing behavior the specs rely on.

### Overlaps are warned, not blocked
Rooms may overlap; the backend/UI detects axis-aligned rectangle intersections and warns.
- Alternative: hard-block overlap. Rejected; users often place rooms before finishing walls, and blocking is frustrating.

### Costs and areas are derived, never persisted
Room areas, usable areas, task costs, and project totals are computed on request from stored inputs.
- Alternative: snapshot derived values per save. Rejected; stale derived rows are a common bug source and the data set is small.

### Variants belong to tasks; exactly one is active
Each task owns one or more variants; exactly one is marked active and used in totals.
- Alternative: model variants as separate tasks. Rejected; it would duplicate status and guide placement and break "compare options for this task".

### Money as minor units; BigDecimal in Java
Monetary values are stored and handled as integer minor units (cents) with `BigDecimal` in Java; rounding happens once at display/sum boundaries.

### Backend owns validation
The backend enforces invariants (positive geometry, valid enums, exactly one active variant, connection endpoints on the same floor) and returns structured errors. The Angular UI mirrors checks for fast feedback only.

### Frontend: Angular standalone components + signals
State is held in feature services using signals; no global state library for MVP.
- Alternative: NgRx. Rejected as overkill for this scope.

### PostgreSQL with Flyway migrations
Schema is versioned with Flyway; JPA/Hibernate maps entities; guide phases are seeded by a migration.

## Risks / Trade-offs

- [Rectangles cannot express L-shaped or curved rooms] -> Acceptable for v1; document the limitation and add polygons in a later change.
- [Allowing overlapping rooms can confuse area totals] -> Warn clearly on overlap; per-room areas and totals remain computed from geometry.
- [Room-relative objects cannot span two rooms cleanly] -> Model shared walls as thin objects inside one room; add floor-level objects later if needed.
- [SVG performance with very large plans] -> Fine for typical homes; move to canvas if a plan exceeds hundreds of elements.
- [Drag/snap is awkward on touch or tiny screens] -> Provide numeric fields as an exact fallback for every geometry value.
- [Generic guide could imply unsafe structural advice] -> Keep phase guidance generic and process-oriented; add explicit "consult a professional" notes for structural, electrical, gas, water, and hazard work.
- [Single-user assumption may constrain growth] -> Model data as project-scoped now so multi-user can be layered on later.

## Migration Plan

Greenfield: no data migration. Flyway creates the schema and seeds guide phases on first start. Rollback in development = drop and recreate the schema.

## Open Questions

- Authentication and sharing model (single user vs. households) - deferrable; does not change the current specs or task breakdown.
- Whether unit prices are global or project-scoped - started project-scoped; can be promoted later without changing behavior.
- Whether connections should store an exact wall position - deferrable; a room-to-room link satisfies the current specs.
- Whether to support floor-level objects that span rooms - deferrable; room-relative objects cover v1.
- UI localization beyond German - deferrable; domain terms are German, UI language can be decided at build time.
