
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class SchoolManagementSystem extends Application {

    private Stage stage;

    // Data storage
    private ObservableList<Student> students =
            FXCollections.observableArrayList();

    private ObservableList<Teacher> teachers =
            FXCollections.observableArrayList();

    private ObservableList<Grade> grades =
            FXCollections.observableArrayList();

    // ================= STUDENT CLASS =================

    public static class Student {
        private String id, name, studentClass;
        private int age;

        public Student(String id, String name, int age, String studentClass) {
            this.id = id;
            this.name = name;
            this.age = age;
            this.studentClass = studentClass;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public int getAge() { return age; }
        public String getStudentClass() { return studentClass; }
    }

    // ================= TEACHER CLASS =================

    public static class Teacher {
        private String id, name, subject, email;

        public Teacher(String id, String name, String subject, String email) {
            this.id = id;
            this.name = name;
            this.subject = subject;
            this.email = email;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getSubject() { return subject; }
        public String getEmail() { return email; }
    }

    // ================= GRADE CLASS =================

    public static class Grade {
        private String studentId, subject;
        private double score;

        public Grade(String studentId, String subject, double score) {
            this.studentId = studentId;
            this.subject = subject;
            this.score = score;
        }

        public String getStudentId() { return studentId; }
        public String getSubject() { return subject; }
        public double getScore() { return score; }
    }

    // ================= START APPLICATION =================

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("School Management System");

        showLogin();
        stage.show();
    }

    // ================= LOGIN INTERFACE =================

    private void showLogin() {

        Label title = new Label("School Management System");
        title.setStyle("-fx-font-size: 25px; -fx-font-weight: bold;"
                + "-fx-text-fill: #9b4778;");

        Label subtitle = new Label("Welcome! Please login to continue.");
        subtitle.setStyle("-fx-text-fill: #777777; -fx-font-size: 13px;");

        TextField username = new TextField();
        username.setPromptText("Enter username");
        username.setMaxWidth(270);

        PasswordField password = new PasswordField();
        password.setPromptText("Enter password");
        password.setMaxWidth(270);

        Label message = new Label();
        message.setStyle("-fx-text-fill: red;");

        Button loginButton = new Button("LOGIN");
        loginButton.setPrefWidth(270);
        loginButton.setStyle(buttonStyle());

        loginButton.setOnAction(e -> {
            if (username.getText().equals("admin")
                    && password.getText().equals("1234")) {
                showDashboard();
            } else {
                message.setText("Invalid username or password!");
            }
        });

        VBox box = new VBox(15,
                title, subtitle, username, password,
                loginButton, message);

        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(40));
        box.setStyle("-fx-background-color: #fff0f6;");

        Scene scene = new Scene(box, 650, 450);
        stage.setScene(scene);
        stage.centerOnScreen();
    }

    // ================= MAIN DASHBOARD =================

    private void showDashboard() {

        Label heading = new Label("School Management Dashboard");
        heading.setStyle("-fx-font-size: 23px; -fx-font-weight: bold;"
                + "-fx-text-fill: #9b4778;");

        Label welcome = new Label("Welcome, Administrator!");
        welcome.setStyle("-fx-font-size: 13px;");

        Button logout = new Button("Logout");
        logout.setStyle(buttonStyle());
        logout.setOnAction(e -> showLogin());

        HBox header = new HBox(20, heading, welcome, logout);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20));
        header.setStyle("-fx-background-color: #ffe0ed;");

        TabPane tabPane = new TabPane();

        Tab studentTab = new Tab("Students", createStudentTab());
        Tab teacherTab = new Tab("Teachers", createTeacherTab());
        Tab gradeTab = new Tab("Grades", createGradeTab());

        studentTab.setClosable(false);
        teacherTab.setClosable(false);
        gradeTab.setClosable(false);

        tabPane.getTabs().addAll(studentTab, teacherTab, gradeTab);

        VBox root = new VBox(header, tabPane);
        root.setStyle("-fx-background-color: #fff7fa;");

        Scene scene = new Scene(root, 1000, 650);
        stage.setScene(scene);
        stage.centerOnScreen();
    }

    // ================= STUDENT MANAGEMENT =================

    private VBox createStudentTab() {

        TextField id = new TextField();
        id.setPromptText("Student ID");

        TextField name = new TextField();
        name.setPromptText("Full Name");

        TextField age = new TextField();
        age.setPromptText("Age");

        TextField studentClass = new TextField();
        studentClass.setPromptText("Class");

        TableView<Student> table = new TableView<>();
        table.setItems(students);

        TableColumn<Student, String> c1 = new TableColumn<>("ID");
        c1.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("id"));

        TableColumn<Student, String> c2 = new TableColumn<>("Name");
        c2.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("name"));

        TableColumn<Student, Integer> c3 = new TableColumn<>("Age");
        c3.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("age"));

        TableColumn<Student, String> c4 = new TableColumn<>("Class");
        c4.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("studentClass"));

        table.getColumns().addAll(c1, c2, c3, c4);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        table.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldValue, selected) -> {
                    if (selected != null) {
                        id.setText(selected.getId());
                        name.setText(selected.getName());
                        age.setText(String.valueOf(selected.getAge()));
                        studentClass.setText(selected.getStudentClass());
                    }
                });

        Button add = new Button("Add Student");
        Button update = new Button("Update");
        Button delete = new Button("Delete");
        Button clear = new Button("Clear");

        add.setStyle(buttonStyle());
        update.setStyle(buttonStyle());
        delete.setStyle(buttonStyle());
        clear.setStyle(buttonStyle());

        add.setOnAction(e -> {
            try {
                if (id.getText().isEmpty() || name.getText().isEmpty()
                        || age.getText().isEmpty()
                        || studentClass.getText().isEmpty()) {
                    showAlert("Please fill in all student fields.");
                    return;
                }

                int studentAge = Integer.parseInt(age.getText());

                if (studentAge <= 0 || studentAge > 120) {
                    showAlert("Please enter a valid age.");
                    return;
                }

                if (students.stream().anyMatch(s -> s.getId().equals(id.getText()))) {
                    showAlert("Student ID already exists!");
                    return;
                }

                students.add(new Student(id.getText(), name.getText(),
                        studentAge, studentClass.getText()));

                clearFields(id, name, age, studentClass);

            } catch (NumberFormatException ex) {
                showAlert("Age must be a number!");
            }
        });

        update.setOnAction(e -> {
            Student selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showAlert("Select a student first!");
                return;
            }

            try {
                int studentAge = Integer.parseInt(age.getText());

                if (studentAge <= 0 || studentAge > 120
                        || name.getText().isEmpty()
                        || studentClass.getText().isEmpty()) {
                    showAlert("Enter valid student information.");
                    return;
                }

                students.set(students.indexOf(selected),
                        new Student(id.getText(), name.getText(),
                                studentAge, studentClass.getText()));

                table.getSelectionModel().clearSelection();
                clearFields(id, name, age, studentClass);

            } catch (NumberFormatException ex) {
                showAlert("Age must be a number!");
            }
        });

        delete.setOnAction(e -> {
            Student selected = table.getSelectionModel().getSelectedItem();

            if (selected != null) {
                students.remove(selected);
                clearFields(id, name, age, studentClass);
            } else {
                showAlert("Select a student to delete!");
            }
        });

        clear.setOnAction(e -> {
            table.getSelectionModel().clearSelection();
            clearFields(id, name, age, studentClass);
        });

        VBox form = new VBox(10,
                new Label("Student Registration"),
                id, name, age, studentClass,
                new HBox(10, add, update, delete, clear));

        form.setPadding(new Insets(20));

        VBox root = new VBox(15, form, table);
        root.setPadding(new Insets(15));

        return root;
    }

    // ================= TEACHER MANAGEMENT =================

    private VBox createTeacherTab() {

        TextField id = new TextField();
        id.setPromptText("Teacher ID");

        TextField name = new TextField();
        name.setPromptText("Full Name");

        TextField subject = new TextField();
        subject.setPromptText("Subject");

        TextField email = new TextField();
        email.setPromptText("Email");

        TableView<Teacher> table = new TableView<>();
        table.setItems(teachers);

        TableColumn<Teacher, String> c1 = new TableColumn<>("ID");
        c1.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("id"));

        TableColumn<Teacher, String> c2 = new TableColumn<>("Name");
        c2.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("name"));

        TableColumn<Teacher, String> c3 = new TableColumn<>("Subject");
        c3.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("subject"));

        TableColumn<Teacher, String> c4 = new TableColumn<>("Email");
        c4.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("email"));

        table.getColumns().addAll(c1, c2, c3, c4);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        table.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldValue, selected) -> {
                    if (selected != null) {
                        id.setText(selected.getId());
                        name.setText(selected.getName());
                        subject.setText(selected.getSubject());
                        email.setText(selected.getEmail());
                    }
                });

        Button add = new Button("Add Teacher");
        Button update = new Button("Update");
        Button delete = new Button("Delete");
        Button clear = new Button("Clear");

        add.setStyle(buttonStyle());
        update.setStyle(buttonStyle());
        delete.setStyle(buttonStyle());
        clear.setStyle(buttonStyle());

        add.setOnAction(e -> {
            if (id.getText().isEmpty() || name.getText().isEmpty()
                    || subject.getText().isEmpty() || email.getText().isEmpty()) {
                showAlert("Please fill in all teacher fields.");
                return;
            }

            if (!email.getText().contains("@")
                    || !email.getText().contains(".")) {
                showAlert("Enter a valid email address.");
                return;
            }

            if (teachers.stream().anyMatch(t -> t.getId().equals(id.getText()))) {
                showAlert("Teacher ID already exists!");
                return;
            }

            teachers.add(new Teacher(id.getText(), name.getText(),
                    subject.getText(), email.getText()));

            clearFields(id, name, subject, email);
        });

        update.setOnAction(e -> {
            Teacher selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showAlert("Select a teacher first!");
                return;
            }

            if (id.getText().isEmpty() || name.getText().isEmpty()
                    || subject.getText().isEmpty()
                    || !email.getText().contains("@")
                    || !email.getText().contains(".")) {
                showAlert("Enter valid teacher information.");
                return;
            }

            teachers.set(teachers.indexOf(selected),
                    new Teacher(id.getText(), name.getText(),
                            subject.getText(), email.getText()));

            table.getSelectionModel().clearSelection();
            clearFields(id, name, subject, email);
        });

        delete.setOnAction(e -> {
            Teacher selected = table.getSelectionModel().getSelectedItem();

            if (selected != null) {
                teachers.remove(selected);
                clearFields(id, name, subject, email);
            } else {
                showAlert("Select a teacher to delete!");
            }
        });

        clear.setOnAction(e -> {
            table.getSelectionModel().clearSelection();
            clearFields(id, name, subject, email);
        });

        VBox form = new VBox(10,
                new Label("Teacher Management"),
                id, name, subject, email,
                new HBox(10, add, update, delete, clear));

        form.setPadding(new Insets(20));

        VBox root = new VBox(15, form, table);
        root.setPadding(new Insets(15));

        return root;
    }

    // ================= GRADE MANAGEMENT =================

    private VBox createGradeTab() {

        TextField studentId = new TextField();
        studentId.setPromptText("Student ID");

        TextField subject = new TextField();
        subject.setPromptText("Subject");

        TextField score = new TextField();
        score.setPromptText("Grade (0 - 20)");

        TableView<Grade> table = new TableView<>();
        table.setItems(grades);

        TableColumn<Grade, String> c1 = new TableColumn<>("Student ID");
        c1.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("studentId"));

        TableColumn<Grade, String> c2 = new TableColumn<>("Subject");
        c2.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("subject"));

        TableColumn<Grade, Double> c3 = new TableColumn<>("Score");
        c3.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("score"));

        table.getColumns().addAll(c1, c2, c3);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        table.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldValue, selected) -> {
                    if (selected != null) {
                        studentId.setText(selected.getStudentId());
                        subject.setText(selected.getSubject());
                        score.setText(String.valueOf(selected.getScore()));
                    }
                });

        Button add = new Button("Add Grade");
        Button update = new Button("Update");
        Button delete = new Button("Delete");
        Button clear = new Button("Clear");

        add.setStyle(buttonStyle());
        update.setStyle(buttonStyle());
        delete.setStyle(buttonStyle());
        clear.setStyle(buttonStyle());

        add.setOnAction(e -> {
            try {
                if (studentId.getText().isEmpty() || subject.getText().isEmpty()) {
                    showAlert("Please fill in all grade fields.");
                    return;
                }

                boolean studentExists = students.stream()
                        .anyMatch(s -> s.getId().equals(studentId.getText()));

                if (!studentExists) {
                    showAlert("This student ID does not exist!");
                    return;
                }

                double mark = Double.parseDouble(score.getText());

                if (mark < 0 || mark > 20) {
                    showAlert("Grade must be between 0 and 20!");
                    return;
                }

                grades.add(new Grade(studentId.getText(),
                        subject.getText(), mark));

                clearFields(studentId, subject, score);

            } catch (NumberFormatException ex) {
                showAlert("Grade must be a number!");
            }
        });

        update.setOnAction(e -> {
            Grade selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showAlert("Select a grade first!");
                return;
            }

            try {
                boolean studentExists = students.stream()
                        .anyMatch(s -> s.getId().equals(studentId.getText()));

                if (!studentExists || subject.getText().isEmpty()) {
                    showAlert("Enter a valid student ID and subject.");
                    return;
                }

                double mark = Double.parseDouble(score.getText());

                if (mark < 0 || mark > 20) {
                    showAlert("Grade must be between 0 and 20!");
                    return;
                }

                grades.set(grades.indexOf(selected),
                        new Grade(studentId.getText(), subject.getText(), mark));

                table.getSelectionModel().clearSelection();
                clearFields(studentId, subject, score);

            } catch (NumberFormatException ex) {
                showAlert("Grade must be a number!");
            }
        });

        delete.setOnAction(e -> {
            Grade selected = table.getSelectionModel().getSelectedItem();

            if (selected != null) {
                grades.remove(selected);
                clearFields(studentId, subject, score);
            } else {
                showAlert("Select a grade to delete!");
            }
        });

        clear.setOnAction(e -> {
            table.getSelectionModel().clearSelection();
            clearFields(studentId, subject, score);
        });

        VBox form = new VBox(10,
                new Label("Grade Management"),
                studentId, subject, score,
                new HBox(10, add, update, delete, clear));

        form.setPadding(new Insets(20));

        VBox root = new VBox(15, form, table);
        root.setPadding(new Insets(15));

        return root;
    }

    // ================= HELPER METHODS =================

    private void clearFields(TextField... fields) {
        for (TextField field : fields) {
            field.clear();
        }
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("School Management System");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private String buttonStyle() {
        return "-fx-background-color: #c65b91;"
                + "-fx-text-fill: white;"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 8;"
                + "-fx-padding: 9 16 9 16;"
                + "-fx-cursor: hand;";
    }

    public static void main(String[] args) {
        launch(args);
    }
}
