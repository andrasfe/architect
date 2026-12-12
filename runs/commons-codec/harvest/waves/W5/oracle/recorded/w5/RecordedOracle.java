package recorded.w5;

/**
 * The oracle of the recorded root R6 (wave W5, written by `architect scaffold --recorded`):
 * every recorded call is admitted and its outcome is pinned, so the gates compare it with the
 * original's (outcome, value through the observers, identity, exception class).
 */
public final class RecordedOracle implements architect.harness.Oracle {
    @Override
    public String check(String entry, Object[] args, Object result, Throwable thrown) {
        return null;
    }
}
