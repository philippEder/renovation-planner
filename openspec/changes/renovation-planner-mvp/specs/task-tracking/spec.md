# Spec Delta

## Purpose

Lets a DIY renovator keep a list of renovation tasks with their status and see what to work on next.

## ADDED Requirements

### Requirement: Create tasks
The system SHALL let the user create a task with a title and an initial status.

#### Scenario: Add a task
- **WHEN** the user adds a task titled "Wände streichen"
- **THEN** it appears in the task list with status open

### Requirement: Track task status
The system SHALL support the statuses open, doing, and done for every task and SHALL let the user change a task's status.

#### Scenario: Start a task
- **WHEN** the user sets a task's status to doing
- **THEN** the task is shown as doing

#### Scenario: Reopen a task
- **WHEN** the user changes a done task back to open
- **THEN** the task is shown as open

### Requirement: Filter tasks by status
The system SHALL let the user filter the task list by status.

#### Scenario: Filter for open tasks
- **WHEN** the user filters the list by open status
- **THEN** only open tasks are shown

### Requirement: Show the next open task
The system SHALL highlight the first open task in the task list order as the next task to work on.

#### Scenario: Next task is highlighted
- **WHEN** the task list contains open tasks
- **THEN** the first open task is highlighted as the next task

### Requirement: Show task progress
The system SHALL show progress as the number of done tasks out of the total number of tasks.

#### Scenario: Progress summary
- **WHEN** 3 of 10 tasks are done
- **THEN** progress is shown as 3 of 10 done
