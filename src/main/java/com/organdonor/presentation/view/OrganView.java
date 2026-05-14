package com.organdonor.presentation.view;

import com.organdonor.business.service.DonorService;
import com.organdonor.business.dto.DonorDto;
import com.organdonor.config.ServiceLocator;
import com.organdonor.data.entity.DonorOrgan;
import com.organdonor.data.entity.DonorOrgan.Status;
import com.organdonor.data.entity.OrganType;
import com.organdonor.presentation.viewmodel.OrganViewModel;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class OrganView {

    private static final Logger log = LoggerFactory.getLogger(OrganView.class);
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final OrganViewModel viewModel;
    private final VBox root;
    private TableView<DonorOrgan> table;

    public OrganView() {
        this.viewModel = new OrganViewModel();
        this.root = buildLayout();
    }

    public VBox getRoot() { return root; }

    private VBox buildLayout() {
        VBox vbox = new VBox(12);
        vbox.setPadding(new Insets(16));
        vbox.getStyleClass().add("center-panel");

        Label title = new Label("🫀 Облік донорства органів");
        title.getStyleClass().add("section-title");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        HBox toolbar = buildToolbar();
        table = buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        HBox messages = buildMessages();

        vbox.getChildren().addAll(title, toolbar, messages, table);
        return vbox;
    }

    private HBox buildToolbar() {
        HBox bar = new HBox(10);
        bar.setAlignment(Pos.CENTER_LEFT);

        
        Label filterLabel = new Label("Статус:");
        filterLabel.getStyleClass().add("field-label");
        ComboBox<String> statusFilter = new ComboBox<>(FXCollections.observableArrayList(
                "Усі", "AVAILABLE", "TRANSPLANTED", "EXPIRED", "REJECTED"
        ));
        statusFilter.setValue("Усі");
        statusFilter.valueProperty().bindBidirectional(viewModel.filterStatusProperty());
        statusFilter.setOnAction(e -> viewModel.loadOrgans());

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addBtn        = new Button("➕ Додати");
        Button editStatusBtn = new Button("🔄 Змінити статус");
        Button deleteBtn     = new Button("🗑️ Видалити");
        Button refreshBtn    = new Button("🔄 Оновити");

        addBtn.getStyleClass().add("primary-button");
        editStatusBtn.getStyleClass().add("secondary-button");
        deleteBtn.getStyleClass().add("danger-button");
        refreshBtn.getStyleClass().add("secondary-button");

        addBtn.setOnAction(e -> showAddDialog());
        editStatusBtn.setOnAction(e -> showChangeStatusDialog());
        deleteBtn.setOnAction(e -> {
            DonorOrgan sel = viewModel.selectedProperty().get();
            if (sel == null) { showAlert("Виберіть запис для видалення"); return; }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Видалити запис " + sel.getOrganTypeName() + " донора " + sel.getDonorFullName() + "?",
                    ButtonType.YES, ButtonType.NO);
            confirm.showAndWait().ifPresent(btn -> {
                if (btn == ButtonType.YES) viewModel.deleteSelected();
            });
        });
        refreshBtn.setOnAction(e -> { viewModel.loadOrgans(); viewModel.loadStatistics(); });

        bar.getChildren().addAll(filterLabel, statusFilter, spacer,
                addBtn, editStatusBtn, deleteBtn, refreshBtn);
        return bar;
    }

    @SuppressWarnings("unchecked")
    private TableView<DonorOrgan> buildTable() {
        TableView<DonorOrgan> t = new TableView<>();
        t.setItems(viewModel.getOrgans());
        t.setPlaceholder(new Label("Записів не знайдено"));
        t.getStyleClass().add("data-table");

        TableColumn<DonorOrgan, Integer> idCol    = simpleCol("ID",      "id",             55);
        TableColumn<DonorOrgan, String>  donorCol = simpleCol("Донор",   "donorFullName",  180);
        TableColumn<DonorOrgan, String>  organCol = simpleCol("Орган",   "organTypeName",  140);
        TableColumn<DonorOrgan, String>  notesCol = simpleCol("Нотатки", "notes",          250);

        
        TableColumn<DonorOrgan, String> dateCol = new TableColumn<>("Дата");
        dateCol.setCellValueFactory(c -> {
            var date = c.getValue().getDonationDate();
            return new javafx.beans.property.SimpleStringProperty(
                    date != null ? date.format(FMT) : "—");
        });
        dateCol.setPrefWidth(140);

        
        TableColumn<DonorOrgan, String> statusCol = new TableColumn<>("Статус");
        statusCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getStatus() != null ? c.getValue().getStatus().name() : ""));
        statusCol.setPrefWidth(110);
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                setStyle(switch (item) {
                    case "AVAILABLE"    -> "-fx-text-fill: #27ae60; -fx-font-weight: bold;";
                    case "TRANSPLANTED" -> "-fx-text-fill: #2980b9; -fx-font-weight: bold;";
                    case "EXPIRED"      -> "-fx-text-fill: #e74c3c;";
                    case "REJECTED"     -> "-fx-text-fill: #95a5a6;";
                    default             -> "";
                });
            }
        });

        t.getColumns().addAll(idCol, donorCol, organCol, dateCol, statusCol, notesCol);
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        t.getSelectionModel().selectedItemProperty().addListener((obs, ov, nv) ->
                viewModel.selectedProperty().set(nv));

        return t;
    }

    private HBox buildMessages() {
        HBox box = new HBox(16);
        Label errLabel = new Label();
        errLabel.getStyleClass().add("error-label");
        errLabel.textProperty().bind(viewModel.errorMessageProperty());
        errLabel.visibleProperty().bind(viewModel.errorMessageProperty().isNotEmpty());

        Label okLabel = new Label();
        okLabel.getStyleClass().add("success-label");
        okLabel.textProperty().bind(viewModel.successMessageProperty());
        okLabel.visibleProperty().bind(viewModel.successMessageProperty().isNotEmpty());

        box.getChildren().addAll(errLabel, okLabel);
        return box;
    }

    

    private void showAddDialog() {
        Dialog<DonorOrgan> dialog = new Dialog<>();
        dialog.setTitle("Додати запис донорства органу");
        dialog.setHeaderText("Оберіть донора, орган та статус");

        ButtonType saveType = new ButtonType("Зберегти", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(20, 120, 10, 10));

        
        DonorService donorSvc = ServiceLocator.getInstance().getDonorService();
        List<DonorDto> allDonors = donorSvc.findAll();
        ComboBox<DonorDto> donorCb = new ComboBox<>(FXCollections.observableArrayList(allDonors));
        donorCb.setMaxWidth(280);
        donorCb.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(DonorDto item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getFullName() + " [" + item.getBloodType() + "]");
            }
        });
        donorCb.setButtonCell(donorCb.getCellFactory().call(null));

        
        ComboBox<OrganType> organCb = new ComboBox<>(viewModel.getOrganTypes());
        organCb.setMaxWidth(280);

        
        ComboBox<String> statusCb = new ComboBox<>(FXCollections.observableArrayList(
                "AVAILABLE", "TRANSPLANTED", "EXPIRED", "REJECTED"));
        statusCb.setValue("AVAILABLE");
        statusCb.setMaxWidth(280);

        TextArea notesArea = new TextArea();
        notesArea.setPromptText("Нотатки...");
        notesArea.setMaxHeight(70);

        grid.add(new Label("Донор *:"),      0, 0); grid.add(donorCb,   1, 0);
        grid.add(new Label("Орган *:"),      0, 1); grid.add(organCb,   1, 1);
        grid.add(new Label("Статус:"),       0, 2); grid.add(statusCb,  1, 2);
        grid.add(new Label("Нотатки:"),      0, 3); grid.add(notesArea, 1, 3);

        dialog.getDialogPane().setContent(grid);

        Node saveBtn = dialog.getDialogPane().lookupButton(saveType);
        saveBtn.setDisable(true);
        donorCb.valueProperty().addListener((o, ov, nv) ->
                saveBtn.setDisable(nv == null || organCb.getValue() == null));
        organCb.valueProperty().addListener((o, ov, nv) ->
                saveBtn.setDisable(donorCb.getValue() == null || nv == null));

        dialog.setResultConverter(bt -> {
            if (bt != saveType) return null;
            DonorDto donor = donorCb.getValue();
            OrganType organ = organCb.getValue();
            if (donor == null || organ == null) return null;
            DonorOrgan d = new DonorOrgan();
            d.setDonorId(donor.getId());
            d.setOrganTypeId(organ.getId());
            d.setStatus(Status.valueOf(statusCb.getValue()));
            d.setNotes(notesArea.getText());
            return d;
        });

        dialog.showAndWait().ifPresent(organ -> viewModel.save(organ));
    }

    private void showChangeStatusDialog() {
        DonorOrgan sel = viewModel.selectedProperty().get();
        if (sel == null) { showAlert("Виберіть запис для зміни статусу"); return; }

        ChoiceDialog<String> dlg = new ChoiceDialog<>(
                sel.getStatus() != null ? sel.getStatus().name() : "AVAILABLE",
                "AVAILABLE", "TRANSPLANTED", "EXPIRED", "REJECTED"
        );
        dlg.setTitle("Змінити статус");
        dlg.setHeaderText("Орган: " + sel.getOrganTypeName() + " | Донор: " + sel.getDonorFullName());
        dlg.setContentText("Новий статус:");

        dlg.showAndWait().ifPresent(newStatus ->
                viewModel.changeStatus(Status.valueOf(newStatus)));
    }

    private <T> TableColumn<DonorOrgan, T> simpleCol(String title, String prop, int w) {
        TableColumn<DonorOrgan, T> col = new TableColumn<>(title);
        col.setCellValueFactory(new PropertyValueFactory<>(prop));
        col.setPrefWidth(w);
        return col;
    }

    private void showAlert(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }
}
