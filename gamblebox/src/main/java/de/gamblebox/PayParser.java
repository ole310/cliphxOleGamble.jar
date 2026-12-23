package de.gamblebox;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reine Java-Logik ohne Minecraft, damit sie separat testbar ist. */
public final class PayParser {
    public record Payment(String name, BigDecimal amount, boolean rounded) {}

    // Die Zeile MUSS mit "PAY »" bzw. "You ..." beginnen. So kann niemand per Chat
    // ("Name: PAY » You received ...") eine Zahlung faelschen.
    private static final String START = "^[^A-Za-z0-9]*(?:PAY\\b[^A-Za-z0-9$]*)?";
    private static final String AMOUNT = "\\$\\s?([0-9]+(?:[.,][0-9]+)*\\s?[KMBTkmbt]?)";
    private static final Pattern RECEIVED = Pattern.compile(START + "You received " + AMOUNT + " from (.+?)\\s*$");
    private static final Pattern PAID = Pattern.compile(START + "You paid (.+?) " + AMOUNT + "\\.?\\s*$");
    // Optionaler Punkt (Bedrock) + Name; Rang-Symbole davor werden ignoriert.
    private static final Pattern NAME = Pattern.compile("(?<![A-Za-z0-9_])(\\.?[A-Za-z0-9_]{1,16})$");

    private PayParser() {}

    public static Payment parseReceived(String line) {
        Matcher m = RECEIVED.matcher(clean(line));
        if (!m.find()) return null;
        return build(m.group(2), m.group(1));
    }

    public static Payment parsePaid(String line) {
        Matcher m = PAID.matcher(clean(line));
        if (!m.find()) return null;
        return build(m.group(1), m.group(2));
    }

    private static String clean(String s) {
        return s.replaceAll("§.", "").replace('\u00a0', ' ').strip();
    }

    private static Payment build(String rawName, String rawAmount) {
        String n = rawName.strip();
        if (n.endsWith(".")) n = n.substring(0, n.length() - 1); // Satzpunkt
        Matcher m = NAME.matcher(n);
        BigDecimal amount = parseAmount(rawAmount);
        if (!m.find() || amount == null || amount.signum() <= 0) return null;
        boolean rounded = rawAmount.strip().matches(".*[KMBTkmbt]$");
        return new Payment(m.group(1), amount, rounded);
    }

    /** Versteht 10000000, 10.000.000, 10,000,000, 10m, 1.5K, 2,5B. Ungueltig -> null. */
    public static BigDecimal parseAmount(String text) {
        if (text == null) return null;
        String s = text.strip().replace("$", "").replace(" ", "").toUpperCase(Locale.ROOT);
        if (!s.matches("[0-9]+(?:[.,][0-9]+)*[KMBT]?")) return null;
        int zeros = 0;
        int suffix = "KMBT".indexOf(s.charAt(s.length() - 1));
        if (suffix >= 0) {
            zeros = 3 * (suffix + 1);
            s = s.substring(0, s.length() - 1);
        }
        if (s.contains(".") && s.contains(",")) {
            // das hintere Zeichen ist das Dezimalzeichen
            if (s.lastIndexOf('.') > s.lastIndexOf(',')) s = s.replace(",", "");
            else s = s.replace(".", "").replace(',', '.');
        } else if (s.matches("[0-9]{1,3}(,[0-9]{3})+") || (zeros == 0 && s.matches("[0-9]{1,3}(\\.[0-9]{3})+"))) {
            s = s.replace(",", "").replace(".", "");
        } else {
            s = s.replace(',', '.');
        }
        try {
            return new BigDecimal(s).movePointRight(zeros);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String pretty(BigDecimal v) {
        return new DecimalFormat("#,##0.########", DecimalFormatSymbols.getInstance(Locale.GERMANY)).format(v);
    }

    /** Leeres Feld oder 0 = keine Grenze. */
    public static boolean inRange(BigDecimal v, String min, String max) {
        BigDecimal lo = parseAmount(min), hi = parseAmount(max);
        if (lo != null && lo.signum() > 0 && v.compareTo(lo) < 0) return false;
        return hi == null || hi.signum() == 0 || v.compareTo(hi) <= 0;
    }

    public static String payCommand(Payment p) {
        BigDecimal twice = p.amount().multiply(BigDecimal.valueOf(2));
        return "pay " + p.name() + " " + twice.stripTrailingZeros().toPlainString();
    }
}
