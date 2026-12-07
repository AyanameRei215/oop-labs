public class Account {

    private final int id;
    private int balance;

    public Account(int id, int balance) {
        this.id = id;
        this.balance = balance;
    }

    public int getId() {
        return id;
    }

    public int getBalance() {
        return balance;
    }

    /** Знімає кошти. Викликається лише під блокуванням рахунку (див. Bank.transfer). */
    public void withdraw(int amount) {
        if (amount > balance) {
            throw new IllegalStateException("Недостатньо коштів на рахунку " + id);
        }
        balance -= amount;
    }

    /** Поповнює рахунок. Викликається лише під блокуванням рахунку (див. Bank.transfer). */
    public void deposit(int amount) {
        balance += amount;
    }
}
