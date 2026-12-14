package org.example.demo.ui;

import javafx.collections.FXCollections;
import javafx.scene.control.ComboBox;
import org.example.demo.Controller.tocdoran;

public final class dokho {

    public static final int COLS = 25;
    public static final int ROWS = 25;
    public static final int DEFAULT_INDEX = 1; // Trung bình

    private static final String[] TEN = {
            "Dễ | " + tocdoran.TEN[0],
            "Trung bình | " + tocdoran.TEN[1],
            "Khó | " + tocdoran.TEN[2]
    };

    private final ComboBox<String> box;

    public dokho(ComboBox<String> box) {
        this.box = box;
        box.setItems(FXCollections.observableArrayList(TEN));
        box.getSelectionModel().select(DEFAULT_INDEX);
    }

    public int selected() {
        int i = box.getSelectionModel().getSelectedIndex();
        return i < 0 ? DEFAULT_INDEX : i;
    }

    public void onChange(Runnable r) {
        box.setOnAction(e -> r.run());
    }

    public void setEnabled(boolean enabled) {
        box.setDisable(!enabled);
    }

    // Trả về bàn cờ trống hoàn toàn (không có tường cản bên trong)
    public boolean[][] buildMap() {
        return new boolean[ROWS][COLS];
    }
}