package application;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import model.AttendanceRecord;
import model.Member;
import model.Payment;
import model.Trainer;
import service.GymService;
import util.IDGenerator;
import util.Validator;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class GymApp extends Application {

    // Week 8 - ObservableList (Collection)
    private final ObservableList<Member>           memberObs  = FXCollections.observableArrayList();
    private final ObservableList<AttendanceRecord> attendObs  = FXCollections.observableArrayList();
    private final ObservableList<Payment>          paymentObs = FXCollections.observableArrayList();
    private final ObservableList<Trainer>          trainerObs = FXCollections.observableArrayList();

    private Label statTotal, statActive, statToday, statRevenue;

    @Override
    public void start(Stage stage) {
        TabPane tabPane = new TabPane(
                buildDashboardTab(),
                buildMemberTab(),
                buildAttendanceTab(),
                buildPaymentTab(),
                buildTrainerTab()
        );
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        refreshAll();

        Scene scene = new Scene(tabPane, 1180, 720);
        scene.getStylesheets().add(getClass().getResource("/style/theme.css").toExternalForm());

        stage.setTitle("IronPeak Gym Management System");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
    }

    // ═══════════════════════════════════════════════════════
    // DASHBOARD TAB
    // ═══════════════════════════════════════════════════════
    private Tab buildDashboardTab() {
        Label title    = new Label("IronPeak Gym");
        title.getStyleClass().add("label-title");
        Label subtitle = new Label("Management Dashboard");
        subtitle.getStyleClass().add("label-subtitle");
        VBox header = new VBox(3, title, subtitle);
        header.setPadding(new Insets(20, 24, 12, 24));

        statTotal   = new Label("0");
        statActive  = new Label("0");
        statToday   = new Label("0");
        statRevenue = new Label("Rs.0");

        HBox statsRow = new HBox(16,
                makeStatCard("Total Members",   statTotal,   false),
                makeStatCard("Active Members",  statActive,  true),
                makeStatCard("Check-ins Today", statToday,   false),
                makeStatCard("Total Revenue",   statRevenue, false));
        statsRow.setPadding(new Insets(0, 24, 0, 24));
        statsRow.setAlignment(Pos.CENTER_LEFT);

        Label breakTitle = new Label("Plan Breakdown");
        breakTitle.getStyleClass().add("label-section");
        breakTitle.setPadding(new Insets(16, 24, 8, 24));

        // TableView for plan distribution
        TableView<Map.Entry<String, Long>> planTable = new TableView<>();
        planTable.getStyleClass().add("table-view");
        planTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        planTable.setMaxHeight(160);

        TableColumn<Map.Entry<String, Long>, String> planCol = new TableColumn<>("Plan");
        planCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKey()));
        TableColumn<Map.Entry<String, Long>, String> cntCol  = new TableColumn<>("Members");
        cntCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getValue())));
        planTable.getColumns().addAll(planCol, cntCol);

        VBox planBox = new VBox(planTable);
        planBox.setPadding(new Insets(0, 24, 0, 24));

        Button refreshBtn = btn("Refresh Dashboard", "button-outline");
        refreshBtn.setOnAction(e -> {
            refreshAll();
            planTable.setItems(FXCollections.observableArrayList(
                    GymService.getPlanDistribution().entrySet()));
        });
        HBox btnRow = new HBox(refreshBtn);
        btnRow.setPadding(new Insets(12, 24, 0, 24));

        VBox layout = new VBox(8, header, sep(), statsRow, breakTitle, planBox, btnRow);
        layout.setStyle("-fx-background-color:#e8f4fd;");

        ScrollPane sp = scrollPane(layout);
        return makeTab("  Dashboard  ", sp);
    }

    private Pane makeStatCard(String labelText, Label val, boolean blue) {
        val.getStyleClass().add(blue ? "stat-number-white" : "stat-number");
        Label lbl = new Label(labelText);
        lbl.getStyleClass().add(blue ? "stat-label-white" : "label-muted");
        VBox card = new VBox(4, val, lbl);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(18, 24, 18, 24));
        card.setPrefWidth(210);
        card.getStyleClass().add(blue ? "stat-card-blue" : "stat-card");
        return card;
    }

    // ═══════════════════════════════════════════════════════
    // MEMBERS TAB
    // ═══════════════════════════════════════════════════════
    private Tab buildMemberTab() {
        Label formTitle = new Label("Add / Edit Member");
        formTitle.getStyleClass().add("label-section");

        TextField nameField  = field("Full Name");
        TextField phoneField = field("Phone (10 digits, starts 6-9)");
        TextField ageField   = field("Age (10-100)");

        ComboBox<Member.Plan> planBox = new ComboBox<>(
                FXCollections.observableArrayList(Member.Plan.values()));
        planBox.setPromptText("Select Plan");
        planBox.getStyleClass().add("combo-box");
        planBox.setPrefWidth(240);

        Label nameErr  = errLbl();
        Label phoneErr = errLbl();
        Label ageErr   = errLbl();

        // Live phone validation
        phoneField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.isEmpty()) {
                String err = Validator.getPhoneError(newVal);
                phoneErr.setText(err != null ? " " + err : " Valid");
                phoneErr.setStyle(err != null ? "-fx-text-fill:#c0392b;" : "-fx-text-fill:#1a7a4a;");
                phoneField.getStyleClass().remove("text-field-error");
                if (err != null) phoneField.getStyleClass().add("text-field-error");
            } else {
                phoneErr.setText("");
                phoneField.getStyleClass().remove("text-field-error");
            }
        });

        nameField.textProperty().addListener((obs, o, n) -> {
            if (!n.isEmpty()) {
                String err = Validator.getNameError(n);
                nameErr.setText(err != null ? " " + err : "");
            }
        });

        ageField.textProperty().addListener((obs, o, n) -> {
            if (!n.isEmpty()) {
                String err = Validator.getAgeError(n);
                ageErr.setText(err != null ? " " + err : "");
            }
        });

        Button addBtn    = btn("Add Member",  "button");
        Button editBtn   = btn("Update",      "button-outline");
        Button deleteBtn = btn("Delete",      "button-danger");
        Button exportBtn = btn("Export CSV",  "button-outline");
        Label  statusMsg = new Label("");

        GridPane form = new GridPane();
        form.setHgap(12); form.setVgap(8);
        form.addRow(0, fLbl("Name"),  nameField,  nameErr);
        form.addRow(1, fLbl("Phone"), phoneField, phoneErr);
        form.addRow(2, fLbl("Age"),   ageField,   ageErr);
        form.addRow(3, fLbl("Plan"),  planBox,    new Label(""));
        form.setPadding(new Insets(12));

        VBox formCard = new VBox(8, formTitle, form,
                new HBox(10, addBtn, editBtn, deleteBtn, exportBtn), statusMsg);
        formCard.getStyleClass().add("form-card");
        formCard.setPadding(new Insets(16));

        TextField searchField = field("Search by name, phone, or ID...");
        searchField.setPrefWidth(320);
        Button searchBtn  = btn("Search",   "button-outline");
        Button showAllBtn = btn("Show All", "button-outline");
        HBox searchRow = new HBox(10, searchField, searchBtn, showAllBtn);
        searchRow.setAlignment(Pos.CENTER_LEFT);
        searchRow.setPadding(new Insets(4, 0, 4, 0));

        TableView<Member> table = buildMemberTable();
        VBox.setVgrow(table, Priority.ALWAYS);
        table.setItems(memberObs);

        // Fill form on row select
        table.getSelectionModel().selectedItemProperty().addListener((obs, o, sel) -> {
            if (sel != null) {
                nameField.setText(sel.getName());
                phoneField.setText(sel.getPhone());
                ageField.setText(String.valueOf(sel.getAge()));
                planBox.setValue(sel.getPlan());
            }
        });

        addBtn.setOnAction(e -> {
            String ne = Validator.getNameError(nameField.getText());
            String pe = Validator.getPhoneError(phoneField.getText());
            String ae = Validator.getAgeError(ageField.getText());
            nameErr.setText(ne != null ? " " + ne : "");
            phoneErr.setText(pe != null ? " " + pe : "");
            ageErr.setText(ae  != null ? " " + ae  : "");
            if (ne != null || pe != null || ae != null) return;
            if (planBox.getValue() == null) {
                statusMsg.setStyle("-fx-text-fill:#c0392b;");
                statusMsg.setText(" Please select a plan.");
                return;
            }
            String today = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
            GymService.addMember(new Member(IDGenerator.nextMemberId(),
                    nameField.getText().trim(), phoneField.getText().trim(),
                    planBox.getValue(), Integer.parseInt(ageField.getText().trim()), today));
            refreshAll();
            statusMsg.setStyle("-fx-text-fill:#1a7a4a;");
            statusMsg.setText(" Member added successfully!");
            nameField.clear(); phoneField.clear(); ageField.clear(); planBox.setValue(null);
        });

        editBtn.setOnAction(e -> {
            Member sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) {
                statusMsg.setStyle("-fx-text-fill:#c0392b;");
                statusMsg.setText(" Select a member to update.");
                return;
            }
            if (Validator.getNameError(nameField.getText())   != null) return;
            if (Validator.getPhoneError(phoneField.getText()) != null) return;
            if (Validator.getAgeError(ageField.getText())     != null) return;
            sel.setName(nameField.getText().trim());
            sel.setPhone(phoneField.getText().trim());
            sel.setAge(Integer.parseInt(ageField.getText().trim()));
            if (planBox.getValue() != null) sel.setPlan(planBox.getValue());
            GymService.updateMember(sel);
            refreshAll();
            statusMsg.setStyle("-fx-text-fill:#1a7a4a;");
            statusMsg.setText(" Member updated.");
        });

        deleteBtn.setOnAction(e -> {
            Member sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) {
                statusMsg.setStyle("-fx-text-fill:#c0392b;");
                statusMsg.setText(" Select a member first.");
                return;
            }
            GymService.deleteMember(sel);
            refreshAll();
            statusMsg.setStyle("-fx-text-fill:#1a7a4a;");
            statusMsg.setText(" Member removed.");
        });

        searchBtn.setOnAction(e -> memberObs.setAll(GymService.searchMembers(searchField.getText())));
        showAllBtn.setOnAction(e -> { searchField.clear(); memberObs.setAll(GymService.getMembers()); });
        exportBtn.setOnAction(e -> {
            GymService.exportMembersCSV();
            statusMsg.setStyle("-fx-text-fill:#1a7a4a;");
            statusMsg.setText(" Exported to members_export.csv");
        });

        VBox layout = new VBox(12, formCard, searchRow, table);
        layout.setPadding(new Insets(16));
        layout.setStyle("-fx-background-color:#e8f4fd;");
        VBox.setVgrow(table, Priority.ALWAYS);

        return makeTab("  Members  ", scrollPane(layout));
    }

    private TableView<Member> buildMemberTable() {
        TableView<Member> t = new TableView<>();
        t.getStyleClass().add("table-view");
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        t.setMinHeight(260);

        TableColumn<Member, String> idCol   = strCol("ID",     "id");
        TableColumn<Member, String> nmCol   = strCol("Name",   "name");
        TableColumn<Member, String> phCol   = strCol("Phone",  "phone");
        TableColumn<Member, String> ageCol  = new TableColumn<>("Age");
        ageCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getAge())));
        TableColumn<Member, String> plCol   = new TableColumn<>("Plan");
        plCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPlan().getDisplayName()));
        TableColumn<Member, String> joinCol = strCol("Joined", "joinDate");
        TableColumn<Member, String> stCol   = new TableColumn<>("Status");
        stCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus().getDisplayName()));

        t.getColumns().addAll(idCol, nmCol, phCol, ageCol, plCol, joinCol, stCol);
        return t;
    }

    // ═══════════════════════════════════════════════════════
    // ATTENDANCE TAB
    // ═══════════════════════════════════════════════════════
    private Tab buildAttendanceTab() {
        Label title = new Label("Mark Attendance");
        title.getStyleClass().add("label-section");

        TextField nameField = field("Enter member name...");
        nameField.setPrefWidth(340);
        Button markBtn  = btn("Mark Present", "button-success");
        Button todayBtn = btn("Today's Log",  "button-outline");
        Button allBtn   = btn("All Records",  "button-outline");
        Label  msg      = new Label("");

        TableView<AttendanceRecord> table = new TableView<>();
        table.getStyleClass().add("table-view");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<AttendanceRecord, String> idC  = new TableColumn<>("Member ID");
        idC.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMemberId()));
        TableColumn<AttendanceRecord, String> nmC  = new TableColumn<>("Name");
        nmC.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMemberName()));
        TableColumn<AttendanceRecord, String> dtC  = new TableColumn<>("Date");
        dtC.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDate()));
        TableColumn<AttendanceRecord, String> tmC  = new TableColumn<>("Time");
        tmC.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTime()));
        table.getColumns().addAll(idC, nmC, dtC, tmC);
        table.setItems(attendObs);

        markBtn.setOnAction(e -> {
            String n = nameField.getText().trim();
            if (n.isEmpty()) {
                msg.setStyle("-fx-text-fill:#c0392b;"); msg.setText(" Enter a member name."); return;
            }
            boolean ok = GymService.markAttendance(n);
            if (ok) {
                msg.setStyle("-fx-text-fill:#1a7a4a;");
                msg.setText(" Attendance marked for " + n);
                attendObs.setAll(GymService.getTodayAttendance());
                refreshAll();
            } else {
                msg.setStyle("-fx-text-fill:#c0392b;");
                msg.setText(" Member not found or inactive.");
            }
            nameField.clear();
        });

        todayBtn.setOnAction(e -> attendObs.setAll(GymService.getTodayAttendance()));
        allBtn.setOnAction(e -> attendObs.setAll(GymService.getAttendance()));

        VBox formCard = new VBox(10, title,
                new HBox(10, nameField, markBtn),
                new HBox(10, todayBtn, allBtn), msg);
        formCard.getStyleClass().add("form-card");
        formCard.setPadding(new Insets(16));

        VBox layout = new VBox(12, formCard, table);
        layout.setPadding(new Insets(16));
        layout.setStyle("-fx-background-color:#e8f4fd;");
        VBox.setVgrow(table, Priority.ALWAYS);

        return makeTab("  Attendance  ", scrollPane(layout));
    }

    // ═══════════════════════════════════════════════════════
    // PAYMENTS TAB
    // ═══════════════════════════════════════════════════════
    private Tab buildPaymentTab() {
        Label title = new Label("Record Payment");
        title.getStyleClass().add("label-section");

        ComboBox<Member> memberBox = new ComboBox<>();
        memberBox.setPromptText("Select Member");
        memberBox.getStyleClass().add("combo-box");
        memberBox.setPrefWidth(260);
        memberBox.setConverter(new StringConverter<Member>() {
            @Override public String toString(Member m)   { return m == null ? "" : m.getName() + " (" + m.getId() + ")"; }
            @Override public Member fromString(String s) { return null; }
        });
        memberBox.setItems(FXCollections.observableArrayList(GymService.getMembers()));

        ComboBox<Payment.PaymentMethod> methodBox = new ComboBox<>(
                FXCollections.observableArrayList(Payment.PaymentMethod.values()));
        methodBox.setPromptText("Payment Method");
        methodBox.getStyleClass().add("combo-box");
        methodBox.setPrefWidth(200);

        TextField amtField = field("Amount");
        Label planInfo = new Label("");
        planInfo.getStyleClass().add("label-muted");

        memberBox.setOnAction(e -> {
            Member sel = memberBox.getValue();
            if (sel != null) {
                amtField.setText(String.valueOf(sel.getPlan().getPrice()));
                planInfo.setText("Plan: " + sel.getPlan().getDisplayName()
                               + "  Rs." + sel.getPlan().getPrice());
            }
        });

        Button payBtn = btn("Record Payment", "button-success");
        Label  msg    = new Label("");

        GridPane form = new GridPane();
        form.setHgap(12); form.setVgap(10);
        form.addRow(0, fLbl("Member"), memberBox,  planInfo);
        form.addRow(1, fLbl("Method"), methodBox,  new Label(""));
        form.addRow(2, fLbl("Amount"), amtField,   new Label(""));
        form.setPadding(new Insets(10));

        TableView<Payment> table = new TableView<>();
        table.getStyleClass().add("table-view");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Payment, String> pidC = new TableColumn<>("Payment ID");
        pidC.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPaymentId()));
        TableColumn<Payment, String> memC = new TableColumn<>("Member");
        memC.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMemberName()));
        TableColumn<Payment, String> plC  = new TableColumn<>("Plan");
        plC.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPlanName()));
        TableColumn<Payment, String> amC  = new TableColumn<>("Amount (Rs.)");
        amC.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getAmount())));
        TableColumn<Payment, String> mtC  = new TableColumn<>("Method");
        mtC.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMethod().getDisplay()));
        TableColumn<Payment, String> dtC  = new TableColumn<>("Date");
        dtC.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDate()));
        table.getColumns().addAll(pidC, memC, plC, amC, mtC, dtC);
        table.setItems(paymentObs);

        payBtn.setOnAction(e -> {
            Member sel = memberBox.getValue();
            if (sel == null || methodBox.getValue() == null || amtField.getText().isEmpty()) {
                msg.setStyle("-fx-text-fill:#c0392b;"); msg.setText(" Please fill all fields."); return;
            }
            try {
                double amt = Double.parseDouble(amtField.getText());
                String today = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
                GymService.addPayment(new Payment(IDGenerator.nextPaymentId(),
                        sel.getId(), sel.getName(), amt,
                        methodBox.getValue(), sel.getPlan().getDisplayName(), today));
                paymentObs.setAll(GymService.getPayments());
                memberBox.setItems(FXCollections.observableArrayList(GymService.getMembers()));
                refreshAll();
                msg.setStyle("-fx-text-fill:#1a7a4a;");
                msg.setText(" Payment of Rs." + amt + " recorded for " + sel.getName());
                memberBox.setValue(null); methodBox.setValue(null);
                amtField.clear(); planInfo.setText("");
            } catch (NumberFormatException ex) {
                msg.setStyle("-fx-text-fill:#c0392b;"); msg.setText(" Invalid amount.");
            }
        });

        VBox formCard = new VBox(10, title, form, payBtn, msg);
        formCard.getStyleClass().add("form-card");
        formCard.setPadding(new Insets(16));

        VBox layout = new VBox(12, formCard, table);
        layout.setPadding(new Insets(16));
        layout.setStyle("-fx-background-color:#e8f4fd;");
        VBox.setVgrow(table, Priority.ALWAYS);

        return makeTab("  Payments  ", scrollPane(layout));
    }

    // ═══════════════════════════════════════════════════════
    // TRAINERS TAB
    // ═══════════════════════════════════════════════════════
    private Tab buildTrainerTab() {
        Label title = new Label("Trainer Management");
        title.getStyleClass().add("label-section");

        TextField trainerName  = field("Trainer Name");
        TextField trainerPhone = field("Phone");
        ComboBox<Trainer.Specialization> specBox = new ComboBox<>(
                FXCollections.observableArrayList(Trainer.Specialization.values()));
        specBox.setPromptText("Specialization");
        specBox.getStyleClass().add("combo-box");
        specBox.setPrefWidth(240);

        Label nameErr  = errLbl();
        Label phoneErr = errLbl();

        trainerPhone.textProperty().addListener((obs, o, n) -> {
            if (!n.isEmpty()) {
                String err = Validator.getPhoneError(n);
                phoneErr.setText(err != null ? " " + err : " Valid");
                phoneErr.setStyle(err != null ? "-fx-text-fill:#c0392b;" : "-fx-text-fill:#1a7a4a;");
            }
        });

        Button addBtn    = btn("Add Trainer", "button");
        Button removeBtn = btn("Remove",      "button-danger");
        Label  msg       = new Label("");

        Label assignTitle = new Label("Assign Trainer to Member");
        assignTitle.getStyleClass().add("label-muted");

        ComboBox<Trainer> trainerPick = new ComboBox<>();
        trainerPick.setPromptText("Select Trainer");
        trainerPick.getStyleClass().add("combo-box");
        trainerPick.setPrefWidth(240);
        trainerPick.setConverter(new StringConverter<Trainer>() {
            @Override public String toString(Trainer t)   { return t == null ? "" : t.getName() + " - " + t.getSpecialization(); }
            @Override public Trainer fromString(String s) { return null; }
        });

        ComboBox<Member> memberPick = new ComboBox<>();
        memberPick.setPromptText("Select Member");
        memberPick.getStyleClass().add("combo-box");
        memberPick.setPrefWidth(220);
        memberPick.setConverter(new StringConverter<Member>() {
            @Override public String toString(Member m)   { return m == null ? "" : m.getName(); }
            @Override public Member fromString(String s) { return null; }
        });

        Button assignBtn = btn("Assign", "button-outline");

        trainerPick.setItems(FXCollections.observableArrayList(GymService.getTrainers()));
        memberPick.setItems(FXCollections.observableArrayList(GymService.getMembers()));

        TableView<Trainer> table = new TableView<>();
        table.getStyleClass().add("table-view");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Trainer, String> tidC  = new TableColumn<>("ID");
        tidC.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTrainerId()));
        TableColumn<Trainer, String> tnmC  = new TableColumn<>("Name");
        tnmC.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        TableColumn<Trainer, String> tphC  = new TableColumn<>("Phone");
        tphC.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPhone()));
        TableColumn<Trainer, String> tspC  = new TableColumn<>("Specialization");
        tspC.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSpecialization().getDisplay()));
        TableColumn<Trainer, String> tasgC = new TableColumn<>("Assigned Member");
        tasgC.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAssignedMemberId()));
        table.getColumns().addAll(tidC, tnmC, tphC, tspC, tasgC);
        table.setItems(trainerObs);

        GridPane form = new GridPane();
        form.setHgap(12); form.setVgap(8);
        form.addRow(0, fLbl("Name"),           trainerName,  nameErr);
        form.addRow(1, fLbl("Phone"),          trainerPhone, phoneErr);
        form.addRow(2, fLbl("Specialization"), specBox,      new Label(""));
        form.setPadding(new Insets(10));

        addBtn.setOnAction(e -> {
            String ne = Validator.getNameError(trainerName.getText());
            String pe = Validator.getPhoneError(trainerPhone.getText());
            nameErr.setText(ne != null ? " " + ne : "");
            phoneErr.setText(pe != null ? " " + pe : "");
            if (ne != null || pe != null || specBox.getValue() == null) {
                msg.setStyle("-fx-text-fill:#c0392b;");
                msg.setText(specBox.getValue() == null ? " Select specialization." : " Fix errors above.");
                return;
            }
            GymService.addTrainer(new Trainer(IDGenerator.nextTrainerId(),
                    trainerName.getText().trim(), trainerPhone.getText().trim(), specBox.getValue()));
            trainerObs.setAll(GymService.getTrainers());
            trainerPick.setItems(FXCollections.observableArrayList(GymService.getTrainers()));
            msg.setStyle("-fx-text-fill:#1a7a4a;"); msg.setText(" Trainer added.");
            trainerName.clear(); trainerPhone.clear(); specBox.setValue(null);
        });

        removeBtn.setOnAction(e -> {
            Trainer sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) {
                msg.setStyle("-fx-text-fill:#c0392b;"); msg.setText(" Select a trainer first."); return;
            }
            GymService.removeTrainer(sel);
            trainerObs.setAll(GymService.getTrainers());
            trainerPick.setItems(FXCollections.observableArrayList(GymService.getTrainers()));
            msg.setStyle("-fx-text-fill:#1a7a4a;"); msg.setText(" Trainer removed.");
        });

        assignBtn.setOnAction(e -> {
            Trainer t = trainerPick.getValue();
            Member  m = memberPick.getValue();
            if (t == null || m == null) {
                msg.setStyle("-fx-text-fill:#c0392b;"); msg.setText(" Select both trainer and member."); return;
            }
            GymService.assignTrainer(t.getTrainerId(), m.getId() + " - " + m.getName());
            trainerObs.setAll(GymService.getTrainers());
            msg.setStyle("-fx-text-fill:#1a7a4a;");
            msg.setText(" " + t.getName() + " assigned to " + m.getName());
        });

        HBox assignRow = new HBox(10, trainerPick, memberPick, assignBtn);
        assignRow.setAlignment(Pos.CENTER_LEFT);

        VBox formCard = new VBox(10, title, form,
                new HBox(10, addBtn, removeBtn), sep(),
                assignTitle, assignRow, msg);
        formCard.getStyleClass().add("form-card");
        formCard.setPadding(new Insets(16));

        VBox layout = new VBox(12, formCard, table);
        layout.setPadding(new Insets(16));
        layout.setStyle("-fx-background-color:#e8f4fd;");
        VBox.setVgrow(table, Priority.ALWAYS);

        return makeTab("  Trainers  ", scrollPane(layout));
    }

    // ═══════════════════════════════════════════════════════
    // HELPERS
    // ═══════════════════════════════════════════════════════
    private void refreshAll() {
        memberObs.setAll(GymService.getMembers());
        attendObs.setAll(GymService.getTodayAttendance());
        paymentObs.setAll(GymService.getPayments());
        trainerObs.setAll(GymService.getTrainers());
        if (statTotal   != null) statTotal.setText(String.valueOf(GymService.getTotalMembers()));
        if (statActive  != null) statActive.setText(String.valueOf(GymService.getActiveCount()));
        if (statToday   != null) statToday.setText(String.valueOf(GymService.getTodayCheckIns()));
        if (statRevenue != null) statRevenue.setText("Rs." + String.format("%.0f", GymService.getTotalRevenue()));
    }

    private Tab makeTab(String text, javafx.scene.Node content) {
        Tab t = new Tab(text, content);
        t.setClosable(false);
        return t;
    }

    private TextField field(String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        f.getStyleClass().add("text-field");
        f.setPrefWidth(240);
        return f;
    }

    private Label fLbl(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("label");
        l.setMinWidth(90);
        return l;
    }

    private Label errLbl() {
        Label l = new Label("");
        l.getStyleClass().add("label-error");
        l.setMinWidth(200);
        return l;
    }

    private Button btn(String text, String styleClass) {
        Button b = new Button(text);
        b.getStyleClass().add(styleClass);
        return b;
    }

    private <T> TableColumn<T, String> strCol(String heading, String property) {
        TableColumn<T, String> col = new TableColumn<>(heading);
        col.setCellValueFactory(new PropertyValueFactory<>(property));
        return col;
    }

    private Separator sep() {
        Separator s = new Separator();
        s.getStyleClass().add("separator");
        return s;
    }

    private ScrollPane scrollPane(javafx.scene.Node content) {
        ScrollPane sp = new ScrollPane(content);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color:#e8f4fd;-fx-background:#e8f4fd;");
        return sp;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
