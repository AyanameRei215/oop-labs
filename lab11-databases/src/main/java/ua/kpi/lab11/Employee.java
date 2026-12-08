package ua.kpi.lab11;

public record Employee(int id, String lastName, String firstName, String position, int departmentId) {
    @Override
    public String toString() {
        return "%d. %s %s, посада: %s, відділ: %d".formatted(
                id, lastName, firstName, position == null ? "-" : position, departmentId);
    }
}
