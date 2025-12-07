
import Common.Constants;

public class TestRoom {

    public static void main(String[] args) {
        System.out.println("Testing Battle Logic...");
        testMatch(Constants.PAPER, Constants.SCISSORS); // Expect -1 (P2 Win)
        testMatch(Constants.ROCK, Constants.PAPER); // Expect -1 (P2 Win)
        testMatch(Constants.SCISSORS, Constants.PAPER); // Expect 1 (P1 Win)
        testMatch(Constants.PAPER, Constants.ROCK); // Expect 1 (P1 Win)
        testMatch(Constants.ROCK, Constants.SCISSORS); // Expect 1 (P1 Win)
    }

    private static void testMatch(String c1, String c2) {
        int result = calculateMatch(c1, c2);
        System.out.printf("%s vs %s -> %d ", c1, c2, result);
        if (result == 1)
            System.out.println("(P1 Wins)");
        else if (result == -1)
            System.out.println("(P2 Wins)");
        else
            System.out.println("(Tie)");
    }

    private static int calculateMatch(String c1, String c2) {
        if (c1.equalsIgnoreCase(c2))
            return 0;

        // Rock beats Scissors, Lizard
        if (c1.equalsIgnoreCase(Constants.ROCK)) {
            return (c2.equalsIgnoreCase(Constants.SCISSORS) || c2.equalsIgnoreCase(Constants.LIZARD)) ? 1 : -1;
        }
        // Paper beats Rock, Spock
        if (c1.equalsIgnoreCase(Constants.PAPER)) {
            return (c2.equalsIgnoreCase(Constants.ROCK) || c2.equalsIgnoreCase(Constants.SPOCK)) ? 1 : -1;
        }
        // Scissors beats Paper, Lizard
        if (c1.equalsIgnoreCase(Constants.SCISSORS)) {
            return (c2.equalsIgnoreCase(Constants.PAPER) || c2.equalsIgnoreCase(Constants.LIZARD)) ? 1 : -1;
        }
        // Lizard beats Spock, Paper
        if (c1.equalsIgnoreCase(Constants.LIZARD)) {
            return (c2.equalsIgnoreCase(Constants.SPOCK) || c2.equalsIgnoreCase(Constants.PAPER)) ? 1 : -1;
        }
        // Spock beats Scissors, Rock
        if (c1.equalsIgnoreCase(Constants.SPOCK)) {
            return (c2.equalsIgnoreCase(Constants.SCISSORS) || c2.equalsIgnoreCase(Constants.ROCK)) ? 1 : -1;
        }
        return 0;
    }
}
