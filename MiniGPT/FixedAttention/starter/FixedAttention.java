import java.util.Locale;

// Order A has pineapple. Order B has pepperoni. The last record asks about A.
// Which earlier record should count more? What should it contribute?
//
// AttentionFixtures.orderTags()       identifies orders for matching.
// AttentionFixtures.toppingMessages() holds the information to carry forward.
//
// Each method reads its inputs without changing them. Keep the checks at
// the start of each method. Replace each "throw" marked TODO with your code.
// Use the full precision of double. Only the printed examples are rounded.
public class FixedAttention {

    // DAY 1

    // TODO 1 | Equal shares, method 1 of 3
    // The question: What can the reader use before it has seen the whole order?
    // The answer: Give the current record and each earlier record an equal
    // share. Leave all future records at exactly zero.
    //
    // Dimensions:
    //   positions is the number of records.
    //   Return a new positions by positions grid of shares.
    // In row queryPosition, each source up through queryPosition gets
    // 1.0 / (queryPosition + 1). This limit on reading is the causal mask.
    //
    // Reader        Order A   Order B   Ask A
    // Order A        1.0000    0.0000   0.0000
    // Order B        0.5000    0.5000   0.0000
    // Ask A          0.3333    0.3333   0.3333
    public static double[][] uniformCausalWeights(int positions) {
        requirePositions(positions);
        throw new UnsupportedOperationException("TODO 1 | uniformCausalWeights");
    }

    // TODO 2 | Shared by the scoring methods and the forecast
    // The question: How can scores of any size become shares that sum to one?
    // The answer: Give bigger scores bigger shares and keep ties equal.
    //
    // Dimensions:
    //   scores holds one finite score per choice.
    //   Return a new array with one share per choice, in the same order.
    // For each score, compute Math.exp(score - maximum). Divide each result
    // by their total. Subtracting the largest score first avoids overflow.
    //
    // Example: [2, 1, 0] and [1002, 1001, 1000] both give
    // [0.6652, 0.2447, 0.0900]. A score of zero can get a share.
    // Leave forbidden positions out of this method's input entirely.
    public static double[] stableSoftmax(double[] scores) {
        requireVector(scores);
        throw new UnsupportedOperationException("TODO 2 | stableSoftmax");
    }

    // TODO 3 | Shared by all three methods
    // The question: If the question itself gets a share, does it add a topping?
    // The answer: Its message is [0, 0], so it adds nothing to either slot.
    //
    // Dimensions:
    //   attentionWeights has one row per reader and one column per source.
    //   values has one row per source and one column per message slot.
    //   Return a new grid with one row per reader and one column per slot.
    // To fill one output slot, multiply each source's share by that slot
    // of its message and add the products. Keep every slot separate.
    //
    // Example: Ask A gets (1/3)[1, 0] + (1/3)[0, 1] + (1/3)[0, 0]
    // = [0.3333, 0.3333]. This is a mix of messages. Its sum can be below 1.
    public static double[][] applyWeights(double[][] attentionWeights, double[][] values) {
        requireWeightsAndValues(attentionWeights, values);
        throw new UnsupportedOperationException("TODO 3 | applyWeights");
    }

    // PROVIDED | Read one mix as scores for two possible next tokens.
    // Our messages have a slot for pineapple and one for pepperoni.
    // This small example lets us use those slots directly as token scores.
    // Only the returned pair gives probabilities for the two toppings.
    public static double[] forecast(double[] mix) {
        requireVector(mix);
        if (mix.length != 2) {
            throw new IllegalArgumentException("Expected one pineapple and one pepperoni score.");
        }
        return stableSoftmax(mix);
    }

    // DAY 2

    // TODO 4 | Score one pair for method 3
    // The question: How can two lists of numbers tell us how well they match?
    // The answer: Each pair of corresponding slots contributes its product.
    //
    // Dimensions:
    //   queryCard and keyCard have the same number of slots.
    //   Return one score, the sum of all corresponding products.
    // With our order tags, [1, 0] against [1, 0] scores 1 and against
    // [0, 1] scores 0. With other numbers the score can even be negative.
    // Example: [2, -3] against [1, 2] scores 2 - 6 = -4.
    public static double dotProduct(double[] queryCard, double[] keyCard) {
        requireSameLength(queryCard, keyCard);
        throw new UnsupportedOperationException("TODO 4 | dotProduct");
    }

    // TODO 5 | Handwritten scores, method 2 of 3
    // The question: How can we change who gets a larger share?
    // The answer: Let a rule score each available source for this reader.
    //
    // Dimensions:
    //   statCards holds one row of matching features per position.
    //   rule supplies one score for a reader and a source.
    //   Return a new positions by positions grid of shares.
    // For each queryPosition, score keyPosition from 0 through queryPosition.
    // Call rule.score(queryCard, keyCard, queryPosition, keyPosition).
    // Give only those scores to stableSoftmax. Copy the shares into this
    // row and keep every later column at exactly zero.
    //
    // Example: MATCH_RULE scores Ask A against A, B and itself as [4, 0, 4].
    // The shares are [0.4955, 0.0091, 0.4955]. The reader is allowed to
    // read itself even though its message is empty.
    public static double[][] ruleBasedCausalWeights(double[][] statCards, ScoreRule rule) {
        requireSequence(statCards);
        if (rule == null) {
            throw new IllegalArgumentException("A scoring rule is required.");
        }
        throw new UnsupportedOperationException("TODO 5 | ruleBasedCausalWeights");
    }

    // TODO 6 | Scaled dot products, method 3 of 3
    // The question: Can the same arithmetic score both order tags and longer cards?
    // The answer: Compare corresponding slots and scale by the card width.
    //
    // Dimensions:
    //   statCards has one row per position and one column per matching slot.
    //   Return a new positions by positions grid of shares.
    // Score each allowed pair with dotProduct(queryCard, keyCard) divided
    // by Math.sqrt(slotsPerCard). Then use the same mask and stableSoftmax
    // as in TODO 5. You can reuse that method with a different ScoreRule.
    //
    // Example: Ask A gets [1, 0, 1] before scaling. Two matching slots
    // give [0.7071, 0, 0.7071] after scaling and [0.4011, 0.1978, 0.4011]
    // after softmax. The number of positions is still three.
    public static double[][] dotProductCausalWeights(double[][] statCards) {
        requireSequence(statCards);
        throw new UnsupportedOperationException("TODO 6 | dotProductCausalWeights");
    }

    // PROVIDED | Show which positions contributed to each reader.
    public static String formatMatrix(double[][] attentionWeights) {
        requireSquare(attentionWeights);
        StringBuilder table = new StringBuilder("reader    ");
        for (int keyPosition = 0; keyPosition < attentionWeights.length; keyPosition++) {
            table.append(String.format(Locale.ROOT, "%10s", "source " + keyPosition));
        }
        for (int queryPosition = 0; queryPosition < attentionWeights.length; queryPosition++) {
            table.append(String.format(Locale.ROOT, "%n%-10s", "row " + queryPosition));
            for (double share : attentionWeights[queryPosition]) {
                table.append(String.format(Locale.ROOT, "%10.4f", share));
            }
        }
        return table.toString();
    }

    // PROVIDED | Check shapes before doing arithmetic.
    public static void requirePositions(int positions) {
        if (positions <= 0) {
            throw new IllegalArgumentException("Need at least one position.");
        }
    }

    public static void requireVector(double[] vector) {
        if (vector == null || vector.length == 0) {
            throw new IllegalArgumentException("A row needs at least one number.");
        }
        for (double entry : vector) {
            if (!Double.isFinite(entry)) {
                throw new IllegalArgumentException("Rows must contain finite numbers.");
            }
        }
    }

    public static void requireSameLength(double[] firstCard, double[] secondCard) {
        requireVector(firstCard);
        requireVector(secondCard);
        if (firstCard.length != secondCard.length) {
            throw new IllegalArgumentException("The two cards need the same number of slots.");
        }
    }

    public static void requireSequence(double[][] statCards) {
        if (statCards == null || statCards.length == 0) {
            throw new IllegalArgumentException("Need at least one row.");
        }
        for (double[] card : statCards) {
            requireVector(card);
            if (card.length != statCards[0].length) {
                throw new IllegalArgumentException("Rows need the same number of slots.");
            }
        }
    }

    private static void requireSquare(double[][] attentionWeights) {
        requireSequence(attentionWeights);
        if (attentionWeights[0].length != attentionWeights.length) {
            throw new IllegalArgumentException("The grid of attention weights must be square.");
        }
    }

    private static void requireWeightsAndValues(double[][] attentionWeights, double[][] values) {
        requireSquare(attentionWeights);
        requireSequence(values);
        if (attentionWeights.length != values.length) {
            throw new IllegalArgumentException("Need one message per source.");
        }
    }
}
