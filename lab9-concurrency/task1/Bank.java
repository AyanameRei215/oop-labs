public class Bank {

    /**
     * Атомарний переказ коштів між рахунками.
     * Щоб уникнути deadlock, рахунки завжди блокуються в одному порядку — за зростанням id.
     *
     * @return true, якщо переказ виконано; false, якщо коштів недостатньо
     *         або рахунки збігаються
     */
    public boolean transfer(Account from, Account to, int amount) {
        if (from == to || amount <= 0) {
            return false;
        }

        Account first = from.getId() < to.getId() ? from : to;
        Account second = first == from ? to : from;

        synchronized (first) {
            synchronized (second) {
                if (from.getBalance() < amount) {
                    return false; // баланс не може стати від'ємним
                }
                from.withdraw(amount);
                to.deposit(amount);
                return true;
            }
        }
    }

    /** Загальна сума на всіх рахунках (викликати, коли переказів уже немає). */
    public long totalMoney(Account[] accounts) {
        long sum = 0;
        for (Account account : accounts) {
            synchronized (account) {
                sum += account.getBalance();
            }
        }
        return sum;
    }
}
