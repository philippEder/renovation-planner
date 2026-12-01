# Spec Delta

## Purpose

Lets a DIY renovator estimate task and project costs from quantities and editable unit prices, compare alternative variants, and see a project total including a reserve.

## ADDED Requirements

### Requirement: Compute task cost from quantity and unit price
The system SHALL compute a task's cost as its quantity multiplied by its unit price (for example, area in m² multiplied by price per m²).

#### Scenario: Calculate a task cost
- **WHEN** a task has quantity 7.2 m² and unit price 45 EUR/m²
- **THEN** the task cost is shown as 324 EUR

### Requirement: Support multiple variants per task
The system SHALL let a task have one or more variants, each with its own unit price and quantity basis, and SHALL compute a separate cost for each variant.

#### Scenario: Compare variants of a floor task
- **WHEN** a floor task has variant "Fliesen" at 45 EUR/m² and variant "Vinyl" at 25 EUR/m² for 7.2 m²
- **THEN** the variants are shown priced at 324 EUR and 180 EUR respectively

### Requirement: Choose one active variant per task
The system SHALL let the user select exactly one active variant per task and SHALL use the active variant's cost when calculating project totals.

#### Scenario: Activate a variant
- **WHEN** the user selects "Vinyl" as the active variant
- **THEN** the project total uses 180 EUR for that task

### Requirement: Derive quantity from a room area
The system SHALL let a task's quantity be linked to a room's floor area so its cost follows the room's dimensions.

#### Scenario: Link task to a room
- **WHEN** a task's quantity is linked to room "Bad" with an area of 7.2 m²
- **THEN** the task uses 7.2 m² as its quantity

### Requirement: Recalculate on input changes
The system SHALL recompute task costs and project totals whenever a quantity, unit price, or active variant changes.

#### Scenario: Change a quantity
- **WHEN** the user changes a task's quantity from 7.2 m² to 8.0 m²
- **THEN** the task cost and the project total update automatically

### Requirement: Project total with reserve
The system SHALL show a project total equal to the sum of active-variant task costs plus a user-set reserve percentage.

#### Scenario: Add a reserve
- **WHEN** active task costs sum to 1000 EUR and the reserve is set to 10%
- **THEN** the project total is shown as 1100 EUR

### Requirement: Edit and reuse unit prices
The system SHALL let the user edit unit prices and store them for reuse in cost calculations.

#### Scenario: Update a unit price
- **WHEN** the user changes the unit price for "Fliesen" to 50 EUR/m²
- **THEN** tasks using that unit price are recalculated with 50 EUR/m²
