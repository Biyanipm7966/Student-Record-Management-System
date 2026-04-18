package com.srms.ui;

import com.srms.dao.CourseDAO;
import com.srms.dao.GradeDAO;
import com.srms.dao.StudentDAO;
import com.srms.model.Course;
import com.srms.model.Grade;
import com.srms.model.Student;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class ConsoleMenu {

    private final Scanner scanner = new Scanner(System.in);
    private final StudentDAO studentDAO = new StudentDAO();
    private final CourseDAO  courseDAO  = new CourseDAO();
    private final GradeDAO   gradeDAO   = new GradeDAO();

    private static final String DIVIDER = "─".repeat(60);

    public void run() {
        System.out.println("\n╔══════════════════════════════════════════════════════════╗");
        System.out.println("║       Student Record Management System (SRMS)            ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Select: ");
            System.out.println();
            switch (choice) {
                case 1 -> studentMenu();
                case 2 -> courseMenu();
                case 3 -> gradeMenu();
                case 0 -> running = false;
                default -> System.out.println("Invalid choice.");
            }
        }
        System.out.println("Goodbye!");
    }

    // ─── Main menu ───────────────────────────────────────────────

    private void printMainMenu() {
        System.out.println("\n" + DIVIDER);
        System.out.println("  MAIN MENU");
        System.out.println(DIVIDER);
        System.out.println("  1. Students");
        System.out.println("  2. Courses");
        System.out.println("  3. Grades");
        System.out.println("  0. Exit");
        System.out.println(DIVIDER);
    }

    // ─── Student menu ─────────────────────────────────────────────

    private void studentMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n" + DIVIDER);
            System.out.println("  STUDENTS");
            System.out.println(DIVIDER);
            System.out.println("  1. List all students");
            System.out.println("  2. Find student by ID");
            System.out.println("  3. Search students by name");
            System.out.println("  4. Add student");
            System.out.println("  5. Update student");
            System.out.println("  6. Delete student");
            System.out.println("  0. Back");
            System.out.println(DIVIDER);
            switch (readInt("Select: ")) {
                case 1 -> listStudents();
                case 2 -> findStudentById();
                case 3 -> searchStudentsByName();
                case 4 -> addStudent();
                case 5 -> updateStudent();
                case 6 -> deleteStudent();
                case 0 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void listStudents() {
        try {
            List<Student> students = studentDAO.findAll();
            if (students.isEmpty()) { System.out.println("No students found."); return; }
            System.out.printf("%n%-4s %-25s %-30s %-12s %-20s%n", "ID", "Name", "Email", "DOB", "Major");
            System.out.println(DIVIDER);
            for (Student s : students) {
                System.out.printf("%-4d %-25s %-30s %-12s %-20s%n",
                        s.getId(), s.getName(), s.getEmail(), nvl(s.getDateOfBirth()), nvl(s.getMajor()));
            }
        } catch (SQLException e) { err(e); }
    }

    private void findStudentById() {
        int id = readInt("Enter student ID: ");
        try {
            Optional<Student> opt = studentDAO.findById(id);
            if (opt.isPresent()) printStudent(opt.get());
            else System.out.println("Student not found.");
        } catch (SQLException e) { err(e); }
    }

    private void searchStudentsByName() {
        String name = readString("Enter name to search: ");
        try {
            List<Student> students = studentDAO.findByName(name);
            if (students.isEmpty()) { System.out.println("No students found."); return; }
            students.forEach(this::printStudent);
        } catch (SQLException e) { err(e); }
    }

    private void addStudent() {
        System.out.println("\n-- Add Student --");
        String name  = readString("Name: ");
        String email = readString("Email: ");
        String dob   = readString("Date of birth (YYYY-MM-DD, optional): ");
        String major = readString("Major (optional): ");
        try {
            Student s = studentDAO.create(new Student(name, email, blank(dob), blank(major)));
            System.out.println("Student added with ID " + s.getId());
        } catch (SQLException e) { err(e); }
    }

    private void updateStudent() {
        int id = readInt("Enter student ID to update: ");
        try {
            Optional<Student> opt = studentDAO.findById(id);
            if (opt.isEmpty()) { System.out.println("Student not found."); return; }
            Student s = opt.get();
            System.out.println("Leave blank to keep current value.");
            String name  = readString("Name  [" + s.getName()          + "]: ");
            String email = readString("Email [" + s.getEmail()         + "]: ");
            String dob   = readString("DOB   [" + nvl(s.getDateOfBirth()) + "]: ");
            String major = readString("Major [" + nvl(s.getMajor())    + "]: ");
            if (!name.isBlank())  s.setName(name);
            if (!email.isBlank()) s.setEmail(email);
            if (!dob.isBlank())   s.setDateOfBirth(dob);
            if (!major.isBlank()) s.setMajor(major);
            System.out.println(studentDAO.update(s) ? "Student updated." : "Update failed.");
        } catch (SQLException e) { err(e); }
    }

    private void deleteStudent() {
        int id = readInt("Enter student ID to delete: ");
        String confirm = readString("This will also delete all grades for this student. Confirm? (yes/no): ");
        if (!confirm.equalsIgnoreCase("yes")) { System.out.println("Cancelled."); return; }
        try {
            System.out.println(studentDAO.delete(id) ? "Student deleted." : "Student not found.");
        } catch (SQLException e) { err(e); }
    }

    private void printStudent(Student s) {
        System.out.printf("%n  ID    : %d%n  Name  : %s%n  Email : %s%n  DOB   : %s%n  Major : %s%n",
                s.getId(), s.getName(), s.getEmail(), nvl(s.getDateOfBirth()), nvl(s.getMajor()));
    }

    // ─── Course menu ──────────────────────────────────────────────

    private void courseMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n" + DIVIDER);
            System.out.println("  COURSES");
            System.out.println(DIVIDER);
            System.out.println("  1. List all courses");
            System.out.println("  2. Find course by ID");
            System.out.println("  3. Find course by code");
            System.out.println("  4. Add course");
            System.out.println("  5. Update course");
            System.out.println("  6. Delete course");
            System.out.println("  0. Back");
            System.out.println(DIVIDER);
            switch (readInt("Select: ")) {
                case 1 -> listCourses();
                case 2 -> findCourseById();
                case 3 -> findCourseByCode();
                case 4 -> addCourse();
                case 5 -> updateCourse();
                case 6 -> deleteCourse();
                case 0 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void listCourses() {
        try {
            List<Course> courses = courseDAO.findAll();
            if (courses.isEmpty()) { System.out.println("No courses found."); return; }
            System.out.printf("%n%-4s %-10s %-35s %-7s%n", "ID", "Code", "Name", "Credits");
            System.out.println(DIVIDER);
            for (Course c : courses) {
                System.out.printf("%-4d %-10s %-35s %-7d%n", c.getId(), c.getCode(), c.getName(), c.getCredits());
            }
        } catch (SQLException e) { err(e); }
    }

    private void findCourseById() {
        int id = readInt("Enter course ID: ");
        try {
            Optional<Course> opt = courseDAO.findById(id);
            if (opt.isPresent()) printCourse(opt.get());
            else System.out.println("Course not found.");
        } catch (SQLException e) { err(e); }
    }

    private void findCourseByCode() {
        String code = readString("Enter course code: ");
        try {
            Optional<Course> opt = courseDAO.findByCode(code.toUpperCase());
            if (opt.isPresent()) printCourse(opt.get());
            else System.out.println("Course not found.");
        } catch (SQLException e) { err(e); }
    }

    private void addCourse() {
        System.out.println("\n-- Add Course --");
        String code = readString("Code (e.g. CS101): ");
        String name = readString("Name: ");
        int credits = readInt("Credits: ");
        try {
            Course c = courseDAO.create(new Course(code.toUpperCase(), name, credits));
            System.out.println("Course added with ID " + c.getId());
        } catch (SQLException e) { err(e); }
    }

    private void updateCourse() {
        int id = readInt("Enter course ID to update: ");
        try {
            Optional<Course> opt = courseDAO.findById(id);
            if (opt.isEmpty()) { System.out.println("Course not found."); return; }
            Course c = opt.get();
            System.out.println("Leave blank to keep current value.");
            String code = readString("Code    [" + c.getCode()    + "]: ");
            String name = readString("Name    [" + c.getName()    + "]: ");
            String cred = readString("Credits [" + c.getCredits() + "]: ");
            if (!code.isBlank()) c.setCode(code.toUpperCase());
            if (!name.isBlank()) c.setName(name);
            if (!cred.isBlank()) {
                try { c.setCredits(Integer.parseInt(cred.trim())); }
                catch (NumberFormatException ex) { System.out.println("Invalid credits — skipped."); }
            }
            System.out.println(courseDAO.update(c) ? "Course updated." : "Update failed.");
        } catch (SQLException e) { err(e); }
    }

    private void deleteCourse() {
        int id = readInt("Enter course ID to delete: ");
        String confirm = readString("This will also delete all grades for this course. Confirm? (yes/no): ");
        if (!confirm.equalsIgnoreCase("yes")) { System.out.println("Cancelled."); return; }
        try {
            System.out.println(courseDAO.delete(id) ? "Course deleted." : "Course not found.");
        } catch (SQLException e) { err(e); }
    }

    private void printCourse(Course c) {
        System.out.printf("%n  ID      : %d%n  Code    : %s%n  Name    : %s%n  Credits : %d%n",
                c.getId(), c.getCode(), c.getName(), c.getCredits());
    }

    // ─── Grade menu ───────────────────────────────────────────────

    private void gradeMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n" + DIVIDER);
            System.out.println("  GRADES");
            System.out.println(DIVIDER);
            System.out.println("  1. List all grades");
            System.out.println("  2. Grades for a student");
            System.out.println("  3. Grades for a course");
            System.out.println("  4. Add grade");
            System.out.println("  5. Update grade");
            System.out.println("  6. Delete grade");
            System.out.println("  7. Calculate GPA for a student");
            System.out.println("  0. Back");
            System.out.println(DIVIDER);
            switch (readInt("Select: ")) {
                case 1 -> listGrades();
                case 2 -> gradesByStudent();
                case 3 -> gradesByCourse();
                case 4 -> addGrade();
                case 5 -> updateGrade();
                case 6 -> deleteGrade();
                case 7 -> showGPA();
                case 0 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void listGrades() {
        try {
            List<Grade> grades = gradeDAO.findAll();
            if (grades.isEmpty()) { System.out.println("No grades found."); return; }
            printGradeTable(grades);
        } catch (SQLException e) { err(e); }
    }

    private void gradesByStudent() {
        int id = readInt("Enter student ID: ");
        try {
            List<Grade> grades = gradeDAO.findByStudent(id);
            if (grades.isEmpty()) { System.out.println("No grades found for this student."); return; }
            printGradeTable(grades);
        } catch (SQLException e) { err(e); }
    }

    private void gradesByCourse() {
        int id = readInt("Enter course ID: ");
        try {
            List<Grade> grades = gradeDAO.findByCourse(id);
            if (grades.isEmpty()) { System.out.println("No grades found for this course."); return; }
            printGradeTable(grades);
        } catch (SQLException e) { err(e); }
    }

    private void addGrade() {
        System.out.println("\n-- Add Grade --");
        int studentId = readInt("Student ID: ");
        int courseId  = readInt("Course ID: ");
        String grade  = readString("Grade (A, A-, B+, B, B-, C+, C, C-, D+, D, F): ");
        String sem    = readString("Semester (e.g. Fall-2025): ");
        try {
            Grade g = gradeDAO.create(new Grade(studentId, courseId, grade.toUpperCase(), sem));
            System.out.println("Grade added with ID " + g.getId());
        } catch (SQLException e) { err(e); }
    }

    private void updateGrade() {
        int id = readInt("Enter grade ID to update: ");
        try {
            Optional<Grade> opt = gradeDAO.findById(id);
            if (opt.isEmpty()) { System.out.println("Grade not found."); return; }
            Grade g = opt.get();
            System.out.println("Leave blank to keep current value.");
            String grade = readString("Grade    [" + g.getGrade()    + "]: ");
            String sem   = readString("Semester [" + g.getSemester() + "]: ");
            if (!grade.isBlank()) g.setGrade(grade.toUpperCase());
            if (!sem.isBlank())   g.setSemester(sem);
            System.out.println(gradeDAO.update(g) ? "Grade updated." : "Update failed.");
        } catch (SQLException e) { err(e); }
    }

    private void deleteGrade() {
        int id = readInt("Enter grade ID to delete: ");
        try {
            System.out.println(gradeDAO.delete(id) ? "Grade deleted." : "Grade not found.");
        } catch (SQLException e) { err(e); }
    }

    private void showGPA() {
        int id = readInt("Enter student ID: ");
        try {
            Optional<Student> opt = studentDAO.findById(id);
            if (opt.isEmpty()) { System.out.println("Student not found."); return; }
            double gpa = gradeDAO.calculateGPA(id);
            System.out.printf("GPA for %s: %.2f%n", opt.get().getName(), gpa);
        } catch (SQLException e) { err(e); }
    }

    private void printGradeTable(List<Grade> grades) {
        System.out.printf("%n%-4s %-25s %-10s %-30s %-6s %-12s%n",
                "ID", "Student", "Code", "Course", "Grade", "Semester");
        System.out.println(DIVIDER);
        for (Grade g : grades) {
            System.out.printf("%-4d %-25s %-10s %-30s %-6s %-12s%n",
                    g.getId(), g.getStudentName(), g.getCourseCode(),
                    g.getCourseName(), g.getGrade(), g.getSemester());
        }
    }

    // ─── Input helpers ────────────────────────────────────────────

    private String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try { return Integer.parseInt(line); }
            catch (NumberFormatException e) { System.out.println("Please enter a valid number."); }
        }
    }

    private String nvl(String s) { return s == null ? "-" : s; }
    private String blank(String s) { return (s == null || s.isBlank()) ? null : s; }
    private void err(SQLException e) { System.out.println("Error: " + e.getMessage()); }
}
