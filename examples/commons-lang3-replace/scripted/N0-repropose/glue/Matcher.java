package org.apache.commons.lang3;

/**
 * Where a pattern first matches a text, under one matching policy. The interface of nodes N4
 * and N5; their contract is FindSpec (contracts/Find.lean). Declared by N0's glue.
 */
interface Matcher {
    Matcher CASE_SENSITIVE = new CsMatcher();
    Matcher IGNORE_CASE = new CiMatcher();

    /** The least i >= from where pattern matches text at i, or -1. */
    int find(String text, String pattern, int from);
}
