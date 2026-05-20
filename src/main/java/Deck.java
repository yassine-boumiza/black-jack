import java.util.*;

public class Deck {
    private List<Card> cards = new ArrayList<>();
    //PEEEEEEEEEAAAK

    public Card peekCard() {
        return cards.get(0);
    }
    public Deck() {
        String[] suits = {"heart", "diamond", "clover", "spade"};
        String[] ranks = {"2","3","4","5","6","7","8","9","10","11","12","13","1"};

        for (String suit : suits) {
            for (String rank : ranks) {
                int value;

                if (rank.equals("1")) value = 11;
                else if (rank.equals("11") || rank.equals("12") || rank.equals("13")) value = 10;
                else value = Integer.parseInt(rank);

                cards.add(new Card(suit, rank, value));
            }
        }

        Collections.shuffle(cards);
    }

    public Card drawCard() {
        return cards.remove(0);
    }
}