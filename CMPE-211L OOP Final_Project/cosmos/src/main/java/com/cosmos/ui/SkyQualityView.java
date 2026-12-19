package com.cosmos.ui;

import com.cosmos.calc.SkyQuality;
import com.cosmos.dao.jdbc.JdbcSkyQualityDao;
import com.cosmos.model.*;
import com.cosmos.service.SkyQualityService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

public class SkyQualityView {
    private final User user;
    private final SkyQualityService service = new SkyQualityService(new JdbcSkyQualityDao());
    private final ObservableList<Location> locations = FXCollections.observableArrayList();
    private final TableView<DarkSite> ranking = new TableView<>();
    private final Label msg = new Label();

    public SkyQualityView(User user) { this.user = user; }

    public VBox build() {
        TextField name = new TextField(), lat = new TextField(), lon = new TextField();
        name.setPromptText("Site name"); lat.setPromptText("Latitude"); lon.setPromptText("Longitude");
        Button addLoc = new Button("Add location");
        addLoc.setOnAction(e -> run(() -> {
            service.addLocation(user, name.getText(), Double.parseDouble(lat.getText().trim()), Double.parseDouble(lon.getText().trim()));
            name.clear(); lat.clear(); lon.clear(); msg.setText("Location added.");
        }));

        ComboBox<Location> loc = new ComboBox<>(locations);
        loc.setConverter(new StringConverter<>() {
            @Override public String toString(Location l) { return l == null ? "" : l.name(); }
            @Override public Location fromString(String s) { return null; }
        });
        Spinner<Integer> bortle = new Spinner<>(1, 9, 4);
        TextField sqm = new TextField(); sqm.setPromptText("SQM reading (optional)");
        sqm.textProperty().addListener((o, a, b) -> { // helper: suggest a Bortle class from the SQM value
            try { bortle.getValueFactory().setValue(SkyQuality.bortleFromSqm(Double.parseDouble(b.trim()))); } catch (NumberFormatException ignored) { }
        });
        TextField note = new TextField(); note.setPromptText("Notes (optional)");
        Button addReading = new Button("Add reading");
        addReading.setOnAction(e -> run(() -> {
            Double s = sqm.getText().isBlank() ? null : Double.parseDouble(sqm.getText().trim());
            service.addReading(loc.getValue(), bortle.getValue(), s, note.getText());
            sqm.clear(); note.clear(); msg.setText("Reading saved.");
        }));

        ranking.getColumns().add(col("Site (darkest first)", DarkSite::name));
        ranking.getColumns().add(col("Avg Bortle", d -> String.format("%.1f", d.averageBortle())));
        ranking.getColumns().add(col("Readings", d -> String.valueOf(d.readings())));
        ranking.getColumns().add(col("Naked-eye limit", d -> String.format("mag %.1f", d.nakedEyeLimit())));
        refresh();

        VBox box = new VBox(8, new Label("Add an observing location"), new HBox(8, name, lat, lon, addLoc),
                new Label("Record a sky-quality reading (Bortle 1 = darkest, 9 = inner city)"),
                new HBox(8, loc, new Label("Bortle"), bortle, sqm, note, addReading), msg,
                new Label("Your dark-site ranking"), ranking);
        box.setPadding(new Insets(10));
        VBox.setVgrow(ranking, Priority.ALWAYS);
        return box;
    }

    private interface Action { void run() throws Exception; }
    private void run(Action a) {
        try { a.run(); refresh(); }
        catch (NumberFormatException ex) { msg.setText("Enter valid numbers."); }
        catch (Exception ex) { msg.setText(ex.getMessage()); }
    }

    private void refresh() {
        try { locations.setAll(service.locations(user)); ranking.getItems().setAll(service.ranking(user)); }
        catch (Exception ex) { msg.setText("Database error: " + ex.getMessage()); }
    }

    private static TableColumn<DarkSite, String> col(String title, java.util.function.Function<DarkSite, String> f) {
        TableColumn<DarkSite, String> c = new TableColumn<>(title);
        c.setCellValueFactory(d -> new SimpleStringProperty(f.apply(d.getValue())));
        return c;
    }
}
