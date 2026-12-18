import java.util.Random;

public class GameEngine {
    private Random random;
    private int targetPoint;
    private boolean gameOver;
    private int lastDie1;
    private int lastDie2;

    private int totalRolls;
    private int winCount;
    private int loseCount;
    private int currentStreak;

    public GameEngine() {
        random = new Random();
        targetPoint = 0;
        gameOver = false;
        totalRolls = 0;
        winCount = 0;
        loseCount = 0;
        currentStreak = 0;
    }

    public int[] rollDice() {
        lastDie1 = random.nextInt(6) + 1;
        lastDie2 = random.nextInt(6) + 1;
        totalRolls++;
        return new int[]{lastDie1, lastDie2};
    }

    public String checkResult(int die1, int die2) {
        int sum = die1 + die2;

        if (targetPoint == 0) {
            if (sum == 7 || sum == 11) {
                gameOver = true;
                winCount++;
                currentStreak++;
                return "İlk atışta kazandın! (" + sum + ")";
            } else if (sum == 2 || sum == 3 || sum == 12) {
                gameOver = true;
                loseCount++;
                currentStreak = 0;
                return "Craps! Kaybettin. (" + sum + ")";
            } else {
                targetPoint = sum;
                gameOver = false;
                return "Hedef sayı: " + targetPoint + " (Kazanma şansı: %" + getPointProbability() + ")";
            }
        } else {
            if (sum == targetPoint) {
                gameOver = true;
                winCount++;
                currentStreak++;
                int reached = targetPoint;
                targetPoint = 0;
                return "Hedefi (" + reached + ") tutturdun, kazandın!";
            } else if (sum == 7) {
                gameOver = true;
                loseCount++;
                currentStreak = 0;
                targetPoint = 0;
                return "7 geldi, kaybettin!";
            } else {
                return "Devam! Hedef: " + targetPoint + " (Şans: %" + getPointProbability() + ")";
            }
        }
    }

    public double getPointProbability() {
        int pointWays = 0;
        if (targetPoint == 4 || targetPoint == 10) {
            pointWays = 3;
        } else if (targetPoint == 5 || targetPoint == 9) {
            pointWays = 4;
        } else if (targetPoint == 6 || targetPoint == 8) {
            pointWays = 5;
        } else {
            return 0.0;
        }

        double chance = (pointWays / (double) (pointWays + 6)) * 100;
        return Math.round(chance * 10.0) / 10.0;
    }

    public void resetGame() {
        targetPoint = 0;
        gameOver = false;
    }

    public int getTargetPoint() {
        return targetPoint;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public int getTotalRolls() {
        return totalRolls;
    }

    public int getWinCount() {
        return winCount;
    }

    public int getLoseCount() {
        return loseCount;
    }

    public int getCurrentStreak() {
        return currentStreak;
    }
}