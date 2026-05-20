public class Card {
    private String suit;
    private String rank;
    private int value;

    public Card(String suit, String rank, int value) {
        this.suit = suit;
        this.rank = rank;
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public String getImagePath() {
        return "/cards/card_" + rank + "_" + suit + ".png";
    }

    public String toString() {
        return rank + " of " + suit;
    }
}