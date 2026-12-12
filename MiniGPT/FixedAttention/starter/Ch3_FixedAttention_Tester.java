import java.util.Arrays;
import java.util.Locale;

// Run from the starter folder with javac *.java and then java Tester.
// Add day1 or day2 to run just one day's checks. Each check runs separately.
// A TODO names the first missing method the check needs. Several checks can
// need the same method. A FAIL explains what differed from the expected result.
public class Ch3_FixedAttention_Tester {
    private static final double TOLERANCE = 1e-9;
    private static final int PINEAPPLE = 0;
    private static final int PEPPERONI = 1;
    private static final int QUESTION = 2;

    private int passed;
    private int failed;
    private int unfinished;

    public static void main(String[] args) {
        String day = args.length == 0 ? "all" : args[0].toLowerCase(Locale.ROOT);
        if (args.length > 1 || !(day.equals("all") || day.equals("day1") || day.equals("day2"))) {
            System.err.println("Use java Tester, java Tester day1 or java Tester day2.");
            System.exit(2);
        }
        Ch3_FixedAttention_Tester tester = new Ch3_FixedAttention_Tester();
        System.out.println("Sources in order     0 Order A  |  1 Order B  |  2 Ask A (unless changed)");
        System.out.println("Toppings in order    pineapple  |  pepperoni");
        if (!day.equals("day2")) {
            tester.dayOne();
        }
        if (!day.equals("day1")) {
            tester.dayTwo();
        }
        System.out.printf("%nChecks | PASS %d | FAIL %d | TODO %d%n",
                tester.passed, tester.failed, tester.unfinished);
        if (tester.failed > 0) {
            System.out.println("Start with the first FAIL, then recompile and rerun.");
            System.exit(1);
        }
        if (tester.unfinished > 0) {
            System.out.println("Continue with the first TODO in FixedAttention.java.");
        }
    }

    private void dayOne() {
        System.out.println("\nDay 1 | What does the question receive if every source counts equally?");
        check("1a  Equal shares include the current record", () -> {
            double[][] attentionWeights = FixedAttention.uniformCausalWeights(3);
            checkGrid(attentionWeights, 3);
            expectRow("Order A", attentionWeights[0], 1, 0, 0);
            expectRow("Order B", attentionWeights[1], 0.5, 0.5, 0);
            expectRow("Ask A", attentionWeights[2], 1.0 / 3, 1.0 / 3, 1.0 / 3);
        });

        check("1b  One and five records | no future shares", () -> {
            checkGrid(FixedAttention.uniformCausalWeights(1), 1);
            double[][] attentionWeights = FixedAttention.uniformCausalWeights(5);
            checkGrid(attentionWeights, 5);
            expectRow("Fifth reader", attentionWeights[4], 0.2, 0.2, 0.2, 0.2, 0.2);
            reject("zero positions", () -> FixedAttention.uniformCausalWeights(0));
        });

        check("2a  Softmax preserves ties and the original scores", () -> {
            double[] scores = {2, 1, 0};
            double[] shares = FixedAttention.stableSoftmax(scores);
            expectRow("Shares", shares, 0.665240955775, 0.244728471055, 0.090030573170);
            require(shares != scores && Arrays.equals(scores, new double[] {2, 1, 0}),
                    "Return fresh shares and leave the scores alone.");
            expectRow("Tied scores", FixedAttention.stableSoftmax(new double[] {-5, -5}), 0.5, 0.5);
            expectRow("One choice", FixedAttention.stableSoftmax(new double[] {9}), 1);
        });

        check("2b  Large positive and negative shifts preserve the shares", () -> {
            double[] expected = {0.665240955775, 0.244728471055, 0.090030573170};
            expectRow("Large scores", FixedAttention.stableSoftmax(new double[] {1002, 1001, 1000}),
                    expected);
            expectRow("Small scores", FixedAttention.stableSoftmax(new double[] {-998, -999, -1000}),
                    expected);
            reject("empty scores", () -> FixedAttention.stableSoftmax(new double[0]));
        });

        check("3a  A question with an empty message adds no topping", () -> {
            double[][] shares = {{1, 0, 0}, {0.5, 0.5, 0}, {0.6, 0.1, 0.3}};
            double[][] mixes = mixWithoutChanges(shares, AttentionFixtures.toppingMessages());
            expectRow("Order A", mixes[0], 1, 0);
            expectRow("Order B", mixes[1], 0.5, 0.5);
            expectRow("Ask A", mixes[2], 0.6, 0.1);
        });

        check("3b  Two sources can carry three separate slots", () -> {
            double[][] shares = {{1, 0}, {0.25, 0.75}};
            double[][] messages = {{2, -4, 8}, {6, 4, 0}};
            double[][] mixes = mixWithoutChanges(shares, messages);
            expectRow("Second reader", mixes[1], 5, 2, 2);
            reject("missing message", () -> FixedAttention.applyWeights(shares, new double[][] {{1}}));
            reject("unequal message widths", () ->
                    FixedAttention.applyWeights(shares, new double[][] {{1}, {2, 3}}));
        });

        check("3c  Changing a future topping leaves earlier mixes alone", () -> {
            double[][] shares = FixedAttention.uniformCausalWeights(3);
            double[][] messages = AttentionFixtures.toppingMessages();
            double[][] before = mixWithoutChanges(shares, messages);
            messages[2] = new double[] {9, -3};
            double[][] after = mixWithoutChanges(shares, messages);
            expectRow("First reader after the change", after[0], before[0]);
            expectRow("Second reader after the change", after[1], before[1]);
            expectRow("Third reader can see the change", after[2], 10.0 / 3, -2.0 / 3);
        });

        check("3d  Uniform attention gives a tied forecast", () -> {
            double[][] shares = FixedAttention.uniformCausalWeights(3);
            trace("Uniform | Ask A", shares, AttentionFixtures.toppingMessages(), PINEAPPLE,
                    0.5, 0.5, 0.693147180560, true);
        });
    }

    private void dayTwo() {
        System.out.println("\nDay 2 | Which input controls the shares? Which one carries the topping?");
        check("4a  Matching tags and mismatched tags", () -> {
            double[][] tags = AttentionFixtures.orderTags();
            expect("Ask A with A", FixedAttention.dotProduct(tags[2], tags[0]), 1);
            expect("Ask A with B", FixedAttention.dotProduct(tags[2], tags[1]), 0);
            require(Arrays.deepEquals(tags, AttentionFixtures.orderTags()), "The tags changed.");
        });

        check("4b  Partial matches, no overlap and signed inputs", () -> {
            double[][] cards = AttentionFixtures.threeCards();
            expect("Pineapple with pineapple", FixedAttention.dotProduct(cards[0], cards[2]), 2);
            expect("Pineapple with pepperoni", FixedAttention.dotProduct(cards[0], cards[1]), 1);
            expect("Pineapple with a sock", FixedAttention.dotProduct(cards[0], AttentionFixtures.gymSock()), 0);
            expect("Signed score", FixedAttention.dotProduct(new double[] {2, -3}, new double[] {1, 2}), -4);
            reject("different widths", () -> FixedAttention.dotProduct(new double[] {1}, new double[] {1, 2}));
        });

        check("5a  A matching tag scores four, even on the question itself", () -> {
            double[][] tags = AttentionFixtures.orderTags();
            double[][] shares = FixedAttention.ruleBasedCausalWeights(tags, AttentionFixtures.MATCH_RULE);
            checkGrid(shares, 3);
            expectRow("Order B", shares[1], 0.017986209962, 0.982013790038, 0);
            expectRow("Ask A", shares[2], 0.495462642578, 0.009074714844, 0.495462642578);
            require(Arrays.deepEquals(tags, AttentionFixtures.orderTags()), "The tags changed.");
            trace("Matching tags | Ask A", shares, AttentionFixtures.toppingMessages(), PINEAPPLE,
                    0.619255152036, 0.380744847964, 0.479237890848, true);
        });

        check("5b  A new rule can prefer recent records and never sees the future", () -> {
            double[][] tags = AttentionFixtures.orderTags();
            ScoreRule recency = (queryCard, keyCard, queryPosition, keyPosition) -> {
                require(keyPosition <= queryPosition, "A future source reached the rule.");
                expectRow("Reader tag", queryCard, tags[queryPosition]);
                expectRow("Source tag", keyCard, tags[keyPosition]);
                return 0.5 * (keyPosition - queryPosition);
            };
            double[][] shares = FixedAttention.ruleBasedCausalWeights(tags, recency);
            checkGrid(shares, 3);
            expectRow("Order B", shares[1], 0.377540668798, 0.622459331202, 0);
            expectRow("Ask A", shares[2], 0.186323723226, 0.307195885718, 0.506480391056);
            checkGrid(FixedAttention.ruleBasedCausalWeights(new double[][] {{1, 0}}, recency), 1);
            reject("missing rule", () -> FixedAttention.ruleBasedCausalWeights(tags, null));
        });

        check("6a  Divide by the square root of two for order tags", () -> {
            double[][] tags = AttentionFixtures.orderTags();
            double[][] shares = FixedAttention.dotProductCausalWeights(tags);
            checkGrid(shares, 3);
            expectRow("Order B", shares[1], 0.330238450673, 0.669761549327, 0);
            expectRow("Ask A", shares[2], 0.401112092680, 0.197775814640, 0.401112092680);
            require(Arrays.deepEquals(tags, AttentionFixtures.orderTags()), "The tags changed.");
            trace("Scaled dot products | Ask A", shares, AttentionFixtures.toppingMessages(), PINEAPPLE,
                    0.550659643381, 0.449340356619, 0.596638367802, true);
        });

        check("6b  Four positions, three slots and a one-record case", () -> {
            double[][] cards = {{1, 0, 0}, {0, 1, 0}, {0, 0, 0}, {0, 0, 1}};
            double[][] shares = FixedAttention.dotProductCausalWeights(cards);
            checkGrid(shares, 4);
            expectRow("Fourth reader", shares[3], 0.209147607097, 0.209147607097, 0.209147607097,
                    0.372557178708);
            checkGrid(FixedAttention.dotProductCausalWeights(new double[][] {{2}}), 1);
            reject("ragged cards", () -> FixedAttention.dotProductCausalWeights(new double[][] {{1}, {2, 1}}));
        });

        check("6c  Change only A's topping to pepperoni | same weights", () -> {
            double[][] shares = FixedAttention.dotProductCausalWeights(AttentionFixtures.orderTags());
            double[][] messages = AttentionFixtures.toppingMessages();
            messages[0] = new double[] {0, 1};
            trace("A now has pepperoni | Ask A", shares, messages, PEPPERONI,
                    0.354598164247, 0.645401835753, 0.4378821550036017, false);
        });

        check("6d  Swap the toppings | same weights, reversed forecast", () -> {
            double[][] shares = FixedAttention.dotProductCausalWeights(AttentionFixtures.orderTags());
            trace("Swap messages | Ask A", shares, AttentionFixtures.swappedMessages(), PEPPERONI,
                    0.449340356619, 0.550659643381, 0.596638367802, false);
        });

        check("6e  Ask B | only the last reader's shares change", () -> {
            double[][] before = FixedAttention.dotProductCausalWeights(AttentionFixtures.orderTags());
            double[][] after = FixedAttention.dotProductCausalWeights(AttentionFixtures.askBTags());
            checkGrid(after, 3);
            expectRow("Order A", after[0], before[0]);
            expectRow("Order B", after[1], before[1]);
            expectRow("Ask B", after[2], 0.197775814640, 0.401112092680, 0.401112092680);
            trace("Original messages | Ask B", after, AttentionFixtures.toppingMessages(), PEPPERONI,
                    0.449340356619, 0.550659643381, 0.596638367802, false);
        });

        check("6f  Transfer | four features per card, including sweetness", () -> {
            double[][] cards = AttentionFixtures.threeCards();
            double[][] shares = FixedAttention.dotProductCausalWeights(cards);
            checkGrid(shares, 3);
            expectRow("Pepperoni", shares[1], 0.377540668798, 0.622459331202, 0);
            expectRow("Last pineapple", shares[2], 0.383651731191, 0.232696537619, 0.383651731191);
            double[][] mixes = mixWithoutChanges(shares, cards);
            expectRow("Four features", mixes[2], 1, 0.767303462381, 0.232696537619, 0);
            double[][] equal = mixWithoutChanges(FixedAttention.uniformCausalWeights(3), cards);
            expect("Uniform sweetness", equal[2][1], 2.0 / 3);
            System.out.println("  Last pineapple | " + Arrays.toString(AttentionFixtures.CARD_FEATURES));
            System.out.println("  Equal shares   " + printed(equal[2]));
            System.out.println("  Scaled dots    " + printed(mixes[2]));
            System.out.println("  Sweetness is a feature of this mix. It is not a token probability.");
        });
    }

    // Grade only the final question. The correct answer is read after the forecast.
    private static void trace(String title, double[][] attentionWeights, double[][] messages, int target,
                              double expectedPineapple, double expectedPepperoni, double expectedLoss,
                              boolean showGrid) {
        checkGrid(attentionWeights, 3);
        double[][] mixes = mixWithoutChanges(attentionWeights, messages);
        double[] forecast = FixedAttention.forecast(mixes[QUESTION]);
        expectRow("Topping probabilities", forecast, expectedPineapple, expectedPepperoni);
        double loss = -Math.log(forecast[target]);
        expect("Loss for the observed topping", loss, expectedLoss);
        String answer = target == PINEAPPLE ? "pineapple" : "pepperoni";
        System.out.println("\n  " + title);
        if (showGrid) {
            System.out.println(FixedAttention.formatMatrix(attentionWeights));
        }
        System.out.println("  Shares of sources 0, 1, 2    " + printed(attentionWeights[QUESTION]));
        System.out.println("  Mix used as topping scores   " + printed(mixes[QUESTION]));
        System.out.println("  Topping probabilities        " + printed(forecast));
        System.out.printf(Locale.ROOT, "  Observed %-10s  loss %.4f%n", answer, loss);
    }

    private static String printed(double[] row) {
        String[] entries = new String[row.length];
        for (int slot = 0; slot < row.length; slot++) {
            entries[slot] = String.format(Locale.ROOT, "%.4f", row[slot]);
        }
        return Arrays.toString(entries);
    }

    private static double[][] mixWithoutChanges(double[][] attentionWeights, double[][] messages) {
        double[][] savedWeights = copyRows(attentionWeights);
        double[][] savedMessages = copyRows(messages);
        double[][] mixes = FixedAttention.applyWeights(attentionWeights, messages);
        require(Arrays.deepEquals(attentionWeights, savedWeights), "Mixing changed the weights.");
        require(Arrays.deepEquals(messages, savedMessages), "Mixing changed the messages.");
        require(mixes != null && mixes.length == attentionWeights.length, "Need one mix per reader.");
        for (double[] mix : mixes) {
            require(mix != null && mix.length == messages[0].length, "Need one output per message slot.");
        }
        return mixes;
    }

    private static double[][] copyRows(double[][] rows) {
        double[][] snapshot = new double[rows.length][];
        for (int position = 0; position < rows.length; position++) {
            snapshot[position] = rows[position].clone();
        }
        return snapshot;
    }

    private static void checkGrid(double[][] attentionWeights, int positions) {
        require(attentionWeights != null && attentionWeights.length == positions,
                "Expected " + positions + " rows of attention weights.");
        for (int queryPosition = 0; queryPosition < positions; queryPosition++) {
            double[] row = attentionWeights[queryPosition];
            require(row != null && row.length == positions,
                    "Reader " + queryPosition + " needs a column for every position.");
            double total = 0;
            for (int keyPosition = 0; keyPosition < positions; keyPosition++) {
                double share = row[keyPosition];
                String cell = "Reader " + queryPosition + ", source " + keyPosition;
                require(Double.isFinite(share) && share >= 0 && share <= 1,
                        cell + " must have a finite share between 0 and 1. Got " + share);
                require(keyPosition <= queryPosition || share == 0,
                        cell + " is in the future. Its share must be exactly zero. Got " + share);
                total += share;
            }
            expect("Sum for reader " + queryPosition, total, 1);
        }
    }

    private static void expectRow(String label, double[] actual, double... expected) {
        require(actual != null && actual.length == expected.length,
                label + " needs " + expected.length + " entries. Got " + Arrays.toString(actual));
        for (int slot = 0; slot < expected.length; slot++) {
            expect(label + " at slot " + slot, actual[slot], expected[slot]);
        }
    }

    private static void expect(String label, double actual, double expected) {
        require(Double.isFinite(actual) && Math.abs(actual - expected) <= TOLERANCE,
                label + " expected " + expected + " but got " + actual);
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void reject(String caseName, Runnable operation) {
        try {
            operation.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("Expected IllegalArgumentException for " + caseName);
    }

    // Keep running after each failure so independent work still gets feedback.
    private void check(String title, Runnable test) {
        try {
            test.run();
            passed++;
            System.out.println("PASS  " + title);
        } catch (UnsupportedOperationException pending) {
            unfinished++;
            System.out.println("TODO  " + title + " | needs " + pending.getMessage());
        } catch (AssertionError | RuntimeException failure) {
            failed++;
            System.out.println("FAIL  " + title + " | " + failure);
        }
    }
}
