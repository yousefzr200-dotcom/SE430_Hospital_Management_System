package com.se430.hms.repository;

import com.se430.hms.database.Database;
import com.se430.hms.model.Department;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class DepartmentRepository {

    private final Database database;

    public DepartmentRepository(Database database) {
        this.database = database;
    }

    public Department insert(String name, String description) {
        long id = database.insert("INSERT INTO departments (name, description) VALUES (?, ?)",
                name, description);
        return new Department(id, name, description);
    }

    public void update(Department department) {
        database.update("UPDATE departments SET name = ?, description = ? WHERE id = ?",
                department.name(), department.description(), department.id());
    }

    public void delete(long id) {
        database.update("DELETE FROM departments WHERE id = ?", id);
    }

    public Optional<Department> findById(long id) {
        return database.queryOne("SELECT * FROM departments WHERE id = ?", DepartmentRepository::map, id);
    }

    public List<Department> findAll() {
        return database.query("SELECT * FROM departments ORDER BY name", DepartmentRepository::map);
    }

    public boolean nameExists(String name, long excludedId) {
        return database.queryNumber("SELECT COUNT(*) FROM departments WHERE name = ? AND id <> ?",
                name, excludedId) > 0;
    }

    public long countDoctors(long id) {
        return database.queryNumber("SELECT COUNT(*) FROM doctors WHERE department_id = ?", id);
    }

    private static Department map(ResultSet row) throws SQLException {
        return new Department(row.getLong("id"), row.getString("name"), row.getString("description"));
    }
}
