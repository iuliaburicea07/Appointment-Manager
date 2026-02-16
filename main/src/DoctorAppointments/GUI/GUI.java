package DoctorAppointments.GUI;

import DoctorAppointments.Domain.Appointment;
import DoctorAppointments.Domain.Patient;
import DoctorAppointments.Repository.IRepository;
import DoctorAppointments.Repository.RepositoryException;
import DoctorAppointments.Service.AppointmentService;
import DoctorAppointments.Service.MyConstants;
import DoctorAppointments.Service.PatientService;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

import static DoctorAppointments.UI.AppointmentApp.readPropertiesAppointment;
import static DoctorAppointments.UI.AppointmentApp.readPropertiesPatient;

public class GUI extends Application {
    private AppointmentService appointmentService;
    private PatientService patientService;
    private ListView<Patient> patientListView;
    private ObservableList<Patient> patientObservableList;

    private TextField idField;
    private TextField nameField;
    private TextField emailField;
    private TextField phoneField;

    public void init(){
        IRepository<Integer,Patient> patientIRepository = readPropertiesPatient();
        IRepository<Integer, Appointment> appointmentIRepository = readPropertiesAppointment();
        this.patientService = new PatientService(patientIRepository);
        this.appointmentService = new AppointmentService(appointmentIRepository);
    }

    @Override
    public void start(Stage stage) throws Exception {
        VBox mainLayout = new VBox();
        patientListView = new ListView<>();
        patientObservableList = FXCollections.observableArrayList();
        patientListView.setItems(patientObservableList);

        patientListView.setCellFactory(patientListView -> new ListCell<>() {
            @Override
            protected void updateItem(Patient patient, boolean empty) {
                super.updateItem(patient, empty);
                if (empty || patient == null) { setText(null);
                }
                else {
                    setText(patient.toString());
                }
            }
        });

        patientListView.getSelectionModel().selectedItemProperty().addListener(
                (observableValue, oldValue, newValue) -> populateFields(newValue));
        GridPane formGrid = createGrid();
        HBox buttonsBox = createButtons();
        refreshList();

        mainLayout.getChildren().addAll(
                new javafx.scene.control.Label("Patients:"),
                patientListView,
                formGrid,
                buttonsBox
        );
        Scene scene = new Scene(mainLayout, MyConstants.MAIN_LAYOUT_H, MyConstants.MAIN_LAYOUT_L);
        stage.setTitle("Patients");
        stage.setScene(scene);
        stage.show();
    }

    private GridPane createGrid() {
        GridPane grid = new GridPane();
        idField = new TextField();
        nameField = new TextField();
        emailField = new TextField();
        phoneField = new TextField();

        grid.add(new Label("ID:"), MyConstants.GRID_LABEL, MyConstants.GUI_PATIENT_ID);
        grid.add(idField, MyConstants.GRID_FIELD, MyConstants.GUI_PATIENT_ID);
        grid.add(new Label("Name:"), MyConstants.GRID_LABEL, MyConstants.GUI_PATIENT_NAME);
        grid.add(nameField, MyConstants.GRID_FIELD, MyConstants.GUI_PATIENT_NAME);
        grid.add(new Label("Email:"), MyConstants.GRID_LABEL, MyConstants.GUI_PATIENT_EMAIL);
        grid.add(emailField, MyConstants.GRID_FIELD, MyConstants.GUI_PATIENT_EMAIL);
        grid.add(new Label("Phone:"), MyConstants.GRID_LABEL, MyConstants.GUI_PATIENT_PHONE_NUMBER);
        grid.add(phoneField, MyConstants.GRID_FIELD, MyConstants.GUI_PATIENT_PHONE_NUMBER);

        return grid;
    }

    private HBox createButtons() {
        HBox box = new HBox(10);

        Button addButton = new Button("Add");
        Button updateButton = new Button("Update");
        Button deleteButton = new Button("Delete");
        Button clearButton = new Button("Clear");

        addButton.setOnAction(e -> addPatient());
        updateButton.setOnAction(e -> updatePatient());
        deleteButton.setOnAction(e -> deletePatient());
        clearButton.setOnAction(e -> clearFields());

        box.getChildren().addAll(addButton, updateButton, deleteButton, clearButton);
        return box;
    }

    private void populateFields(Patient patient) {
        if (patient != null) {
            idField.setText(String.valueOf(patient.getId()));
            nameField.setText(patient.getName());
            emailField.setText(patient.getEmail());
            phoneField.setText(patient.getPhoneNumber());
        }
    }

    private void clearFields() {
        idField.clear();
        nameField.clear();
        emailField.clear();
        phoneField.clear();
        patientListView.getSelectionModel().clearSelection();
    }

    private void refreshList() {
        patientObservableList.clear();
        StreamSupport.stream(patientService.getList().spliterator(), false)
                .forEach(patientObservableList::add);
    }

    private void addPatient() {
        try {
            int id = Integer.parseInt(idField.getText());
            String name = nameField.getText();
            String email = emailField.getText();
            String phone = phoneField.getText();
            if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Complete all fields.");
                return;
            }

            Patient patient = new Patient(id, name, email, phone);
            patientService.add(patient);
            refreshList();
            clearFields();
        } catch (RepositoryException e) {
            showAlert(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    private void updatePatient() {
        try {
            int id = Integer.parseInt(idField.getText());
            Optional<Patient> optionalPatient = patientService.getById(id);
            if (optionalPatient.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Patient does not exist.");
                return;
            }
            String name = nameField.getText();
            String email = emailField.getText();
            String phone = phoneField.getText();
            if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Complete all fields.");
                return;
            }

            Patient patient = new Patient(id, name, email, phone);
            patientService.update(id, patient);
            refreshList();
            clearFields();
        } catch (RepositoryException e) {
            showAlert(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    private void deletePatient() {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            Optional<Patient> optionalPatient = patientService.getById(id);
            if (optionalPatient.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Patient does not exist.");
                return;
            }
            List<Appointment> patientAppointments = appointmentService.getAppointmentsForPatient(id);
            for (Appointment appointment : patientAppointments) {
                appointmentService.delete(appointment.getId());
            }
            patientService.delete(id);
            refreshList();
            clearFields();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
