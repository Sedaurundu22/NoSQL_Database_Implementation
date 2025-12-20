package app.util;

import app.model.Student;

public final class SeedData {
    private SeedData() { }

    public static String studentId(int index) {
        return "2025" + String.format("%06d", index);
    }

    public static Student student(int index) {
        return new Student(studentId(index), "Ad Soyad " + index, "Bilgisayar");
    }
}
