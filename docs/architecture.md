# Architecture

The application uses a conventional layered design to keep the Swing interface,
business rules, and persistence code separate.

```text
Swing UI (ui)
    | calls
Services (service)  -- validates inputs and applies grading/business rules
    | depends on
DAO interfaces (dao) -- persistence contracts
    | implemented by
JDBC DAOs (dao) ------ DatabaseConfig (database) ------ MySQL 8
    |
Models (model) -- immutable records exchanged between layers
```

## Packages

- `model`: immutable records for students, subjects, marks, and dashboard data.
- `dao`: DAO interfaces and JDBC implementations. SQL values use
  `PreparedStatement`; each operation owns and closes its connection and
  statements with try-with-resources.
- `service`: validation, duplicate-USN checks, search/sort orchestration, and
  academic calculations.
- `database`: environment-based MySQL connection configuration.
- `ui`: Swing frame, dashboard, student management, and academic management
  screens.
- `exception`: user-facing validation, duplicate, and persistence exceptions.

## Grading formula

For each recorded subject mark, grade points are assigned as follows:

| Mark range | Grade points |
| --- | ---: |
| 90–100 | 10 |
| 80–89.99 | 9 |
| 70–79.99 | 8 |
| 60–69.99 | 7 |
| 50–59.99 | 6 |
| 40–49.99 | 5 |
| 0–39.99 | 0 |

CGPA is the arithmetic mean of the grade points for a student's recorded
subjects, rounded to two decimal places. Percentage is the arithmetic mean of
the student's marks, also rounded to two decimal places. Subjects are equally
weighted because the database does not model credits.

## Database relationships

- A student has zero or more marks.
- A subject has zero or more marks.
- A student can have at most one mark record per subject.
- Deleting a student cascades to their marks. Subjects referenced by marks
  cannot be deleted implicitly.

The DDL and constraints are maintained in [`database/schema.sql`](../database/schema.sql).
