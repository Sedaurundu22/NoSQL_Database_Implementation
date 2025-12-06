package app.model;

import java.io.Serializable;

public class Student implements Serializable {
    private String studentNo;
    private String name;
    private String department;

    public Student() { }

    public Student(String studentNo, String name, String department) {
        this.studentNo = studentNo;
        this.name = name;
        this.department = department;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }
}
