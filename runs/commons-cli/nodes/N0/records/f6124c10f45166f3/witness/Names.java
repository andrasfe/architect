package org.apache.commons.cli;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * The naming rules of the option model in one place: which short names are legal, how a name
 * given on a command line or to a lookup is reduced to a key, and which long names a partial
 * name matches. Before, they were spread over OptionValidator, Util and Options.
 */
final class Names {
    private Names() {
    }

    /** A short name is legal when it is null, one Java identifier part or '?' or '@', or
     *  several Java identifier parts. */
    static boolean valid(final String opt) {
        if (opt == null) {
            return true;
        }
        if (opt.length() == 1) {
            final char c = opt.charAt(0);
            return Character.isJavaIdentifierPart(c) || c == '?' || c == '@';
        }
        for (int i = 0; i < opt.length(); i++) {
            if (!Character.isJavaIdentifierPart(opt.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /** The name without its leading hyphens, at most two; null stays null. */
    static String strip(final String name) {
        if (name == null) {
            return null;
        }
        if (name.startsWith("--")) {
            return name.substring(2);
        }
        return name.startsWith("-") ? name.substring(1) : name;
    }

    /** The long names a (stripped) partial name selects: the name itself when it is one of
     *  them, otherwise every one it begins, in the collection's order. */
    static List<String> matching(final Collection<String> longNames, final String name) {
        if (longNames.contains(name)) {
            return Collections.singletonList(name);
        }
        final List<String> found = new ArrayList<String>();
        for (final String n : longNames) {
            if (n.startsWith(name)) {
                found.add(n);
            }
        }
        return found;
    }
}
