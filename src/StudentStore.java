/**
 * StudentStore.java
 * ---------------------------------------------------------------------------
 * Thread-safe in-memory storage for student records.
 * The server uses one shared StudentStore; multiple client threads
 * can call add/get/list at the same time without corruption.
 * ---------------------------------------------------------------------------
 * Distributed Systems CA - Option B: Client-Server Student Information System
 */

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class StudentStore {

    /** Map: studentId -> StudentRecord. ConcurrentHashMap is thread-safe. */
    private final Map<String, StudentRecord> records = new ConcurrentHashMap<>();

    /**
     * Add a student. If the id already exists, returns false (no overwrite).
     * @return true if added, false if studentId already exists
     */
    public boolean add(StudentRecord record) {
        return records.putIfAbsent(record.getStudentId(), record) == null;
    }

    /**
     * Get a student by id.
     * @return the record, or null if not found
     */
    public StudentRecord get(String studentId) {
        return records.get(studentId);
    }

    /**
     * Return a copy of all student records (order not guaranteed).
     */
    public List<StudentRecord> listAll() {
        return new ArrayList<>(records.values());
    }
}
