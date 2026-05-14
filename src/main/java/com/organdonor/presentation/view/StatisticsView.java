package com.organdonor.presentation.view;

import com.organdonor.business.service.DonorService;
import com.organdonor.config.ServiceLocator;
import com.organdonor.presentation.viewmodel.OrganViewModel;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.List;

public class StatisticsView {

    private final VBox root;
    private final OrganViewModel organViewModel;
    private final DonorService   donorService;

    public StatisticsView() {
        this.organViewModel = new OrganViewModel();
        this.donorService   = ServiceLocator.getInstance().getDonorService();
        this.root           = buildLayout();
    }

    public VBox getRoot() { return root; }

    private VBox buildLayout() {
        VBox vbox = new VBox(20);
        vbox.setPadding(new Insets(20));
        vbox.getStyleClass().add("center-panel");

        Label title = new Label("📊 Статистика та звіти");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Button refreshBtn = new Button("🔄 Оновити");
        refreshBtn.getStyleClass().add("secondary-button");
        refreshBtn.setOnAction(e -> refresh(vbox));

        HBox header = new HBox(16, title, refreshBtn);
        header.setAlignment(Pos.CENTER_LEFT);

        vbox.getChildren().add(header);

        
        vbox.getChildren().add(buildSummaryCards());

        
        HBox tables = new HBox(20);
        tables.getChildren().addAll(buildOrganStatsPanel(), buildBloodTypePanel());
        HBox.setHgrow(tables.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(tables.getChildren().get(1), Priority.ALWAYS);
        vbox.getChildren().add(tables);

        
        vbox.getChildren().add(buildOrganBarChart());

        return vbox;
    }

    private void refresh(VBox vbox) {
        organViewModel.loadStatistics();
        vbox.getChildren().clear();

        Label title = new Label("📊 Статистика та звіти");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        Button refreshBtn = new Button("🔄 Оновити");
        refreshBtn.getStyleClass().add("secondary-button");
        refreshBtn.setOnAction(e -> refresh(vbox));
        HBox header = new HBox(16, title, refreshBtn);
        header.setAlignment(Pos.CENTER_LEFT);
        vbox.getChildren().add(header);
        vbox.getChildren().add(buildSummaryCards());
        HBox tables = new HBox(20);
        tables.getChildren().addAll(buildOrganStatsPanel(), buildBloodTypePanel());
        HBox.setHgrow(tables.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(tables.getChildren().get(1), Priority.ALWAYS);
        vbox.getChildren().add(tables);
        vbox.getChildren().add(buildOrganBarChart());
    }

    

    private HBox buildSummaryCards() {
        HBox row = new HBox(16);

        DonorService.DonorStatistics stats = donorService.getStatistics();
        long availableOrgans = organViewModel.getOrgans().stream()
                .filter(o -> o.getStatus() == com.organdonor.data.entity.DonorOrgan.Status.AVAILABLE)
                .count();
        long transplanted = organViewModel.getOrgans().stream()
                .filter(o -> o.getStatus() == com.organdonor.data.entity.DonorOrgan.Status.TRANSPLANTED)
                .count();

        row.getChildren().addAll(
                summaryCard("👥 Активних донорів",  String.valueOf(stats.totalActive()),   "#27ae60"),
                summaryCard("💀 Посмертних",         String.valueOf(stats.totalDeceased()), "#e74c3c"),
                summaryCard("🫀 Доступно органів",   String.valueOf(availableOrgans),        "#2980b9"),
                summaryCard("✅ Трансплантовано",    String.valueOf(transplanted),            "#8e44ad")
        );

        row.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));
        return row;
    }

    private VBox summaryCard(String label, String value, String color) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(16));
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 10;" +
                "-fx-border-color: " + color + "; -fx-border-radius: 10; -fx-border-width: 2;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 8, 0, 0, 2);");

        Label valLabel = new Label(value);
        valLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");

        Label nameLabel = new Label(label);
        nameLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d; -fx-text-alignment: center;");
        nameLabel.setWrapText(true);

        card.getChildren().addAll(valLabel, nameLabel);
        return card;
    }

    

    @SuppressWarnings("unchecked")
    private VBox buildOrganStatsPanel() {
        VBox panel = buildPanel("🫀 Статистика по органах");

        TableView<String[]> t = new TableView<>();
        t.getStyleClass().add("data-table");
        t.setPrefHeight(240);
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        t.getColumns().addAll(
                strCol(t, "Тип органу",      0, 130),
                strCol(t, "Доступно",         1, 80),
                strCol(t, "Трансплантовано",  2, 110),
                strCol(t, "Прострочено",      3, 90),
                strCol(t, "Відхилено",        4, 80)
        );

        t.getItems().setAll(organViewModel.getOrganStats());
        panel.getChildren().add(t);
        VBox.setVgrow(t, Priority.ALWAYS);
        return panel;
    }

    @SuppressWarnings("unchecked")
    private VBox buildBloodTypePanel() {
        VBox panel = buildPanel("🩸 Активні донори за групою крові");

        TableView<String[]> t = new TableView<>();
        t.getStyleClass().add("data-table");
        t.setPrefHeight(240);
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<String[], String> bloodCol = strCol(t, "Група крові", 0, 120);
        
        TableColumn<String[], String> countCol = strCol(t, "Кількість", 1, 100);
        countCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); setText(null); return; }
                int val = 0;
                try { val = Integer.parseInt(item); } catch (Exception ignored) {}
                HBox hb = new HBox(8);
                hb.setAlignment(Pos.CENTER_LEFT);
                Rectangle bar = new Rectangle(val * 18, 14, Color.web("#3498db"));
                bar.setArcWidth(4); bar.setArcHeight(4);
                Label lbl = new Label(item);
                lbl.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
                hb.getChildren().addAll(bar, lbl);
                setGraphic(hb);
                setText(null);
            }
        });

        t.getColumns().addAll(bloodCol, countCol);
        t.getItems().setAll(organViewModel.getBloodTypeStats());
        panel.getChildren().add(t);
        VBox.setVgrow(t, Priority.ALWAYS);
        return panel;
    }

    

    private VBox buildOrganBarChart() {
        VBox panel = buildPanel("📈 Доступних органів по типу");

        VBox bars = new VBox(8);
        bars.setPadding(new Insets(8, 0, 0, 0));

        List<String[]> stats = organViewModel.getOrganStats();
        int maxVal = stats.stream()
                .mapToInt(r -> { try { return Integer.parseInt(r[1]); } catch (Exception e) { return 0; } })
                .max().orElse(1);

        for (String[] row : stats) {
            int val = 0;
            try { val = Integer.parseInt(row[1]); } catch (Exception ignored) {}

            HBox barRow = new HBox(10);
            barRow.setAlignment(Pos.CENTER_LEFT);

            Label nameLbl = new Label(row[0]);
            nameLbl.setMinWidth(160);
            nameLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #2c3e50;");

            double ratio = maxVal > 0 ? (double) val / maxVal : 0;
            double barW  = Math.max(4, ratio * 300);

            Rectangle bar = new Rectangle(barW, 22, Color.web("#2980b9"));
            bar.setArcWidth(6); bar.setArcHeight(6);

            Label valLbl = new Label(String.valueOf(val));
            valLbl.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

            barRow.getChildren().addAll(nameLbl, bar, valLbl);
            bars.getChildren().add(barRow);
        }

        if (stats.isEmpty()) {
            bars.getChildren().add(new Label("Даних немає"));
        }

        ScrollPane sp = new ScrollPane(bars);
        sp.setFitToWidth(true);
        sp.setPrefHeight(220);
        sp.setStyle("-fx-background-color: transparent;");

        panel.getChildren().add(sp);
        return panel;
    }

    

    private VBox buildPanel(String title) {
        VBox p = new VBox(10);
        p.setPadding(new Insets(14));
        p.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 8;" +
                "-fx-border-color: #dde3ea; -fx-border-radius: 8;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 6, 0, 0, 2);");
        Label lbl = new Label(title);
        lbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        p.getChildren().add(lbl);
        return p;
    }

    @SuppressWarnings("unchecked")
    private TableColumn<String[], String> strCol(TableView<String[]> t, String title, int idx, int w) {
        TableColumn<String[], String> col = new TableColumn<>(title);
        col.setCellValueFactory(c -> {
            String[] row = c.getValue();
            return new javafx.beans.property.SimpleStringProperty(
                    (row != null && idx < row.length) ? row[idx] : "");
        });
        col.setPrefWidth(w);
        return col;
    }
}
