# Spec Delta

## Purpose

Guides a DIY renovator through a standard renovation process in a sensible phase order and turns each phase into actionable tasks.

## ADDED Requirements

### Requirement: Present standard phases in order
The system SHALL present these renovation phases in order: Bestandsaufnahme, Planung, Rückbau, Rohbau/Gebäudehülle, Haustechnik, Trockenbau/Putz, Estrich/Böden, Oberflächen, Einbauten, Abnahme.

#### Scenario: View the phase list
- **WHEN** the user opens the renovation guide
- **THEN** the phases are listed in the defined order

### Requirement: Explain each phase
The system SHALL show guidance describing the goal and typical work of each phase.

#### Scenario: Open a phase's guidance
- **WHEN** the user opens a phase
- **THEN** the guidance text for that phase is shown

### Requirement: Generate tasks from a phase
The system SHALL let the user generate tasks from a phase, and generated tasks SHALL appear in the task list with status open.

#### Scenario: Generate phase tasks
- **WHEN** the user generates tasks for the "Haustechnik" phase
- **THEN** the generated tasks appear in the task list with status open

### Requirement: Indicate the current phase
The system SHALL indicate the current phase as the earliest phase that still has open tasks and SHALL indicate the phase after it as next.

#### Scenario: Advance to the next phase
- **WHEN** all tasks of "Bestandsaufnahme" are done and "Planung" still has an open task
- **THEN** "Planung" is shown as the current phase

### Requirement: Warn on out-of-order work
The system SHALL warn the user when they start a task in a phase while an earlier phase still has open tasks.

#### Scenario: Starting later work too early
- **WHEN** the user starts a "Haustechnik" task while a "Rückbau" task is still open
- **THEN** the system shows a warning about the unfinished earlier phase
