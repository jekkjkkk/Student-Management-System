package com.mycompany.schoolmanagement.db;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Opens JDBC connections using the settings in db.properties.
 * The file is looked for in two places: the project folder (next to pom.xml),
 * then src/main/resources (which NetBeans copies onto the classpath).
 */
public final class DBConnection {
    private static final Pattern URL_PATTERN = Pattern.compile("^(jdbc:mysql://[^/?]+)/([^?]*)(\\?.*)?$");
    private static final Pattern DB_NAME = Pattern.compile("[A-Za-z0-9_]+");

    private static Properties props;

    private DBConnection() { }

    /** Connection to the school database. */
    public static synchronized Connection get() throws SQLException {
        Properties p = props();
        return DriverManager.getConnection(p.getProperty("db.url"),
                p.getProperty("db.user"), p.getProperty("db.password", ""));
    }

    /** Connection to the MySQL server itself (no database selected), used to create the database. */
    public static synchronized Connection getServer() throws SQLException {
        Properties p = props();
        String[] parts = split(p.getProperty("db.url"));
        return DriverManager.getConnection(parts[0] + "/" + parts[2],
                p.getProperty("db.user"), p.getProperty("db.password", ""));
    }

    /** The database name taken from db.url, e.g. "school_db". */
    public static synchronized String databaseName() throws SQLException {
        return split(props().getProperty("db.url"))[1];
    }

    /** Splits a URL into {server part, database name, query string including '?' or ""}. */
    static String[] split(String url) throws SQLException {
        Matcher m = url == null ? null : URL_PATTERN.matcher(url.trim());
        if (m == null || !m.matches() || !DB_NAME.matcher(m.group(2)).matches()) {
            throw new SQLException("db.url must look like jdbc:mysql://localhost:3306/school_db?... "
                    + "(letters, digits and underscores in the database name).");
        }
        return new String[]{m.group(1), m.group(2), m.group(3) == null ? "" : m.group(3)};
    }

    private static Properties props() throws SQLException {
        if (props == null) props = load();
        return props;
    }

    private static Properties load() throws SQLException {
        Properties p = new Properties();
        try (InputStream in = open()) {
            if (in == null) {
                throw new SQLException("Cannot find db.properties. Put it next to pom.xml "
                        + "or in src/main/resources.");
            }
            p.load(in);
        } catch (IOException e) {
            throw new SQLException("Cannot read db.properties: " + e.getMessage(), e);
        }
        return p;
    }

    private static InputStream open() throws IOException {
        File file = new File("db.properties");
        if (file.isFile()) return new FileInputStream(file);
        return DBConnection.class.getClassLoader().getResourceAsStream("db.properties");
    }
}
