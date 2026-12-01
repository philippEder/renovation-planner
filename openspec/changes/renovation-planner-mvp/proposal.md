# Proposal

## Why

DIY renovators plan renovations in scattered spreadsheets, notes, and guesswork: room sizes, material choices, prices, and the order of work are never in one place, and it is hard to see how changing one material affects the total cost. This app gives a single, structured place to plan a renovation from first floor plan to final to-do, so a DIY renovator can make cost-aware decisions as they go.

## What Changes

- Introduce a general web app for DIY renovators (not tied to a specific house).
- **Floor plan**: lay out multiple floors; place rooms on a grid and move/resize them by dragging; add non-usable objects (chimneys, small walls) that reduce usable area; connect rooms (doors, passages, openings); see gross and usable areas per floor and for the project.
- **Cost estimation**: calculate costs from quantities (e.g. room area) multiplied by editable unit prices, rolled up per task and across the project, with a reserve.
- **Variations**: a task can have several variants (e.g. different floor materials); each variant has its own price basis, and the app recomputes and compares the task price per variant so the user can pick one.
- **To-do tracking**: tasks with status (open / doing / done) and a clear "what's next".
- **Renovation guide**: a generic, phase-based process (Bestandsaufnahme -> Planung -> Rückbau -> Rohbau/Gebäudehülle -> Haustechnik -> Trockenbau/Putz -> Estrich/Böden -> Oberflächen -> Einbauten -> Abnahme) that tells the user what to do in each phase and creates the corresponding tasks.

## Capabilities

### New Capabilities

- `floor-plan`: Lay out ordered floors; add, move, and resize rooms on a grid; add objects inside rooms that reduce usable area; connect rooms; compute gross and usable areas per floor and across the project.
- `cost-estimation`: Compute task and project costs from quantities and editable unit prices, including multiple variants per task and a project reserve.
- `task-tracking`: Manage renovation tasks with status and identify the next task to work on.
- `renovation-guide`: Guide the user through generic renovation phases in a sensible order and generate the tasks for each phase.

### Modified Capabilities

<!-- None: greenfield project, no existing specs. -->

## Impact

- New Angular frontend, Spring Boot backend, and PostgreSQL database (greenfield).
- New REST API for floors, rooms, room objects, connections, tasks, variants, unit prices, and guide phases.
- Interactive SVG floor editor in the Angular frontend (drag/resize on a grid).
- No existing code or data to migrate.
