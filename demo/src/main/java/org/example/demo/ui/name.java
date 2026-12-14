package org.example.demo.ui;

public final class name {

    private int count;

    // Tạo tên người chơi mới: Player 1, Player 2, ...
    public String next() {
        count++;
        return current();
    }

    public String current() {
        return count == 0 ? "" : "Player " + count;
    }
}