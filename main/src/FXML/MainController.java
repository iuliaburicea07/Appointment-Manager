package FXML;

import DoctorAppointments.Domain.Appointment;
import DoctorAppointments.Domain.Patient;
import DoctorAppointments.Filter.*;
import DoctorAppointments.Repository.IRepository;
import DoctorAppointments.Service.AppointmentService;
import DoctorAppointments.Service.PatientService;
import DoctorAppointments.UI.AppointmentApp;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class MainController implements Initializable {

    @FXML private TableView<Appointment> appointmentTable;
    @FXML private TableColumn<Appointment, Integer> appointmentIdCol;
    @FXML private TableColumn<Appointment, Integer> patientIdCol;
    @FXML private TableColumn<Appointment, String> dateCol;
    @FXML private TableColumn<Appointment, String> timeCol;
    @FXML private ComboBox<String> appointmentFilterCombo;
    @FXML private TextField appointmentFilterField;

    @FXML private TableView<Patient> patientTable;
    @FXML private TableColumn<Patient, Integer> patientTableIdCol;
    @FXML private TableColumn<Patient, String> nameCol;
    @FXML private TableColumn<Patient, String> emailCol;
    @FXML private TableColumn<Patient, String> phoneCol;
    @FXML private ComboBox<String> patientFilterCombo;
    @FXML private TextField patientFilterField;

    @FXML private Label statusLabel;

    private AppointmentService appointmentService;
    private PatientService patientService;

    private ObservableList<Appointment> appointmentList;
    private ObservableList<Patient> patientList;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        IRepository<Integer, Appointment> appointmentRepo = AppointmentApp.readPropertiesAppointment();
        IRepository<Integer, Patient> patientRepo = AppointmentApp.readPropertiesPatient();
        appointmentService = new AppointmentService(appointmentRepo);
        patientService = new PatientService(patientRepo);

        setupAppointmentTable();
        setupPatientTable();
        loadAppointments();
        loadPatients();
    }

    private void setupAppointmentTable() {
        appointmentIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        patientIdCol.setCellValueFactory(new PropertyValueFactory<>("patientId"));
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        timeCol.setCellValueFactory(new PropertyValueFactory<>("time"));
    }

    private void setupPatientTable() {
        patientTableIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));
    }

    private void loadAppointments() {
        appointmentList = FXCollections.observableArrayList(
                StreamSupport.stream(appointmentService.getList().spliterator(), false)
                        .collect(Collectors.toList())
        );
        appointmentTable.setItems(appointmentList);
        statusLabel.setText("Loaded " + appointmentList.size() + " appointments");
    }

    private void loadPatients() {
        patientList = FXCollections.observableArrayList(
                StreamSupport.stream(patientService.getList().spliterator(), false)
                        .collect(Collectors.toList())
        );
        patientTable.setItems(patientList);
    }

    @FXML
    private void handleAddAppointment() {
        Dialog<Appointment> dialog = createAppointmentDialog(null);
        Optional<Appointment> result = dialog.showAndWait();
        result.ifPresent(appointment -> {
            try {
                appointmentService.add(appointment);
                loadAppointments();
                statusLabel.setText("Appointment added successfully");
            } catch (Exception e) {
                showError("Error adding appointment", e.getMessage());
            }
        });
    }

    @FXML
    private void handleUpdateAppointment() {
        Appointment selected = appointmentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("No selection", "Please select an appointment to update");
            return;
        }

        Dialog<Appointment> dialog = createAppointmentDialog(selected);
        Optional<Appointment> result = dialog.showAndWait();
        result.ifPresent(appointment -> {
            try {
                appointmentService.update(appointment.getId(), appointment);
                loadAppointments();
                statusLabel.setText("Appointment updated successfully");
            } catch (Exception e) {
                showError("Error updating appointment", e.getMessage());
            }
        });
    }

    @FXML
    private void handleDeleteAppointment() {
        Appointment selected = appointmentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("No selection", "Please select an appointment to delete");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Appointment");
        confirm.setContentText("Are you sure you want to delete this appointment?");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                appointmentService.delete(selected.getId());
                loadAppointments();
                statusLabel.setText("Appointment deleted successfully");
            } catch (Exception e) {
                showError("Error deleting appointment", e.getMessage());
            }
        }
    }

    @FXML
    private void handleRefreshAppointments() {
        loadAppointments();
    }

    @FXML
    private void handleFilterAppointments() {
        String filterType = appointmentFilterCombo.getValue();
        String filterValue = appointmentFilterField.getText();

        if (filterType == null || filterValue.isEmpty()) {
            showError("Filter Error", "Please select a filter type and enter a value");
            return;
        }

        AbstractFilter<Appointment> filter;
        if ("Date".equals(filterType)) {
            filter = new DateAppointmentFilter(filterValue);
        } else {
            filter = new TimeAppointmentFilter(filterValue);
        }

        FilteredRepo<Integer, Appointment> filteredRepo = new FilteredRepo<>(filter);
        appointmentService.getList().forEach(filteredRepo::add);

        ObservableList<Appointment> filtered = FXCollections.observableArrayList(
                StreamSupport.stream(filteredRepo.getAll().spliterator(), false)
                        .collect(Collectors.toList())
        );
        appointmentTable.setItems(filtered);
        statusLabel.setText("Filter applied: " + filtered.size() + " results");
    }

    @FXML
    private void handleClearAppointmentFilter() {
        appointmentFilterCombo.setValue(null);
        appointmentFilterField.clear();
        loadAppointments();
    }

    @FXML
    private void handleAddPatient() {
        Dialog<Patient> dialog = createPatientDialog(null);
        Optional<Patient> result = dialog.showAndWait();
        result.ifPresent(patient -> {
            try {
                patientService.add(patient);
                loadPatients();
                statusLabel.setText("Patient added successfully");
            } catch (Exception e) {
                showError("Error adding patient", e.getMessage());
            }
        });
    }

    @FXML
    private void handleUpdatePatient() {
        Patient selected = patientTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("No selection", "Please select a patient to update");
            return;
        }

        Dialog<Patient> dialog = createPatientDialog(selected);
        Optional<Patient> result = dialog.showAndWait();
        result.ifPresent(patient -> {
            try {
                patientService.update(patient.getId(), patient);
                loadPatients();
                statusLabel.setText("Patient updated successfully");
            } catch (Exception e) {
                showError("Error updating patient", e.getMessage());
            }
        });
    }

    @FXML
    private void handleDeletePatient() {
        Patient selected = patientTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("No selection", "Please select a patient to delete");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Patient");
        confirm.setContentText("This will also delete all appointments for this patient. Continue?");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                int patientId = selected.getId();
                patientService.delete(patientId);
                appointmentService.getList().forEach(appointment -> {
                    if (appointment.getPatientId() == patientId) {
                        appointmentService.delete(appointment.getId());
                    }
                });
                loadPatients();
                loadAppointments();
                statusLabel.setText("Patient and related appointments deleted");
            } catch (Exception e) {
                showError("Error deleting patient", e.getMessage());
            }
        }
    }

    @FXML
    private void handleRefreshPatients() {
        loadPatients();
    }

    @FXML
    private void handleFilterPatients() {
        String filterType = patientFilterCombo.getValue();
        String filterValue = patientFilterField.getText();

        if (filterType == null || filterValue.isEmpty()) {
            showError("Filter Error", "Please select a filter type and enter a value");
            return;
        }

        AbstractFilter<Patient> filter;
        if ("Name".equals(filterType)) {
            filter = new NamePatientFilter(filterValue);
        } else {
            filter = new EmailPatientFilter(filterValue);
        }

        FilteredRepo<Integer, Patient> filteredRepo = new FilteredRepo<>(filter);
        patientService.getList().forEach(filteredRepo::add);

        ObservableList<Patient> filtered = FXCollections.observableArrayList(
                StreamSupport.stream(filteredRepo.getAll().spliterator(), false)
                        .collect(Collectors.toList())
        );
        patientTable.setItems(filtered);
        statusLabel.setText("Filter applied: " + filtered.size() + " results");
    }

    @FXML
    private void handleClearPatientFilter() {
        patientFilterCombo.setValue(null);
        patientFilterField.clear();
        loadPatients();
    }

    @FXML
    private void handleAppointmentsForPatient() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Appointments for Patient");
        dialog.setHeaderText("Enter Patient ID");
        dialog.setContentText("Patient ID:");

        dialog.showAndWait().ifPresent(idStr -> {
            try {
                int patientId = Integer.parseInt(idStr);
                var appointments = appointmentService.getAppointmentsForPatient(patientId);
                StringBuilder sb = new StringBuilder();
                appointments.forEach(a -> sb.append(a.toString()).append("\n"));
                showInfo("Appointments for Patient " + patientId,
                        sb.length() > 0 ? sb.toString() : "No appointments found");
            } catch (NumberFormatException e) {
                showError("Invalid Input", "Please enter a valid number");
            }
        });
    }

    @FXML
    private void handleCountAppointments() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Count Appointments");
        dialog.setHeaderText("Enter Patient ID");
        dialog.setContentText("Patient ID:");

        dialog.showAndWait().ifPresent(idStr -> {
            try {
                int patientId = Integer.parseInt(idStr);
                long count = appointmentService.countAppointmentsForPatient(patientId);
                showInfo("Appointment Count",
                        "Patient " + patientId + " has " + count + " appointments");
            } catch (NumberFormatException e) {
                showError("Invalid Input", "Please enter a valid number");
            }
        });
    }

    @FXML
    private void handleAppointmentsBetweenDates() {
        Dialog<String[]> dialog = new Dialog<>();
        dialog.setTitle("Appointments Between Dates");
        dialog.setHeaderText("Enter date range");

        ButtonType searchButton = new ButtonType("Search", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(searchButton, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField startDate = new TextField();
        startDate.setPromptText("Start Date (yyyy-MM-dd)");
        TextField endDate = new TextField();
        endDate.setPromptText("End Date (yyyy-MM-dd)");

        grid.add(new Label("Start Date:"), 0, 0);
        grid.add(startDate, 1, 0);
        grid.add(new Label("End Date:"), 0, 1);
        grid.add(endDate, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == searchButton) {
                return new String[]{startDate.getText(), endDate.getText()};
            }
            return null;
        });

        dialog.showAndWait().ifPresent(dates -> {
            var appointments = appointmentService.getAppointmentsBetweenDates(dates[0], dates[1]);
            StringBuilder sb = new StringBuilder();
            appointments.forEach(a -> sb.append(a.toString()).append("\n"));
            showInfo("Appointments between " + dates[0] + " and " + dates[1],
                    sb.length() > 0 ? sb.toString() : "No appointments found");
        });
    }

    @FXML
    private void handleGetPhoneNumber() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Get Phone Number");
        dialog.setHeaderText("Enter Patient ID");
        dialog.setContentText("Patient ID:");

        dialog.showAndWait().ifPresent(idStr -> {
            try {
                int patientId = Integer.parseInt(idStr);
                String phone = patientService.getPhoneNumberByPatientId(patientId);
                showInfo("Phone Number", "Phone: " + phone);
            } catch (NumberFormatException e) {
                showError("Invalid Input", "Please enter a valid number");
            } catch (Exception e) {
                showError("Error", e.getMessage());
            }
        });
    }

    @FXML
    private void handleListEmails() {
        var emails = patientService.getAllPatientEmails();
        StringBuilder sb = new StringBuilder();
        emails.forEach(email -> sb.append(email).append("\n"));
        showInfo("All Patient Emails",
                sb.length() > 0 ? sb.toString() : "No emails found");
    }

    @FXML
    private void handleExit() {
        Stage stage = (Stage) appointmentTable.getScene().getWindow();
        stage.close();
    }

    private Dialog<Appointment> createAppointmentDialog(Appointment appointment) {
        Dialog<Appointment> dialog = new Dialog<>();
        dialog.setTitle(appointment == null ? "Add Appointment" : "Update Appointment");

        ButtonType saveButton = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField idField = new TextField();
        idField.setPromptText("ID");
        TextField patientIdField = new TextField();
        patientIdField.setPromptText("Patient ID");
        TextField dateField = new TextField();
        dateField.setPromptText("Date (yyyy-MM-dd)");
        TextField timeField = new TextField();
        timeField.setPromptText("Time (HH:mm)");

        if (appointment != null) {
            idField.setText(String.valueOf(appointment.getId()));
            idField.setDisable(true);
            patientIdField.setText(String.valueOf(appointment.getPatientId()));
            dateField.setText(appointment.getDate());
            timeField.setText(appointment.getTime());
        }

        grid.add(new Label("ID:"), 0, 0);
        grid.add(idField, 1, 0);
        grid.add(new Label("Patient ID:"), 0, 1);
        grid.add(patientIdField, 1, 1);
        grid.add(new Label("Date:"), 0, 2);
        grid.add(dateField, 1, 2);
        grid.add(new Label("Time:"), 0, 3);
        grid.add(timeField, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButton) {
                try {
                    int id = Integer.parseInt(idField.getText());
                    int patientId = Integer.parseInt(patientIdField.getText());
                    return new Appointment(id, patientId, dateField.getText(), timeField.getText());
                } catch (NumberFormatException e) {
                    showError("Invalid Input", "Please enter valid numbers for ID fields");
                    return null;
                }
            }
            return null;
        });

        return dialog;
    }

    private Dialog<Patient> createPatientDialog(Patient patient) {
        Dialog<Patient> dialog = new Dialog<>();
        dialog.setTitle(patient == null ? "Add Patient" : "Update Patient");

        ButtonType saveButton = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField idField = new TextField();
        idField.setPromptText("ID");
        TextField nameField = new TextField();
        nameField.setPromptText("Name");
        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone Number");

        if (patient != null) {
            idField.setText(String.valueOf(patient.getId()));
            idField.setDisable(true);
            nameField.setText(patient.getName());
            emailField.setText(patient.getEmail());
            phoneField.setText(patient.getPhoneNumber());
        }

        grid.add(new Label("ID:"), 0, 0);
        grid.add(idField, 1, 0);
        grid.add(new Label("Name:"), 0, 1);
        grid.add(nameField, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(new Label("Phone:"), 0, 3);
        grid.add(phoneField, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButton) {
                try {
                    int id = Integer.parseInt(idField.getText());
                    return new Patient(id, nameField.getText(), emailField.getText(), phoneField.getText());
                } catch (NumberFormatException e) {
                    showError("Invalid Input", "Please enter a valid number for ID");
                    return null;
                }
            }
            return null;
        });

        return dialog;
    }

    private void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showInfo(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.getDialogPane().setMinHeight(200);
        alert.showAndWait();
    }
}

