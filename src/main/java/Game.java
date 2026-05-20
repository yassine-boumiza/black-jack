public class Game {
    private Deck deck;
    private Hand player;
    private Hand dealer;

    private int playerMoney = 1000;
    private int bet = 0;

    public void startGame() {
        deck = new Deck();
        player = new Hand();
        dealer = new Hand();

        player.addCard(deck.drawCard());
        player.addCard(deck.drawCard());

        dealer.addCard(deck.drawCard());
        dealer.addCard(deck.drawCard());
    }

    public void playerHit() {
        player.addCard(deck.drawCard());
    }

    public void dealerTurn() {
        while (dealer.getValue() < 17) {
            dealer.addCard(deck.drawCard());
        }
    }
//PEAAAAAAAAAAAK
public Card peekNextCard() {
    if (deck == null) return null;
    return deck.peekCard();
}



    public String getWinner() {
        if (player.isBust()) return "Dealer wins";
        if (dealer.isBust()) return "Player wins";

        if (player.getValue() > dealer.getValue()) return "Player wins";
        if (player.getValue() < dealer.getValue()) return "Dealer wins";

        return "Draw";
    }

    //  MONEY SYSTEM

    public int getPlayerMoney() {
        return playerMoney;
    }
    public void setPlayerMoney(int money) {
        this.playerMoney = money;
    }

    public void placeBet(int amount) {
        if (amount > 0 && amount <= playerMoney) {
            bet = amount;
            playerMoney -= amount;
        }
    }

    public void winBet() {
        playerMoney += bet * 2;
    }

    public void pushBet() {
        playerMoney += bet;
    }

    public void resolveRound() {

        if (player.isBust()) {
            return; // lost bet already
        }

        if (dealer.isBust()) {
            winBet();
            return;
        }

        int playerVal = player.getValue();
        int dealerVal = dealer.getValue();

        if (playerVal > dealerVal) {
            winBet();
        } else if (playerVal == dealerVal) {
            pushBet();
        }
        // else: dealer wins → do nothing
    }

    // =========================
    // GETTERS
    // =========================
    public Hand getPlayer() { return player; }
    public Hand getDealer() { return dealer; }
    public int getCurrentBet() {
        return bet;
    }
}