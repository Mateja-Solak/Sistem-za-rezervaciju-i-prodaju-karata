package org.example.ui;

public class ComboItem {
    public final int id;
    public final String text;

    public ComboItem(int id, String text) {
        this.id = id;
        this.text = text;
    }

    @Override
    public String toString() {
        return text;
    }
}
