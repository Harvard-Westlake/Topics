import java.util.Arrays;

// A person wrote these records. Each method gives you a fresh copy.
// Keep the two questions separate. Whose order is it? What topping does it carry?
public class AttentionFixtures {

    // Matching slots are [Order A, Order B]. Each tag can ask or be matched.
    public static double[][] orderTags() {
        return new double[][] {
            {1, 0},   // Source 0, Order A
            {0, 1},   // Source 1, Order B
            {1, 0}    // Source 2, Ask A
        };
    }

    // Message slots are [pineapple, pepperoni]. The question has no topping.
    public static double[][] toppingMessages() {
        return new double[][] {
            {1, 0},   // Order A has pineapple
            {0, 1},   // Order B has pepperoni
            {0, 0}    // Ask A
        };
    }

    // Every matching tag scores four, including the reader's own tag.
    // The score depends only on the two tags. It never reads a topping.
    public static final ScoreRule MATCH_RULE = (queryCard, keyCard, queryPosition, keyPosition) ->
            Arrays.equals(queryCard, keyCard) ? 4.0 : 0.0;

    // Change only the final question. Leave both earlier orders alone.
    public static double[][] askBTags() {
        double[][] tags = orderTags();
        tags[2] = new double[] {0, 1};
        return tags;
    }

    // Keep the tags. Exchange the two toppings.
    public static double[][] swappedMessages() {
        return new double[][] {{0, 1}, {1, 0}, {0, 0}};
    }

    // Day 2 transfer. Here each card supplies both matching features and a message.
    public static final String[] CARD_FEATURES = {"topping", "sweet", "savory", "laundry"};

    public static double[][] threeCards() {
        return new double[][] {
            {1, 1, 0, 0},   // Pineapple
            {1, 0, 1, 0},   // Pepperoni
            {1, 1, 0, 0}    // Pineapple
        };
    }

    public static double[] gymSock() {
        return new double[] {0, 0, 0, 1};
    }
}
