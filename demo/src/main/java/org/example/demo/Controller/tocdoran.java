package org.example.demo.Controller;

public final class tocdoran {

    public static final int CHAM = 180;   // ms mỗi bước
    public static final int TRUNG = 120;
    public static final int NHANH = 70;

    public static final String[] TEN = {"Chậm", "Trung", "Nhanh"};
    private static final int[] MS = {CHAM, TRUNG, NHANH};

    private tocdoran() {}

    public static int ms(int level) {
        if (level < 0 || level >= MS.length) return TRUNG;
        return MS[level];
    }
}