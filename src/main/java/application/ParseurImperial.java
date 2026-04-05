package application;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ParseurImperial {

    private static final Pattern PIEDS_POUCES_FRACTION =
            Pattern.compile("^\\s*(?:(\\d+)\\s*(?:ft|pi|'))?\\s*(?:(\\d+)\\s*(?:in|po|\"))?\\s*(?:(\\d+)\\s*/\\s*(\\d+))?\\s*$",
                    Pattern.CASE_INSENSITIVE);

    private ParseurImperial() {
    }

    public static double versPouces(String texte) {
        if (texte == null || texte.isBlank()) {
            throw new IllegalArgumentException("Valeur impériale vide.");
        }

        Matcher m = PIEDS_POUCES_FRACTION.matcher(texte.trim());
        if (!m.matches()) {
            try {
                return Double.parseDouble(texte.trim().replace(",", "."));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Format impérial invalide : " + texte);
            }
        }

        int pieds = m.group(1) == null ? 0 : Integer.parseInt(m.group(1));
        int pouces = m.group(2) == null ? 0 : Integer.parseInt(m.group(2));
        int num = m.group(3) == null ? 0 : Integer.parseInt(m.group(3));
        int den = m.group(4) == null ? 1 : Integer.parseInt(m.group(4));

        if (den == 0) {
            throw new IllegalArgumentException("Dénominateur invalide.");
        }

        double fraction = (double) num / den;
        return pieds * 12.0 + pouces + fraction;
    }
}