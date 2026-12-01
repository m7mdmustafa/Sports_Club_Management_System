package com.cse.sportsclub.ui;

import com.cse.sportsclub.model.Payment;
import com.cse.sportsclub.model.User;
import com.cse.sportsclub.service.ClubManager;
import com.cse.sportsclub.service.PersistenceService;

import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Landing screen: key indicators, subscriptions per activity and latest receipts. */
public class DashboardView extends BaseScreen {

    private final HBox statRow = new HBox(14);
    private final BarChart<String, Number> chart;
    private final NumberAxis yAxis;
    private final TableView<Payment> recent = new TableView<>();

    public DashboardView(ClubManager club, PersistenceService store, User session) {
        super(club, store, session, "Dashboard",
                "A live snapshot of the club on " + LocalDate.now());

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setTickLabelRotation(-20);
        NumberAxis yAxis = new NumberAxis();
        yAxis.setMinorTickVisible(false);
        yAxis.setTickUnit(1);
        yAxis.setForceZeroInRange(true);
        yAxis.setAutoRanging(false);
        yAxis.setLowerBound(0);
        yAxis.setUpperBound(4);
        this.yAxis = yAxis;
        chart = new BarChart<>(xAxis, yAxis);
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setCategoryGap(18);
        chart.setBarGap(4);

        recent.getColumns().addAll(
                TableUtils.text("Receipt", Payment::getPaymentId, 90),
                TableUtils.text("Member", Payment::getMemberName, 170),
                TableUtils.text("Method", p -> p.getMethod().getLabel(), 110),
                TableUtils.text("Amount", p -> UiKit.money(p.getAmount()), 130));
        recent.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        init();
    }

    @Override
    protected void buildContent() {
        statRow.setAlignment(Pos.CENTER_LEFT);
        statRow.getChildren().addAll(
                statCard("Active members", false),
                statCard("Coaches", false),
                statCard("Activities", true),
                statCard("Subscriptions", true),
                statCard("Revenue", true),
                statCard("Outstanding", false));

        VBox chartCard = new VBox(10, sectionTitle("Subscriptions per activity"), chart);
        chartCard.getStyleClass().add("card");
        VBox.setVgrow(chart, Priority.ALWAYS);
        chartCard.setMaxWidth(Double.MAX_VALUE);

        VBox tableCard = new VBox(10, sectionTitle("Latest payments"), recent);
        tableCard.getStyleClass().add("card");
        tableCard.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(recent, Priority.ALWAYS);

        HBox columns = new HBox(14, chartCard, tableCard);
        HBox.setHgrow(chartCard, Priority.ALWAYS);
        HBox.setHgrow(tableCard, Priority.ALWAYS);
        VBox.setVgrow(columns, Priority.ALWAYS);

        getChildren().addAll(statRow, columns);
    }

    private VBox statCard(String label, boolean accent) {
        Label valueLabel = new Label("0");
        valueLabel.getStyleClass().add("stat-value");
        if (accent) {
            valueLabel.getStyleClass().add("stat-accent");
        }
        Label caption = new Label(label);
        caption.getStyleClass().add("stat-label");
        VBox card = new VBox(2, valueLabel, caption);
        card.getStyleClass().add("stat-card");
        card.setUserData(label);
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    private void setStat(String label, String value) {
        for (javafx.scene.Node node : statRow.getChildren()) {
            if (node instanceof VBox card && label.equals(card.getUserData())) {
                ((Label) card.getChildren().get(0)).setText(value);
            }
        }
    }

    @Override
    public void refresh() {
        setStat("Active members", String.valueOf(club.countActiveMembers()));
        setStat("Coaches", String.valueOf(club.getCoaches().size()));
        setStat("Activities", String.valueOf(club.getActivities().size()));
        setStat("Subscriptions", String.valueOf(club.countActiveEnrollments()));
        setStat("Revenue", UiKit.money(club.totalRevenue()));
        setStat("Outstanding", UiKit.money(club.outstandingBalance()));

        chart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        Map<String, Long> stats = club.enrollmentsByActivity();
        for (Map.Entry<String, Long> entry : stats.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }
        chart.getData().add(series);

        long peak = 1;
        for (Long value : stats.values()) {
            peak = Math.max(peak, value);
        }
        yAxis.setLowerBound(0);
        yAxis.setUpperBound(peak + 2);
        yAxis.setTickUnit(peak + 2 <= 6 ? 1 : Math.ceil((peak + 2) / 6.0));

        List<Payment> payments = club.getPaymentsSorted();
        recent.getItems().setAll(payments.size() > 8 ? payments.subList(0, 8) : payments);
    }
}
