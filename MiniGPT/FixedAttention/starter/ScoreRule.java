// A rule gives one score to a source that the reader is allowed to see.
// The reader supplies the query card. The source supplies the key card.
// Both positions start at zero. A reader can be its own source.
@FunctionalInterface
public interface ScoreRule {
    double score(double[] queryCard, double[] keyCard,
                 int queryPosition, int keyPosition);
}
