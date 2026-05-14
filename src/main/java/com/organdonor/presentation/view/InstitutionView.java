package com.organdonor.presentation.view;

import com.organdonor.config.ServiceLocator;
import com.organdonor.data.entity.MedicalInstitution;
import com.organdonor.data.repository.MedicalInstitutionRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

public class InstitutionView {

    private final VBox root;
    private final MedicalInstitutionRepository repo;
    private final ObservableList<MedicalInstitution> items = FXCollections.observableArrayList();
    private TableView<MedicalInstitution> table;

    private Label errorLabel   = new Label();
    private Label successLabel = new Label();

    public InstitutionView() {
        this.repo = ServiceLocator.getInstance().getInstitutionRepository();
        this.root = buildLayout();
        loadData();
    }

    public VBox getRoot() { return root; }

    private VBox buildLayout() {
        VBox vbox = new VBox(12);
        vbox.setPadding(new Insets(16));
        vbox.getStyleClass().add("center-panel");

        Label title = new Label("🏥 Медичні заклади");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        HBox toolbar = buildToolbar();
        table = buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        errorLabel.getStyleClass().add("error-label");
        errorLabel.setVisible(false);
        successLabel.getStyleClass().add("success-label");
        successLabel.setVisible(false);

        vbox.getChildren().addAll(title, toolbar, errorLabel, successLabel, table);
        return vbox;
    }

    private HBox buildToolbar() {
        HBox bar = new HBox(10);
        bar.setAlignment(Pos.CENTER_LEFT);

        HBox spacer = new HBox(); HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addBtn    = new Button("➕ Додати");
        Button editBtn   = new Button("✏️ Редагувати");
        Button deleteBtn = new Button("🗑️ Деактивувати");
        Button refreshBtn = new Button("🔄 Оновити");

        addBtn.getStyleClass().add("primary-button");
        editBtn.getStyleClass().add("secondary-button");
        deleteBtn.getStyleClass().add("danger-button");
        refreshBtn.getStyleClass().add("secondary-button");

        addBtn.setOnAction(e -> showForm(null));
        editBtn.setOnAction(e -> {
            MedicalInstitution sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showAlert("Виберіть заклад для редагування"); return; }
            showForm(sel);
        });
        deleteBtn.setOnAction(e -> {
            MedicalInstitution sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showAlert("Виберіть заклад"); return; }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Деактивувати \"" + sel.getName() + "\"?", ButtonType.YES, ButtonType.NO);
            confirm.showAndWait().ifPresent(btn -> {
                if (btn == ButtonType.YES) {
                    repo.deleteById(sel.getId());
                    showSuccess("Заклад деактивовано");
                    loadData();
                }
            });
        });
        refreshBtn.setOnAction(e -> loadData());

        bar.getChildren().addAll(spacer, addBtn, editBtn, deleteBtn, refreshBtn);
        return bar;
    }

    @SuppressWarnings("unchecked")
    private TableView<MedicalInstitution> buildTable() {
        TableView<MedicalInstitution> t = new TableView<>(items);
        t.getStyleClass().add("data-table");
        t.setPlaceholder(new Label("Закладів не знайдено"));
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<MedicalInstitution, Integer> idCol   = col("ID",      "id",      55);
        TableColumn<MedicalInstitution, String>  nameCol = col("Назва",   "name",    280);
        TableColumn<MedicalInstitution, String>  cityCol = col("Місто",   "city",    110);
        TableColumn<MedicalInstitution, String>  addrCol = col("Адреса",  "address", 220);
        TableColumn<MedicalInstitution, String>  phoneCol= col("Телефон", "phone",   140);

        TableColumn<MedicalInstitution, Boolean> activeCol = new TableColumn<>("Активний");
        activeCol.setCellValueFactory(new PropertyValueFactory<>("active"));
        activeCol.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); return; }
                setText(item ? "✅ Так" : "❌ Ні");
                setStyle(item ? "-fx-text-fill: #27ae60;" : "-fx-text-fill: #e74c3c;");
            }
        });
        activeCol.setPrefWidth(90);

        t.getColumns().addAll(idCol, nameCol, cityCol, addrCol, phoneCol, activeCol);
        return t;
    }

    private void showForm(MedicalInstitution existing) {
        Dialog<MedicalInstitution> dlg = new Dialog<>();
        dlg.setTitle(existing == null ? "Додати заклад" : "Редагувати заклад");
        dlg.setHeaderText(existing == null ? "Новий медичний заклад" : "Редагування: " + existing.getName());

        ButtonType saveType = new ButtonType("Зберегти", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(20, 100, 10, 10));

        TextField nameField  = tf(existing != null ? existing.getName()    : "");
        TextField cityField  = tf(existing != null ? existing.getCity()    : "");
        TextField addrField  = tf(existing != null ? existing.getAddress() : "");
        TextField phoneField = tf(existing != null && existing.getPhone() != null ? existing.getPhone() : "");
        TextField emailField = tf(existing != null && existing.getEmail() != null ? existing.getEmail() : "");

        grid.add(new Label("Назва *:"),   0, 0); grid.add(nameField,  1, 0);
        grid.add(new Label("Місто *:"),   0, 1); grid.add(cityField,  1, 1);
        grid.add(new Label("Адреса *:"),  0, 2); grid.add(addrField,  1, 2);
        grid.add(new Label("Телефон:"),   0, 3); grid.add(phoneField, 1, 3);
        grid.add(new Label("Email:"),     0, 4); grid.add(emailField, 1, 4);

        dlg.getDialogPane().setContent(grid);

        Node saveBtn = dlg.getDialogPane().lookupButton(saveType);
        saveBtn.setDisable(existing == null);
        nameField.textProperty().addListener((o, ov, nv) ->
                saveBtn.setDisable(nv.isBlank() || cityField.getText().isBlank()));
        cityField.textProperty().addListener((o, ov, nv) ->
                saveBtn.setDisable(nameField.getText().isBlank() || nv.isBlank()));

        dlg.setResultConverter(bt -> {
            if (bt != saveType) return null;
            MedicalInstitution inst = existing != null ? existing : new MedicalInstitution();
            inst.setName(nameField.getText().trim());
            inst.setCity(cityField.getText().trim());
            inst.setAddress(addrField.getText().trim());
            inst.setPhone(phoneField.getText().trim());
            inst.setEmail(emailField.getText().trim());
            inst.setActive(true);
            return inst;
        });

        dlg.showAndWait().ifPresent(inst -> {
            if (inst.getName().isBlank() || inst.getCity().isBlank()) {
                showError("Заповніть обов'язкові поля"); return;
            }
            repo.save(inst);
            showSuccess("Заклад збережено: " + inst.getName());
            loadData();
        });
    }

    private void loadData() {
        items.setAll(repo.findAll());
    }

    private <T> TableColumn<MedicalInstitution, T> col(String title, String prop, int w) {
        TableColumn<MedicalInstitution, T> c = new TableColumn<>(title);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        c.setPrefWidth(w);
        return c;
    }

    private TextField tf(String text) {
        TextField f = new TextField(text);
        f.setPrefWidth(260);
        return f;
    }

    private void showAlert(String msg) {
        new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK).showAndWait();
    }

    private void showError(String msg) {
        errorLabel.setText(msg); errorLabel.setVisible(true);
        successLabel.setVisible(false);
    }

    private void showSuccess(String msg) {
        successLabel.setText(msg); successLabel.setVisible(true);
        errorLabel.setVisible(false);
    }
}
