package lab1;


public class UndergraduateStudent extends Student {

    public UndergraduateStudent(int id, String name, String email) { super(id, name, email); }

    @Override
    public double calculateGPA() {
        return weightedGpa(p -> p >= 80 ? 4.0 : p >= 70 ? 3.0 : p >= 60 ? 2.0 : p >= 50 ? 1.0 : 0.0);
    }

    @Override
    public String getLevel() { return "UNDERGRADUATE"; }
}
