import java.sql.*;
import java.nio.file.*;
import java.io.IOException;

public class DatabaseSetup {
    private static final String DB_NAME = "final_db";
    private static final String DRIVER = "org.sqlite.JDBC";

    public static void main(String[] args) {
        try {
            // Load SQLite driver
            Class.forName(DRIVER);

            // Get the directory where the application is running
            String appDir = System.getProperty("user.dir");
            Path dbPath = Paths.get(appDir, DB_NAME);
            String dbUrl = "jdbc:sqlite:" + dbPath.toString();

            System.out.println("Creating database at: " + dbPath.toString());

            // Create database connection (this will create the database file if it doesn't exist)
            Connection conn = DriverManager.getConnection(dbUrl);

            // Read and execute the SQL setup script
            String sqlScript = new String(Files.readAllBytes(Paths.get("database_setup_sqlite.sql")));

            // Split the script into individual statements
            String[] statements = sqlScript.split(";");

            Statement stmt = conn.createStatement();

            for (String statement : statements) {
                statement = statement.trim();
                if (!statement.isEmpty() && !statement.startsWith("--")) {
                    try {
                        stmt.execute(statement);
                        System.out.println("Executed: " + statement.substring(0, Math.min(50, statement.length())) + "...");
                    } catch (SQLException e) {
                        // Ignore errors for INSERT OR IGNORE statements
                        if (!statement.toUpperCase().contains("INSERT OR IGNORE")) {
                            System.err.println("Error executing: " + statement);
                            e.printStackTrace();
                        }
                    }
                }
            }

            stmt.close();
            conn.close();

            System.out.println("Database setup completed successfully!");
            System.out.println("Database file: axis_database.db");

        } catch (Exception e) {
            System.err.println("Database setup failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}