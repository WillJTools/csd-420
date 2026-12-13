
/*
 * William Judd II
 * 12/13/2026
 * CSD-420 Module 10.2
 *
 * Description:
 * This program uses JavaFX and JDBC to display and update fan
 * information stored in a MySQL database. Users can retrieve
 * a fan record by ID and update the first name, last name,
 * and favorite team without creating or deleting tables.
 */

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class JuddStoreData extends Application {

    // Database connection settings provided in the assignment.
    private static final String URL =
            "jdbc:mysql://localhost:3306/databasedb";
    private static final String USER = "student1";
    private static final String PASSWORD = "pass";

    // Text fields used to display and edit fan information.
    private final TextField idField = new TextField();
    private final TextField firstNameField = new TextField();
    private final TextField lastNameField = new TextField();
    private final TextField teamField = new TextField();

    private final Label status = new Label();

    // Tracks the currently displayed record to prevent incorrect updates.
    private Integer displayedId;

    /**
     * Launches the JavaFX application.
     */
    public static void storeData() {
        launch(JuddStoreData.class);
    }

    /**
     * Main method calls storeData to start the program.
     */
    public static void main(String[] args) {
        storeData();
    }

    /**
     * Creates the graphical interface and handles button events.
     *
     * @param stage the main application window
     */
    @Override
    public void start(Stage stage) {

        // Configure the layout and spacing of the interface.
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(12);

        // Add labels and input fields for each database column.
        grid.addRow(0, new Label("ID:"), idField);
        grid.addRow(1, new Label("First Name:"), firstNameField);
        grid.addRow(2, new Label("Last Name:"), lastNameField);
        grid.addRow(3, new Label("Favorite Team:"), teamField);

        Button display = new Button("Display");
        Button update = new Button("Update");

        // Disable updates until a valid fan record is displayed.
        update.setOnAction(event -> updateRecord());
        update.setDisable(true);

        // Clear the previous record when the user enters a different ID.
        idField.textProperty().addListener(
                (obs, oldValue, newValue) -> {

            displayedId = null;
            update.setDisable(true);

            firstNameField.clear();
            lastNameField.clear();
            teamField.clear();
            status.setText("");
        });

        // Retrieve the requested record and enable updates if found.
        display.setOnAction(event -> {
            displayRecord();
            update.setDisable(displayedId == null);
        });

        // Position the buttons and status message below the input fields.
        grid.add(new HBox(10, display, update), 1, 4);
        status.setWrapText(true);
        grid.add(status, 0, 5, 2, 1);

        stage.setTitle("Fan Information");
        stage.setScene(new Scene(grid, 440, 290));
        stage.show();
    }

    /**
     * Retrieves an existing fan record using the ID entered
     * by the user and displays the results in the interface.
     */
    private void displayRecord() {

        // Clear previous results before searching for another record.
        displayedId = null;
        firstNameField.clear();
        lastNameField.clear();
        teamField.clear();

        // Use a parameterized query to help prevent SQL injection.
        String sql = "SELECT firstname, lastname, favoriteteam "
                + "FROM fans WHERE ID = ?";

        try {

            int id = Integer.parseInt(idField.getText().trim());

            // Connect to MySQL and automatically close JDBC resources
            // when the operation is complete.
            try (Connection connection =
                         DriverManager.getConnection(URL, USER, PASSWORD);

                 PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, id);

                // Execute the query and retrieve the matching fan record.
                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {

                        // Populate the fields with the database results.
                        firstNameField.setText(
                                result.getString("firstname"));

                        lastNameField.setText(
                                result.getString("lastname"));

                        teamField.setText(
                                result.getString("favoriteteam"));

                        displayedId = id;
                        status.setText("Fan record displayed.");

                    } else {
                        status.setText("No fan found with that ID.");
                    }
                }
            }

        // Handle invalid IDs and database errors.
        } catch (NumberFormatException e) {
            status.setText("Enter a valid integer ID.");

        } catch (SQLException e) {
            status.setText("Database error: " + e.getMessage());
        }
    }

    /**
     * Updates the currently displayed fan record with the
     * edited information while preserving the original ID.
     */
    private void updateRecord() {

        // Make sure a record has been retrieved before updating.
        if (displayedId == null) {
            status.setText("Display a fan record first.");
            return;
        }

        String first = firstNameField.getText();
        String last = lastNameField.getText();
        String team = teamField.getText();

        // Validate input against the database VARCHAR(25) column limits.
        if (first.length() > 25
                || last.length() > 25
                || team.length() > 25) {

            status.setText(
                    "Each field must contain no more than 25 characters.");
            return;
        }

        // Update only the record associated with the displayed ID.
        String sql = "UPDATE fans SET firstname = ?, lastname = ?, "
                + "favoriteteam = ? WHERE ID = ?";

        try (Connection connection =
                     DriverManager.getConnection(URL, USER, PASSWORD);

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            // Bind the edited values to the SQL statement parameters.
            statement.setString(1, first);
            statement.setString(2, last);
            statement.setString(3, team);
            statement.setInt(4, displayedId);

            // Execute the update and check whether a row was affected.
            int rows = statement.executeUpdate();

            status.setText(rows > 0
                    ? "Fan record updated."
                    : "No record updated.");

        } catch (SQLException e) {
            status.setText("Database error: " + e.getMessage());
        }
    }
}
