import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;

/**
 * Student: William Judd
 * Course: CSD420 Advanced Java Programming
 * Assignment: Module 9.2
 * Date: December 6, 2026
 *
 * Purpose: Verify MySQL connectivity and retrieve
 * sample address records using JDBC.
 *
 * Attribution: Database configuration and sample data
 * adapted from the instructor's Commands_Used.txt.
 * JDBC implementation prepared with ChatGPT assistance.
 */
public class DatabaseTest {

    private static final String URL =
            "jdbc:mysql://localhost:3306/databasedb";

    private static final String USER = "student1";

    public static void main(String[] args) {

        String password = System.getenv("DB_PASSWORD");

        if (password == null || password.isBlank()) {
            System.err.println(
                    "Set the DB_PASSWORD environment variable."
            );
            System.exit(1);
        }

        int exitCode = 0;

        try (Connection connection =
                     DriverManager.getConnection(
                             URL, USER, password)) {

            System.out.println(
                    "CSD420 Module 9.2 - MySQL Database Test"
            );

            System.out.println("Student: William Judd");
            System.out.println("Connection successful!");

            displayConnectionInfo(connection);
            displayAddresses(connection);

            System.out.println(
                    "Database test completed successfully."
            );

        } catch (SQLException exception) {

            System.err.println(
                    "Database test failed: "
                            + exception.getMessage()
            );

            System.err.println(
                    "SQL state: " + exception.getSQLState()
            );

            System.err.println(
                    "Error code: " + exception.getErrorCode()
            );

            exitCode = 1;

        } finally {

            // Shut down the MySQL background cleanup thread.
            AbandonedConnectionCleanupThread.checkedShutdown();
        }

        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    /**
     * Displays the authenticated database account
     * and selected database.
     */
    private static void displayConnectionInfo(
            Connection connection) throws SQLException {

        String sql = "SELECT CURRENT_USER() AS account, "
                   + "DATABASE() AS db_name";

        try (Statement statement =
                     connection.createStatement();

             ResultSet results =
                     statement.executeQuery(sql)) {

            if (results.next()) {

                System.out.println(
                        "Database: "
                                + results.getString("db_name")
                );

                System.out.println(
                        "Authenticated user: "
                                + results.getString("account")
                );
            }
        }
    }

    /**
     * Retrieves and displays the sample address records.
     */
    private static void displayAddresses(
            Connection connection) throws SQLException {

        String sql = "SELECT ID, LASTNAME, FIRSTNAME, "
                   + "STREET, CITY, STATE, ZIP "
                   + "FROM address33 ORDER BY ID";

        int count = 0;

        try (Statement statement =
                     connection.createStatement();

             ResultSet results =
                     statement.executeQuery(sql)) {

            System.out.println("\nAddress records:");

            while (results.next()) {

                System.out.printf(
                        "%d | %s, %s | %s | %s, %s %s%n",
                        results.getInt("ID"),
                        results.getString("LASTNAME"),
                        results.getString("FIRSTNAME"),
                        results.getString("STREET"),
                        results.getString("CITY"),
                        results.getString("STATE"),
                        results.getString("ZIP")
                );

                count++;
            }
        }

        System.out.println("\nRecords retrieved: " + count);

        if (count == 0) {
            throw new SQLException(
                    "No sample address records were found."
            );
        }
    }
}
