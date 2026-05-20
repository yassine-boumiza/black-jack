import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Game game = new Game();

        while (game.getPlayerMoney() > 0) {

            System.out.println("\n=== NEW ROUND ===");
            System.out.println("Your money: $" + game.getPlayerMoney());

            // BET
            int bet;
            while (true) {
                System.out.print("Enter your bet: ");
                bet = scanner.nextInt();

                if (bet > 0 && bet <= game.getPlayerMoney()) {
                    game.placeBet(bet);
                    break;
                } else {
                    System.out.println("Invalid bet.");
                }
            }

            scanner.nextLine();

            // START GAME
            game.startGame();

            System.out.println("Your cards: " + game.getPlayer().getCards());
            System.out.println("Your total: " + game.getPlayer().getValue());
            System.out.println("Dealer shows: " + game.getDealer().getCards().get(0));

            // PLAYER TURN
            while (true) {
                if (game.getPlayer().isBust()) {
                    System.out.println("You busted!");
                    break;
                }

                System.out.print("Hit or Stand? (h/s): ");
                String choice = scanner.nextLine();

                if (choice.equalsIgnoreCase("h")) {
                    game.playerHit();
                    System.out.println("Your cards: " + game.getPlayer().getCards());
                    System.out.println("Your total: " + game.getPlayer().getValue());
                } else if (choice.equalsIgnoreCase("s")) {
                    break;
                } else {
                    System.out.println("Invalid input.");
                }
            }

            // DEALER TURN
            if (!game.getPlayer().isBust()) {
                System.out.println("\nDealer's turn...");
                System.out.println("Dealer cards: " + game.getDealer().getCards());

                game.dealerTurn();

                System.out.println("Dealer final cards: " + game.getDealer().getCards());
                System.out.println("Dealer total: " + game.getDealer().getValue());
            }

            // RESULT
            String result = game.getWinner();

            System.out.println("\n=== RESULT ===");
            System.out.println("Your total: " + game.getPlayer().getValue());
            System.out.println("Dealer total: " + game.getDealer().getValue());
            System.out.println(result);

            // MONEY UPDATE
            if (result.equals("Player wins")) {
                game.winBet();
                System.out.println("You won $" + bet);
            } else if (result.equals("Draw")) {
                game.pushBet();
                System.out.println("Bet returned.");
            } else {
                System.out.println("You lost $" + bet);
            }

            // CONTINUE
            System.out.print("Play again? (y/n): ");
            String again = scanner.nextLine();

            if (!again.equalsIgnoreCase("y")) break;
        }

        System.out.println("Game over. Final money: $" + game.getPlayerMoney());
        scanner.close();
    }
}