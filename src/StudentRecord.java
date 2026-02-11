/**
 * StudentRecord.java
 * ---------------------------------------------------------------------------
 * A simple data class that holds one student's information.
 * Used by both server (to store) and in messages (to display).
 * ---------------------------------------------------------------------------
 * Distributed Systems CA - Option B: Client-Server Student Information System
 */

public class StudentRecord {

    private final String studentId;   // e.g. "2023"
    private final String department;  // e.g. "CS"
    private final String name;        // e.g. "Lionel"

    public StudentRecord(String studentId, String department, String name) {
        this.studentId = studentId;
        this.department = department;
        this.name = name;
    }

    public String getStudentId() { return studentId; }
    public String getDepartment() { return department; }
    public String getName() { return name; }

    /** One-line format for LIST and GET responses (e.g. "2023 | CS | Lionel") */
    @Override
    public String toString() {
        return studentId + " | " + department + " | " + name;
    }
}
