package ua.kpi.lab11;

public record Task(int id, String description, int employeeId) {
    @Override
    public String toString() {
        return "%d. %s (співробітник %d)".formatted(id, description, employeeId);
    }
}
