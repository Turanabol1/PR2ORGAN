package com.organdonor.presentation.view;

import com.organdonor.business.dto.DonorDto;
import com.organdonor.business.service.ExportService;
import com.organdonor.config.ServiceLocator;
import com.organdonor.data.entity.MedicalInstitution;
import com.organdonor.data.repository.MedicalInstitutionRepository;
import com.organdonor.presentation.viewmodel.DonorViewModel;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

public class MainView {

    private static final Logger log = LoggerFactory.getLogger(MainView.class);

    private final Stage          primaryStage;
    private final String         username;
    private final DonorViewModel donorViewModel;
    private final BorderPane     root;

    
    private final StackPane      contentArea = new StackPane();
    private Button               activeNavBtn;

    
    private TableView<DonorDto>  donorTable;

    
    private Label lblActive, lblDeceased, lblInactive, lblTotal;

    public MainView(Stage primaryStage, String username) {
        this.primaryStage   = primaryStage;
        this.username       = username;
        this.donorViewModel = new DonorViewModel();
        this.root           = buildLayout();
    }

    public BorderPane getRoot() { return root; }

    
    
    

    private BorderPane buildLayout() {
        BorderPane bp = new BorderPane();
        bp.setTop(buildTopBar());
        bp.setLeft(buildSidebar());
        bp.setCenter(contentArea);
        bp.setBottom(buildStatusBar());

        contentArea.getStyleClass().add("content-area");

        
        showDonorsPage();
        return bp;
    }

    
    
    

    private HBox buildTopBar() {
        HBox bar = new HBox();
        bar.setPadding(new Insets(0, 16, 0, 0));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPrefHeight(52);
        bar.getStyleClass().add("top-bar");

        
        VBox titleBox = new VBox(1);
        titleBox.setPadding(new Insets(0, 0, 0, 16));
        titleBox.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("🏥  МІС — Система обліку донорів органів");
        title.getStyleClass().add("app-title");
        Label subtitle = new Label("Medical Information System v1.0");
        subtitle.getStyleClass().add("hospital-label");
        titleBox.getChildren().addAll(title, subtitle);

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        
        Label dateLabel = new Label("📅  " + java.time.LocalDate.now());
        dateLabel.getStyleClass().add("user-label");
        dateLabel.setPadding(new Insets(0, 16, 0, 0));

        
        Label userLabel = new Label("👤  " + username);
        userLabel.getStyleClass().add("user-label");
        userLabel.setPadding(new Insets(0, 16, 0, 0));

        
        Button logoutBtn = new Button("⬅  Вийти");
        logoutBtn.setStyle("-fx-background-color: rgba(255,255,255,0.12); -fx-text-fill: #ffffff;" +
                "-fx-background-radius: 3; -fx-cursor: hand; -fx-font-size: 12px; -fx-padding: 6 12 6 12;");
        logoutBtn.setOnAction(e -> {
            ServiceLocator.getInstance().getAuthService().logout();
            primaryStage.close();
        });

        bar.getChildren().addAll(titleBox, spacer, dateLabel, userLabel, logoutBtn);
        return bar;
    }

    
    
    

    private VBox buildSidebar() {
        VBox sidebar = new VBox(0);
        sidebar.setPrefWidth(220);
        sidebar.getStyleClass().add("sidebar");

        
        Label navTitle = new Label("НАВІГАЦІЯ");
        navTitle.getStyleClass().add("sidebar-title");

        Button btnDonors  = navBtn("👥   Реєстр донорів",   () -> showDonorsPage());
        Button btnOrgans  = navBtn("🫀   Органи",            () -> showOrgansPage());
        Button btnStats   = navBtn("📊   Статистика",        () -> showStatsPage());
        Button btnInst    = navBtn("🏥   Медичні заклади",   () -> showInstitutionsPage());

        activeNavBtn = btnDonors;
        btnDonors.getStyleClass().add("sidebar-btn-active");

        
        Pane sep = new Pane();
        sep.setPrefHeight(1);
        sep.getStyleClass().add("sidebar-separator");

        Label statTitle = new Label("СТАТИСТИКА");
        statTitle.getStyleClass().add("sidebar-title");

        
        lblActive   = new Label("0");
        lblDeceased = new Label("0");
        lblInactive = new Label("0");
        lblTotal    = new Label("0");

        VBox statsBox = new VBox(8,
                miniStatCard("Активних донорів",  lblActive,   "#1a6fc4"),
                miniStatCard("Посмертних",         lblDeceased, "#c0392b"),
                miniStatCard("Неактивних",         lblInactive, "#d4780a"),
                miniStatCard("Всього записів",     lblTotal,    "#1a8a4a")
        );
        statsBox.setPadding(new Insets(8, 12, 8, 12));

        
        bindStats();

        
        VBox bottomSpacer = new VBox();
        VBox.setVgrow(bottomSpacer, Priority.ALWAYS);

        
        Label version = new Label("МІС v1.0.0  •  2026");
        version.setStyle("-fx-text-fill: #5a8ab8; -fx-font-size: 10px; -fx-padding: 8;");
        version.setAlignment(Pos.CENTER);

        sidebar.getChildren().addAll(
                navTitle,
                btnDonors, btnOrgans, btnStats, btnInst,
                sep,
                statTitle,
                statsBox,
                bottomSpacer,
                version
        );

        return sidebar;
    }

    private Button navBtn(String text, Runnable action) {
        Button btn = new Button(text);
        btn.getStyleClass().add("sidebar-btn");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setOnAction(e -> {
            if (activeNavBtn != null) {
                activeNavBtn.getStyleClass().remove("sidebar-btn-active");
            }
            btn.getStyleClass().add("sidebar-btn-active");
            activeNavBtn = btn;
            action.run();
        });
        return btn;
    }

    private VBox miniStatCard(String label, Label valueLabel, String color) {
        VBox card = new VBox(2);
        card.setStyle("-fx-background-color: " + color + "22; -fx-background-radius: 4;" +
                "-fx-border-color: " + color + "44; -fx-border-radius: 4; -fx-padding: 8 10 8 10;");
        valueLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 10px; -fx-text-fill: #5a7a9a;");
        card.getChildren().addAll(valueLabel, lbl);
        return card;
    }

    private void bindStats() {
        donorViewModel.statActiveProperty().addListener((o, ov, nv) ->
                Platform.runLater(() -> lblActive.setText(nv.toString())));
        donorViewModel.statDeceasedProperty().addListener((o, ov, nv) ->
                Platform.runLater(() -> lblDeceased.setText(nv.toString())));
        donorViewModel.statInactiveProperty().addListener((o, ov, nv) ->
                Platform.runLater(() -> lblInactive.setText(nv.toString())));
        donorViewModel.statTotalProperty().addListener((o, ov, nv) ->
                Platform.runLater(() -> lblTotal.setText(nv.toString())));
        donorViewModel.loadDonors();
    }

    
    
    

    private void showDonorsPage()      { contentArea.getChildren().setAll(buildDonorsPage()); }
    private void showOrgansPage()      { contentArea.getChildren().setAll(new OrganView().getRoot()); }
    private void showStatsPage()       { contentArea.getChildren().setAll(new StatisticsView().getRoot()); }
    private void showInstitutionsPage(){ contentArea.getChildren().setAll(new InstitutionView().getRoot()); }

    
    
    

    private BorderPane buildDonorsPage() {
        BorderPane page = new BorderPane();

        
        HBox header = new HBox(12);
        header.getStyleClass().add("page-header");
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(2);
        Label pageTitle = new Label("Реєстр донорів органів");
        pageTitle.getStyleClass().add("page-title");
        Label breadcrumb = new Label("Головна  ›  Реєстр донорів");
        breadcrumb.getStyleClass().add("breadcrumb");
        titleBox.getChildren().addAll(pageTitle, breadcrumb);

        HBox spacer1 = new HBox(); HBox.setHgrow(spacer1, Priority.ALWAYS);

        
        TextField searchField = new TextField();
        searchField.setPromptText("🔍  Пошук за ім'ям, прізвищем, телефоном...");
        searchField.setPrefWidth(300);
        searchField.setPrefHeight(34);
        searchField.getStyleClass().add("search-bar");
        searchField.textProperty().bindBidirectional(donorViewModel.searchQueryProperty());
        searchField.setOnAction(e -> donorViewModel.search());

        Button searchBtn = new Button("Пошук");
        searchBtn.getStyleClass().add("btn-primary");
        searchBtn.setPrefHeight(34);
        searchBtn.setOnAction(e -> donorViewModel.search());

        header.getChildren().addAll(titleBox, spacer1, searchField, searchBtn);
        page.setTop(header);

        
        HBox toolbar = new HBox(8);
        toolbar.getStyleClass().add("action-toolbar");
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(8, 16, 8, 16));

        Button addBtn      = toolBtn("➕  Новий донор",      "btn-success");
        Button editBtn     = toolBtn("✏️  Редагувати",       "btn-primary");
        Button deleteBtn   = toolBtn("🗑️  Видалити",         "btn-danger");

        Pane sep = new Pane(); sep.setPrefWidth(12);

        Button exportCsvBtn = toolBtn("📄  Експорт CSV",    "btn-secondary");
        Button exportTxtBtn = toolBtn("📋  Звіт TXT",       "btn-secondary");

        HBox spacer2 = new HBox(); HBox.setHgrow(spacer2, Priority.ALWAYS);

        
        Label btLbl = new Label("Кров:");
        btLbl.setStyle("-fx-text-fill: #4a6a8a; -fx-font-size: 12px;");
        ComboBox<String> bloodCb = new ComboBox<>(FXCollections.observableArrayList(
                "Усі","A+","A-","B+","B-","AB+","AB-","O+","O-"));
        bloodCb.setValue("Усі");
        bloodCb.setPrefHeight(32);
        bloodCb.valueProperty().bindBidirectional(donorViewModel.filterBloodTypeProperty());
        bloodCb.setOnAction(e -> donorViewModel.loadDonors());

        Label stLbl = new Label("Статус:");
        stLbl.setStyle("-fx-text-fill: #4a6a8a; -fx-font-size: 12px;");
        ComboBox<String> statusCb = new ComboBox<>(FXCollections.observableArrayList(
                "Усі","ACTIVE","DECEASED","INACTIVE"));
        statusCb.setValue("Усі");
        statusCb.setPrefHeight(32);
        statusCb.valueProperty().bindBidirectional(donorViewModel.filterStatusProperty());
        statusCb.setOnAction(e -> donorViewModel.loadDonors());

        Button resetBtn = toolBtn("✖  Скинути", "btn-secondary");
        resetBtn.setOnAction(e -> {
            bloodCb.setValue("Усі"); statusCb.setValue("Усі");
            donorViewModel.filterBloodTypeProperty().set("Усі");
            donorViewModel.filterStatusProperty().set("Усі");
            donorViewModel.loadDonors();
        });

        Button refreshBtn = toolBtn("🔄", "btn-icon");
        refreshBtn.setTooltip(new Tooltip("Оновити список"));
        refreshBtn.setOnAction(e -> donorViewModel.loadDonors());

        toolbar.getChildren().addAll(
                addBtn, editBtn, deleteBtn, sep,
                exportCsvBtn, exportTxtBtn,
                spacer2,
                btLbl, bloodCb, stLbl, statusCb, resetBtn, refreshBtn
        );

        
        Label errLbl = new Label();
        errLbl.getStyleClass().add("error-label");
        errLbl.setWrapText(true);
        errLbl.textProperty().bind(donorViewModel.errorMessageProperty());
        errLbl.visibleProperty().bind(donorViewModel.errorMessageProperty().isNotEmpty());
        errLbl.setStyle("-fx-padding: 4 16 0 16;");

        Label okLbl = new Label();
        okLbl.getStyleClass().add("success-label");
        okLbl.textProperty().bind(donorViewModel.successMessageProperty());
        okLbl.visibleProperty().bind(donorViewModel.successMessageProperty().isNotEmpty());
        okLbl.setStyle("-fx-padding: 4 16 0 16;");

        
        donorTable = buildDonorTable();

        VBox center = new VBox(0, toolbar, errLbl, okLbl, donorTable);
        VBox.setVgrow(donorTable, Priority.ALWAYS);
        page.setCenter(center);

        
        addBtn.setOnAction(e -> showDonorForm(null));
        editBtn.setOnAction(e -> {
            DonorDto sel = donorViewModel.selectedDonorProperty().get();
            if (sel == null) { alert("Виберіть донора для редагування"); return; }
            showDonorForm(sel);
        });
        deleteBtn.setOnAction(e -> {
            DonorDto sel = donorViewModel.selectedDonorProperty().get();
            if (sel == null) { alert("Виберіть донора для видалення"); return; }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Видалити донора " + sel.getFullName() + "?", ButtonType.YES, ButtonType.NO);
            confirm.showAndWait().ifPresent(btn -> {
                if (btn == ButtonType.YES) donorViewModel.deleteSelected();
            });
        });
        exportCsvBtn.setOnAction(e -> exportDonors("csv"));
        exportTxtBtn.setOnAction(e -> exportDonors("txt"));

        return page;
    }

    @SuppressWarnings("unchecked")
    private TableView<DonorDto> buildDonorTable() {
        TableView<DonorDto> t = new TableView<>(donorViewModel.getDonors());
        t.setPlaceholder(new Label("Донорів не знайдено"));
        t.getStyleClass().add("medical-table");
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        
        TableColumn<DonorDto, Integer> idCol   = col("№",         "id",              45);
        TableColumn<DonorDto, String>  fnCol   = col("Ім'я",      "firstName",       110);
        TableColumn<DonorDto, String>  lnCol   = col("Прізвище",  "lastName",        130);
        TableColumn<DonorDto, String>  bCol    = col("Група крові","bloodType",       90);
        TableColumn<DonorDto, String>  gCol    = col("Стать",     "gender",          80);
        TableColumn<DonorDto, String>  phoneCol= col("Телефон",   "phone",           130);
        TableColumn<DonorDto, String>  instCol = col("Заклад",    "institutionName", 200);

        
        TableColumn<DonorDto, String> bdCol = new TableColumn<>("Дата нар.");
        bdCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getBirthDate() != null ? c.getValue().getBirthDate().toString() : ""));
        bdCol.setPrefWidth(100);

        
        TableColumn<DonorDto, String> statusCol = new TableColumn<>("Статус");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(100);
        statusCol.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                switch (item) {
                    case "ACTIVE"   -> { setText("● Активний");   setStyle("-fx-text-fill: #1a8a4a; -fx-font-weight: bold; -fx-font-size: 12px;"); }
                    case "DECEASED" -> { setText("● Помер");      setStyle("-fx-text-fill: #c0392b; -fx-font-weight: bold; -fx-font-size: 12px;"); }
                    case "INACTIVE" -> { setText("● Неактивний"); setStyle("-fx-text-fill: #d4780a; -fx-font-size: 12px;"); }
                    default         -> { setText(item); setStyle(""); }
                }
            }
        });

        t.getColumns().addAll(idCol, lnCol, fnCol, bdCol, bCol, gCol, phoneCol, statusCol, instCol);

        t.getSelectionModel().selectedItemProperty().addListener((obs, ov, nv) ->
                donorViewModel.selectedDonorProperty().set(nv));
        t.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && donorViewModel.selectedDonorProperty().get() != null)
                showDonorForm(donorViewModel.selectedDonorProperty().get());
        });

        return t;
    }

    
    
    

    private HBox buildStatusBar() {
        HBox bar = new HBox(20);
        bar.getStyleClass().add("status-bar");
        bar.setAlignment(Pos.CENTER_LEFT);

        Label statusLbl = new Label("✔  Система готова до роботи");
        statusLbl.getStyleClass().add("status-bar-label");

        Label connLbl = new Label("🗄  SQLite: organ_donor.db");
        connLbl.getStyleClass().add("status-bar-label");

        HBox spacer = new HBox(); HBox.setHgrow(spacer, Priority.ALWAYS);

        Label userLbl = new Label("Користувач: " + username);
        userLbl.getStyleClass().add("status-bar-label");

        donorViewModel.loadingProperty().addListener((o, ov, nv) ->
                Platform.runLater(() -> statusLbl.setText(nv ? "⏳  Завантаження..." : "✔  Система готова")));

        bar.getChildren().addAll(statusLbl, connLbl, spacer, userLbl);
        return bar;
    }

    
    
    

    private void showDonorForm(DonorDto existing) {
        Dialog<DonorDto> dlg = new Dialog<>();
        dlg.setTitle(existing == null ? "Реєстрація нового донора" : "Редагування картки донора");
        dlg.setHeaderText(existing == null
                ? "Заповніть дані нового донора"
                : "Картка донора: " + existing.getFullName());
        dlg.getDialogPane().setPrefWidth(540);

        ButtonType saveType = new ButtonType("💾  Зберегти", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        
        Node saveBtn = dlg.getDialogPane().lookupButton(saveType);
        saveBtn.setStyle("-fx-background-color: #1a6fc4; -fx-text-fill: white; -fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 10, 20));

        
        TextField fnField    = formField(g(existing, DonorDto::getFirstName));
        TextField lnField    = formField(g(existing, DonorDto::getLastName));
        DatePicker dpField   = new DatePicker(existing != null ? existing.getBirthDate() : null);
        dpField.setPrefWidth(280); dpField.setPrefHeight(32);

        ComboBox<String> genderCb = formCombo("MALE","FEMALE");
        genderCb.setValue(existing != null && existing.getGender() != null ? existing.getGender() : "MALE");

        ComboBox<String> bloodCb = formCombo("A+","A-","B+","B-","AB+","AB-","O+","O-");
        bloodCb.setValue(existing != null && existing.getBloodType() != null ? existing.getBloodType() : "A+");

        TextField phoneField = formField(g(existing, DonorDto::getPhone));
        TextField emailField = formField(g(existing, DonorDto::getEmail));
        TextField addrField  = formField(g(existing, DonorDto::getAddress));
        addrField.setPrefWidth(400);

        List<MedicalInstitution> insts = ServiceLocator.getInstance().getInstitutionRepository().findAll();
        ComboBox<MedicalInstitution> instCb = new ComboBox<>(FXCollections.observableArrayList(insts));
        instCb.setPrefWidth(280); instCb.setPrefHeight(32);
        if (existing != null && existing.getInstitutionId() != null)
            insts.stream().filter(i -> i.getId().equals(existing.getInstitutionId()))
                    .findFirst().ifPresent(instCb::setValue);

        ComboBox<String> statusCb = formCombo("ACTIVE","DECEASED","INACTIVE");
        statusCb.setValue(existing != null && existing.getStatus() != null ? existing.getStatus() : "ACTIVE");

        TextArea notesArea = new TextArea(g(existing, DonorDto::getNotes));
        notesArea.setPrefHeight(60); notesArea.setWrapText(true);

        
        addSectionHeader(grid, "Персональні дані", 0);
        int r = 1;
        addRow(grid, "Прізвище *",       lnField,    "Ім'я *",       fnField,    r++);
        addRow(grid, "Дата народження *", dpField,    "Стать *",      genderCb,   r++);
        addRow(grid, "Група крові *",     bloodCb,    "Статус",       statusCb,   r++);

        addSectionHeader(grid, "Контактна інформація", r++);
        addRow(grid, "Телефон",           phoneField, "Email",        emailField, r++);
        grid.add(fl("Адреса"), 0, r);
        grid.add(addrField, 1, r++, 3, 1);

        addSectionHeader(grid, "Медичний заклад та нотатки", r++);
        grid.add(fl("Заклад"), 0, r);
        grid.add(instCb, 1, r++, 3, 1);
        grid.add(fl("Нотатки"), 0, r);
        grid.add(notesArea, 1, r++, 3, 1);

        dlg.getDialogPane().setContent(grid);

        dlg.setResultConverter(bt -> {
            if (bt != saveType) return null;
            DonorDto dto = new DonorDto();
            if (existing != null) dto.setId(existing.getId());
            dto.setFirstName(fnField.getText());
            dto.setLastName(lnField.getText());
            dto.setBirthDate(dpField.getValue());
            dto.setGender(genderCb.getValue());
            dto.setBloodType(bloodCb.getValue());
            dto.setPhone(phoneField.getText());
            dto.setEmail(emailField.getText());
            dto.setAddress(addrField.getText());
            MedicalInstitution inst = instCb.getValue();
            if (inst != null) { dto.setInstitutionId(inst.getId()); dto.setInstitutionName(inst.getName()); }
            dto.setStatus(statusCb.getValue());
            dto.setNotes(notesArea.getText());
            return dto;
        });

        dlg.showAndWait().ifPresent(dto -> {
            boolean ok = donorViewModel.saveDonor(dto);
            if (!ok && !donorViewModel.errorMessageProperty().get().isEmpty())
                alert(donorViewModel.errorMessageProperty().get());
        });
    }

    private void addSectionHeader(GridPane grid, String text, int row) {
        Label lbl = new Label(text.toUpperCase());
        lbl.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #7a9ab8;" +
                "-fx-padding: 8 0 2 0;");
        grid.add(lbl, 0, row, 4, 1);
        Pane line = new Pane();
        line.setStyle("-fx-background-color: #d0dce8; -fx-pref-height: 1;");
        line.setMaxWidth(Double.MAX_VALUE);
        GridPane.setColumnSpan(line, 4);
        grid.add(line, 0, row);
    }

    private void addRow(GridPane grid, String l1, Node n1, String l2, Node n2, int row) {
        grid.add(fl(l1), 0, row);
        grid.add(n1,     1, row);
        grid.add(fl(l2), 2, row);
        grid.add(n2,     3, row);
    }

    
    
    

    private void exportDonors(String format) {
        ExportService exportService = ServiceLocator.getInstance().getExportService();
        List<DonorDto> donors = donorViewModel.getDonors();
        if (donors.isEmpty()) { alert("Немає даних для експорту"); return; }

        FileChooser fc = new FileChooser();
        fc.setTitle("Зберегти файл");
        if ("csv".equals(format)) {
            fc.setInitialFileName(exportService.generateFileName("donors", "csv"));
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV (*.csv)", "*.csv"));
        } else {
            fc.setInitialFileName(exportService.generateFileName("report", "txt"));
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("TXT (*.txt)", "*.txt"));
        }

        File file = fc.showSaveDialog(primaryStage);
        if (file == null) return;

        try {
            if ("csv".equals(format)) exportService.exportDonorsToCsv(donors, file.getAbsolutePath());
            else                      exportService.exportDonorsToReport(donors, file.getAbsolutePath());
            new Alert(Alert.AlertType.INFORMATION,
                    "✔  Файл збережено:\n" + file.getAbsolutePath(), ButtonType.OK).showAndWait();
        } catch (Exception ex) {
            alert("Помилка: " + ex.getMessage());
        }
    }

    
    
    

    private <T> TableColumn<DonorDto, T> col(String title, String prop, int w) {
        TableColumn<DonorDto, T> c = new TableColumn<>(title);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        c.setPrefWidth(w);
        return c;
    }

    private Button toolBtn(String text, String style) {
        Button b = new Button(text);
        b.getStyleClass().add(style);
        return b;
    }

    private TextField formField(String text) {
        TextField f = new TextField(text);
        f.setPrefWidth(240); f.setPrefHeight(32);
        return f;
    }

    private ComboBox<String> formCombo(String... items) {
        ComboBox<String> c = new ComboBox<>(FXCollections.observableArrayList(items));
        c.setPrefWidth(240); c.setPrefHeight(32);
        return c;
    }

    private Label fl(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("field-label");
        l.setMinWidth(120);
        return l;
    }

    private String g(DonorDto dto, Function<DonorDto, String> fn) {
        if (dto == null) return "";
        String v = fn.apply(dto);
        return v != null ? v : "";
    }

    private void alert(String msg) {
        new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK).showAndWait();
    }
}
