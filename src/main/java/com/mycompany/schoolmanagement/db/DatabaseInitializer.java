package com.mycompany.schoolmanagement.db;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Creates the database and tables on startup if they do not exist yet, so nobody has to run
 * sql/schema.sql by hand. Every statement is CREATE ... IF NOT EXISTS, so it is safe to run on
 * every launch and never touches existing data. (sql/schema.sql holds the same definitions.)
 */
public final class DatabaseInitializer {
    private DatabaseInitializer() { }

    private static final String[] TABLES = {
        "CREATE TABLE IF NOT EXISTS users ("
            + "username VARCHAR(50) NOT NULL PRIMARY KEY, "
            + "full_name VARCHAR(100) NOT NULL, "
            + "salt VARCHAR(40) NOT NULL, "
            + "password_hash CHAR(64) NOT NULL)",

        "CREATE TABLE IF NOT EXISTS students ("
            + "id VARCHAR(20) NOT NULL PRIMARY KEY, "
            + "name VARCHAR(100) NOT NULL)",

        "CREATE TABLE IF NOT EXISTS courses ("
            + "course_id VARCHAR(20) NOT NULL PRIMARY KEY, "
            + "course_name VARCHAR(100) NOT NULL)",

        "CREATE TABLE IF NOT EXISTS enrollments ("
            + "student_id VARCHAR(20) NOT NULL, "
            + "course_id VARCHAR(20) NOT NULL, "
            + "PRIMARY KEY (student_id, course_id), "
            + "FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE, "
            + "FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE)",

        "CREATE TABLE IF NOT EXISTS grades ("
            + "student_id VARCHAR(20) NOT NULL, "
            + "course_id VARCHAR(20) NOT NULL, "
            + "score DOUBLE NOT NULL, "
            + "PRIMARY KEY (student_id, course_id), "
            + "FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE, "
            + "FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE, "
            + "CHECK (score >= 0 AND score <= 100))",

        "CREATE TABLE IF NOT EXISTS attendance ("
            + "student_id VARCHAR(20) NOT NULL, "
            + "course_id VARCHAR(20) NOT NULL, "
            + "att_date DATE NOT NULL, "
            + "status ENUM('PRESENT','LATE','ABSENT') NOT NULL, "
            + "PRIMARY KEY (student_id, course_id, att_date), "
            + "FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE, "
            + "FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE)"
    };

    /** @throws SQLException if MySQL is unreachable, the login is wrong, or the user may not create databases */
    public static void ensureSchema() throws SQLException {
        String db = DBConnection.databaseName();          // already validated: letters, digits, underscore
        try (Connection server = DBConnection.getServer(); Statement st = server.createStatement()) {
            st.execute("CREATE DATABASE IF NOT EXISTS `" + db + "` CHARACTER SET utf8mb4");
        }
        try (Connection c = DBConnection.get(); Statement st = c.createStatement()) {
            for (String sql : TABLES) st.execute(sql);
        }
    }
}
