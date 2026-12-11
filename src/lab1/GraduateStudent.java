package lab1;

public class GraduateStudent extends Student {

    public GraduateStudent(int id, String name, String email) { super(id, name, email); }

    @Override
    public double calculateGPA() {
        return weightedGpa(p -> p >= 90 ? 4.0 : p >= 80 ? 3.0 : p >= 70 ? 2.0 : 0.0);
    }

    @Override
    public String getLevel() { return "GRADUATE"; }
}
