/**
 * Immutable value describing the outcome of comparing two HTML structures.
 */
public final class StructureComparisonResult {
    private final boolean matches;
    private final int mismatchIndex;
    private final String expectedToken;
    private final String actualToken;
    private final int expectedSize;
    private final int actualSize;

    private StructureComparisonResult(
            boolean matches,
            int mismatchIndex,
            String expectedToken,
            String actualToken,
            int expectedSize,
            int actualSize) {
        this.matches = matches;
        this.mismatchIndex = mismatchIndex;
        this.expectedToken = expectedToken;
        this.actualToken = actualToken;
        this.expectedSize = expectedSize;
        this.actualSize = actualSize;
    }

    public static StructureComparisonResult match(int size) {
        return new StructureComparisonResult(true, -1, "", "", size, size);
    }

    public static StructureComparisonResult mismatch(
            int mismatchIndex,
            String expectedToken,
            String actualToken,
            int expectedSize,
            int actualSize) {
        return new StructureComparisonResult(
                false,
                mismatchIndex,
                expectedToken == null ? "<none>" : expectedToken,
                actualToken == null ? "<none>" : actualToken,
                expectedSize,
                actualSize);
    }

    public boolean matches() {
        return matches;
    }

    public int mismatchIndex() {
        return mismatchIndex;
    }

    public String expectedToken() {
        return expectedToken;
    }

    public String actualToken() {
        return actualToken;
    }

    public int expectedSize() {
        return expectedSize;
    }

    public int actualSize() {
        return actualSize;
    }
}


