package architect.harness;

/**
 * An executable check of a contract on one observed call, written next to the contract it
 * mirrors (a root statement or a child contract). Oracles are untrusted: they only ever
 * support grades below G3, and their source is digest-pinned together with the statement.
 */
public interface Oracle {
    /** Sentinel result: the case does not meet the contract's precondition (it is vacuous). */
    String PRE = "\u0000PRE";

    /** Sentinel result: the observation satisfies the contract, which leaves it open (a
     *  behaviour the roots deliberately do not pin). Such a case is not compared with the
     *  original program, so a refactoring may change it (DESIGN.md §7.2). */
    String FREE = "\u0000FREE";

    /**
     * @param entry  the entry signature, owner.name(descriptor)
     * @param args   the arguments, receiver first for an instance entry
     * @param result the returned value, if the call returned
     * @param thrown the exception, if the call threw
     * @return null if the observation satisfies the contract, FREE if it does and the contract
     *         leaves this outcome open, PRE if the precondition does not hold, otherwise a
     *         one-line reason
     */
    String check(String entry, Object[] args, Object result, Throwable thrown);

    /**
     * Whether the case meets the contract's precondition. A case that does not is not run at
     * all: a contract promises nothing outside its precondition, not even termination.
     */
    default boolean admits(String entry, Object[] args) { return true; }

    /** A named object an oracle provides as an argument (for example a test implementation of
     *  an interface, to exercise a higher-order contract). Null if unknown. */
    default Object object(String name) { return null; }
}
