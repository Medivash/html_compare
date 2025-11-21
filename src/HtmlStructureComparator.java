import java.util.List;

/**
 * Compares two {@link HtmlStructure} instances and returns a structured result describing the
 * first structural difference, if any.
 */
public final class HtmlStructureComparator {

    private HtmlStructureComparator() {}

    public static StructureComparisonResult compare(HtmlStructure expected, HtmlStructure actual) {
        List<HtmlStructure.Token> expectedTokens = expected.tokens();
        List<HtmlStructure.Token> actualTokens = actual.tokens();
        int min = Math.min(expectedTokens.size(), actualTokens.size());
        for (int i = 0; i < min; i++) {
            HtmlStructure.Token expectedToken = expectedTokens.get(i);
            HtmlStructure.Token actualToken = actualTokens.get(i);
            if (!expectedToken.equals(actualToken)) {
                return StructureComparisonResult.mismatch(
                        i, expectedToken.toString(), actualToken.toString(),
                        expectedTokens.size(), actualTokens.size());
            }
        }
        if (expectedTokens.size() != actualTokens.size()) {
            return StructureComparisonResult.mismatch(
                    min,
                    expectedTokens.size() > min ? expectedTokens.get(min).toString() : "<none>",
                    actualTokens.size() > min ? actualTokens.get(min).toString() : "<none>",
                    expectedTokens.size(),
                    actualTokens.size());
        }
        return StructureComparisonResult.match(expectedTokens.size());
    }
}


