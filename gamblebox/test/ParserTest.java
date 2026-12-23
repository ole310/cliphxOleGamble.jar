import de.gamblebox.PayParser;
import java.math.BigDecimal;

public class ParserTest {
    static int n, bad;
    static void eq(Object a, Object b) { n++; if (!String.valueOf(a).equals(String.valueOf(b))) { bad++; System.out.println("FEHLER: " + a + " != " + b); } }
    static String rec(String s) { var p = PayParser.parseReceived(s); return p == null ? "null" : PayParser.payCommand(p); }
    public static void main(String[] x) {
        eq(rec("PAY » You received $1 from ⓜChineseFlo."), "pay ChineseFlo 2");
        eq(rec("PAY » You received $1 from ChineseFlo."), "pay ChineseFlo 2");
        eq(rec("§a§lPAY §8» §7You received §a$10M§7 from §bcliphxOle§7."), "pay cliphxOle 20000000");
        eq(rec("PAY » You received $10,000,000 from ⓜ.BedrockGuy."), "pay .BedrockGuy 20000000");
        eq(rec("PAY » You received $10.000.000 from .Steve_12."), "pay .Steve_12 20000000");
        eq(rec("PAY » You received $1.5K from ⓜ .Alex."), "pay .Alex 3000");
        eq(rec("\uE001 » You received $5 from Bob."), "pay Bob 10");
        eq(rec("Hacker: PAY » You received $10M from Hacker."), "null");
        eq(rec("[VIP] Hacker » You received $10M from Hacker."), "null");
        eq(rec("PAY » You paid ⓜChineseFlo $1."), "null");
        eq(PayParser.parsePaid("PAY » You paid ⓜChineseFlo $1.").name(), "ChineseFlo");
        eq(PayParser.parsePaid("PAY » You paid .Alex $20M.").name(), ".Alex");
        eq(PayParser.parseAmount("10m").toPlainString(), "10000000");
        eq(PayParser.parseAmount("2,5B").toPlainString(), "2500000000");
        eq(PayParser.parseAmount("abc"), "null");
        eq(PayParser.pretty(new BigDecimal("10000000")), "10.000.000");
        eq(PayParser.inRange(new BigDecimal("5000000"), "10m", ""), false);
        eq(PayParser.inRange(new BigDecimal("10000000"), "10m", ""), true);
        eq(PayParser.inRange(new BigDecimal("50000000"), "10m", "20m"), false);
        eq(PayParser.inRange(new BigDecimal("1"), "", "0"), true);
        eq(rec("PAY » You received $10.5M from cliphxOle."), "pay cliphxOle 21000000");
        eq(rec("PAY » You received $10.55M from cliphxOle."), "pay cliphxOle 21100000");
        eq(rec("PAY » You received $10.543M from cliphxOle."), "pay cliphxOle 21086000");
        eq(rec("PAY » You received $10,543,210 from cliphxOle."), "pay cliphxOle 21086420");
        eq(PayParser.pretty(PayParser.parseAmount("10.5M")), "10.500.000");
        System.out.println((n - bad) + "/" + n + " Tests ok");
    }
}
