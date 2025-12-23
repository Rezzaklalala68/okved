package org.rezzaklalala;

import java.util.Scanner;


public final class Main {

    private static final String OKVED_URL =
            "https://github.com/bergstar/testcase/blob/master/okved.json";

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.println("Введите номер телефона (любой формат):");
        String input = sc.nextLine();

        PhoneNormalizer.Result norm = PhoneNormalizer.normalizeToPlus79(input);
        if (!norm.ok()) {
            System.out.println("false");
            System.out.println("error: " + norm.error());
            return;
        }

        var nodes = OkvedLoader.loadOkvedTree(OKVED_URL);

        OkvedMatcher.Match match = OkvedMatcher.findBestByPhoneSuffix(norm.normalized(), nodes);

        System.out.println("normalized: " + norm.normalized());
        System.out.println("okved: " + match.code() + " — " + match.name());
        System.out.println("matchLength: " + match.matchedDigits());
        System.out.println("strategy: " + match.strategy());
    }
}