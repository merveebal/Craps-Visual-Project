public class Player {
    private int balance;
    private int currentBet;

    public Player(int startingBalance) {
        balance = startingBalance;
        currentBet = 0;
    }

    public boolean placeBet(int amount) {
        if (amount > 0 && amount <= balance) {
            currentBet = amount;
            return true;
        }
        return false;
    }

    public void winBet() {
        balance = balance + currentBet;
        currentBet = 0;
    }

    public void loseBet() {
        balance = balance - currentBet;
        currentBet = 0;
    }

    public int getBalance() {
        return balance;
    }

    public int getCurrentBet() {
        return currentBet;
    }
}