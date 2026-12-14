package org.example.demo.Controller;

public final class chamtuong {

    private chamtuong() {}

    // Tính tọa độ mới khi rắn đi xuyên qua 4 cạnh bàn cờ
    public static int[] xuyenTuong(int x, int y, int cols, int rows) {
        int nx = (x % cols + cols) % cols;
        int ny = (y % rows + rows) % rows;
        return new int[]{nx, ny};
    }
}