# Student Record Management System (SRMS)

A command-line application for managing students, courses, and grades with full CRUD operations backed by a persistent SQLite database.

## Tech Stack

| Layer      | Technology              |
|------------|-------------------------|
| Language   | Java 17                 |
| Database   | SQLite (via JDBC)       |
| Driver     | `org.xerial:sqlite-jdbc` 3.45.1.0 |
| Build tool | Maven 3.x               |

## Prerequisites

- Java 17 or later
- Maven 3.6 or later

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/prathambiyani/Student-Record-Management-System.git
cd Student-Record-Management-System
```

### 2. Build

```bash
mvn package
```

This produces a self-contained fat JAR at `target/srms-jar-with-dependencies.jar`.

### 3. Run

```bash
java -jar target/srms-jar-with-dependencies.jar
```

The SQLite database file `srms.db` is created automatically in the current working directory on first launch.

## Project Structure

```
src/main/java/com/srms/
├── Main.java                   # Entry point
├── db/
│   └── DatabaseManager.java    # Singleton connection + schema initialisation
├── model/
│   ├── Student.java
│   ├── Course.java
│   └── Grade.java
├── dao/
│   ├── StudentDAO.java         # CRUD + name search
│   ├── CourseDAO.java          # CRUD + code lookup
│   └── GradeDAO.java           # CRUD + GPA calculation
└── ui/
    └── ConsoleMenu.java        # Interactive console menus
```

## Database Schema

```sql
students (id, name, email, dob, major)
courses  (id, code, name, credits)
grades   (id, student_id, course_id, grade, semester)
```

- `email` and `code` are unique.
- `(student_id, course_id, semester)` is unique — one grade per student per course per semester.
- Deleting a student or course cascades to their grades.
- Foreign key enforcement is enabled via `PRAGMA foreign_keys = ON`.

## Features

### Students
| Operation | Description |
|-----------|-------------|
| List all  | Tabular view of every student |
| Find by ID | Look up a single student |
| Search by name | Case-insensitive partial match |
| Add | Name, email (unique), date of birth, major |
| Update | Edit any field; blank input keeps the current value |
| Delete | Cascades to all grades for that student |

### Courses
| Operation | Description |
|-----------|-------------|
| List all  | Tabular view of every course |
| Find by ID | Look up a single course |
| Find by code | Exact match on course code |
| Add | Code (unique), name, credit hours |
| Update | Edit any field; blank input keeps the current value |
| Delete | Cascades to all grades for that course |

### Grades
| Operation | Description |
|-----------|-------------|
| List all  | Joined view showing student name and course details |
| By student | All grades for a given student ID |
| By course  | All grades for a given course ID |
| Add | Assign a letter grade to a student/course/semester |
| Update | Change grade or semester |
| Delete | Remove a single grade record |
| GPA calculator | Weighted average on the 4.0 scale |

### GPA Scale

| Grade | Points | Grade | Points |
|-------|--------|-------|--------|
| A+ / A | 4.0  | C+    | 2.3    |
| A-     | 3.7  | C     | 2.0    |
| B+     | 3.3  | C-    | 1.7    |
| B      | 3.0  | D+    | 1.3    |
| B-     | 2.7  | D     | 1.0    |
|        |      | F     | 0.0    |

## Usage Walkthrough

```
╔══════════════════════════════════════════════════════════╗
║       Student Record Management System (SRMS)            ║
╚══════════════════════════════════════════════════════════╝

  MAIN MENU
  1. Students
  2. Courses
  3. Grades
  0. Exit
```

Navigate sub-menus with numeric input. When updating a record, press **Enter** without typing to keep the existing value.

## License

MIT
