import java.util.*;

public class Hand {
    private List<Card> cards = new ArrayList<>();

    public void addCard(Card card) {
        cards.add(card);
    }

    public int getValue() {
        int total = 0;
        int aces = 0;

        for (Card c : cards) {
            total += c.getValue();
            if (c.getValue() == 11) aces++;
        }

        // Handle Ace (11 → 1)
        while (total > 21 && aces > 0) {
            total -= 10;
            aces--;
        }

        return total;
    }

    public boolean isBust() {
        return getValue() > 21;
    }

    public List<Card> getCards() {
        return cards;
    }
}