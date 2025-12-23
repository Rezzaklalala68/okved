package org.rezzaklalala;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class OkvedMatcher {

    private OkvedMatcher() {}

    public record Match(String code, String name, int matchedDigits, String strategy) {}

    /**
     * Находит ОКВЭД с максимальным совпадением суффикса с нормализованным телефоном (+79...).
     *      * При сопоставлении сравниваются только цифры (цифры кода vs цифры телефона).
     */
    public static Match findBestByPhoneSuffix(String normalizedPhone, List<OkvedLoader.OkvedNode> roots) {
        String phoneDigits = normalizedPhone.replaceAll("\\D+", "");

        List<Entry> entries = flatten(roots);
        entries.sort(Comparator.comparingInt((Entry e) -> e.digitsOnly.length()).reversed());

        int bestLen = 0;
        Entry best = null;

        for (Entry e : entries) {
            int len = commonSuffixLength(phoneDigits, e.digitsOnly);
            if (len > bestLen) {
                bestLen = len;
                best = e;

                if (bestLen == e.digitsOnly.length()) {
                    return new Match(best.code, best.name, bestLen, "FULL_OR_BEST_SUFFIX");
                }
            }
        }

        if (best != null && bestLen > 0) {
            return new Match(best.code, best.name, bestLen, "BEST_SUFFIX");
        }

        if (entries.isEmpty()) {
            return new Match("N/A", "OKVED list is empty", 0, "FALLBACK_EMPTY");
        }

        String last4 = phoneDigits.length() >= 4 ? phoneDigits.substring(phoneDigits.length() - 4) : phoneDigits;
        int seed = 0;
        try { seed = Integer.parseInt(last4); } catch (NumberFormatException ignored) {}

        Entry pick = entries.get(Math.floorMod(seed, entries.size()));
        return new Match(pick.code, pick.name, 0, "FALLBACK_HASH_PICK");
    }

    private static final class Entry {
        final String code;
        final String name;
        final String digitsOnly;

        Entry(String code, String name, String digitsOnly) {
            this.code = code;
            this.name = name;
            this.digitsOnly = digitsOnly;
        }
    }

    private static List<Entry> flatten(List<OkvedLoader.OkvedNode> roots) {
        List<Entry> out = new ArrayList<>();
        if (roots == null) return out;

        for (OkvedLoader.OkvedNode n : roots) {
            flattenNode(n, out);
        }
        return out;
    }

    private static void flattenNode(OkvedLoader.OkvedNode node, List<Entry> out) {
        if (node == null) return;

        String code = node.code == null ? "" : node.code;
        String name = node.name == null ? "" : node.name;

        String digits = code.replaceAll("\\D+", "");
        if (!digits.isEmpty()) {
            out.add(new Entry(code, name, digits));
        }

        if (node.items != null) {
            for (OkvedLoader.OkvedNode child : node.items) {
                flattenNode(child, out);
            }
        }
    }

    private static int commonSuffixLength(String a, String b) {
        int i = a.length() - 1;
        int j = b.length() - 1;
        int count = 0;

        while (i >= 0 && j >= 0 && a.charAt(i) == b.charAt(j)) {
            count++;
            i--;
            j--;
        }
        return count;
    }
}
