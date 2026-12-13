/*
 * William Judd II
 * 12/13/2026
 * CSD-420 Module 10.2
 * Displays and updates fan records using JavaFX and JDBC.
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
    private static final String URL = "jdbc:mysql://localhost:3306/databasedb";
    private static final String USER = "student1";
    private static final String PASSWORD = "pass";

    private final TextField idField = new TextField();
    private final TextField firstNameField = new TextField();
    private final TextField lastNameField = new TextField();
    private final TextField teamField = new TextField();
    private final Label status = new Label();
    private Integer displayedId;

    // Starts the graphical application.
    public static void storeData() {
        launch(JuddStoreData.class);
    }

    public static void main(String[] args) {
        storeData();
    }

    @Override
    public void start(Stage stage) {
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(12);
        grid.addRow(0, new Label("ID:"), idField);
        grid.addRow(1, new Label("First Name:"), firstNameField);
        grid.addRow(2, new Label("Last Name:"), lastNameField);
        grid.addRow(3, new Label("Favorite Team:"), teamField);

        Button display = new Button("Display");
        Button update = new Button("Update");
        update.setOnAction(event -> updateRecord());
        update.setDisable(true);
        idField.textProperty().addListener((obs, oldValue, newValue) -> {
            displayedId = null;
            update.setDisable(true);
            firstNameField.clear();
            lastNameField.clear();
            teamField.clear();
            status.setText("");
        });
        display.setOnAction(event -> {
            displayRecord();
            update.setDisable(displayedId == null);
        });
        grid.add(new HBox(10, display, update), 1, 4);
        status.setWrapText(true);
        grid.add(status, 0, 5, 2, 1);
        stage.setTitle("Fan Information");
        stage.setScene(new Scene(grid, 440, 290));
        stage.show();
    }

    // Retrieves an existing fan using the ID entered by the user.
    private void displayRecord() {
        displayedId = null;
        firstNameField.clear();
        lastNameField.clear();
        teamField.clear();
        String sql = "SELECT firstname, lastname, favoriteteam FROM fans WHERE ID = ?";
        try {
            int id = Integer.parseInt(idField.getText().trim());
            try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, id);
                try (ResultSet result = statement.executeQuery()) {
                    if (result.next()) {
                        firstNameField.setText(result.getString("firstname"));
                        lastNameField.setText(result.getString("lastname"));
                        teamField.setText(result.getString("favoriteteam"));
                        displayedId = id;
                        status.setText("Fan record displayed.");
                    } else {
                        status.setText("No fan found with that ID.");
                    }
                }
            }
        } catch (NumberFormatException e) {
            status.setText("Enter a valid integer ID.");
        } catch (SQLException e) {
            status.setText("Database error: " + e.getMessage());
        }
    }

    // Saves changes to the displayed fan without changing the primary key.
    private void updateRecord() {
        if (displayedId == null) {
            status.setText("Display a fan record first.");
            return;
        }
        String first = firstNameField.getText();
        String last = lastNameField.getText();
        String team = teamField.getText();
        if (first.length() > 25 || last.length() > 25 || team.length() > 25) {
            status.setText("Each field must contain no more than 25 characters.");
            return;
        }
        String sql = "UPDATE fans SET firstname = ?, lastname = ?, favoriteteam = ? WHERE ID = ?";
        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, first);
            statement.setString(2, last);
            statement.setString(3, team);
            statement.setInt(4, displayedId);
            int rows = statement.executeUpdate();
            status.setText(rows > 0 ? "Fan record updated." : "No record updated.");
        } catch (SQLException e) {
            status.setText("Database error: " + e.getMessage());
        }
    }
}
