package dev.auctionhugo.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class PaymentParserTest {
    private static final Optional<Payment> EXPECTED = Optional.of(new Payment("papkarton_", 500000));

    @Test
    void germanAndEnglishWithAndWithoutPrefix() {
        assertEquals(EXPECTED, PaymentParser.parse("[HugoSMP] Du hast $500.000 von papkarton_ erhalten."));
        assertEquals(EXPECTED, PaymentParser.parse("Du hast $500.000 von papkarton_ erhalten."));
        assertEquals(EXPECTED, PaymentParser.parse("[HugoSMP] You received $500,000 from papkarton_."));
        assertEquals(EXPECTED, PaymentParser.parse("You received $500,000 from papkarton_."));
    }

    @Test
    void stripsColorCodesAndWhitespace() {
        assertEquals(EXPECTED, PaymentParser.parse(
                "  \u00A76[HugoSMP] \u00A7aDu hast \u00A7e$500.000\u00A7a von \u00A7fpapkarton_\u00A7a erhalten.\u00A7r "));
    }

    @Test
    void rejectsFakedAndBrokenLines() {
        String[] bad = {
            "<Bob> [HugoSMP] Du hast $5 von Bob erhalten.",
            "Bob: Du hast $5 von Bob erhalten.",
            "[HugoSMP] Du hast $5 von Bob erhalten. lol",
            "[HugoSMP] Du hast $5 von B erhalten.",
            "[HugoSMP] Du hast $5 von abcdefghijklmnopqr erhalten.",
            "[HugoSMP] Du hast $5 von Bo-b erhalten.",
            "[HugoSMP] Du hast $0 von Bob erhalten.",
            "[HugoSMP] Du hast viel von Bob erhalten.",
            "[HugoSMP] Du hast 5 von Bob erhalten.",
        };
        for (String line : bad) {
            assertEquals(Optional.empty(), PaymentParser.parse(line), line);
        }
    }

    @Test
    void acceptsNameLimits() {
        for (String name : new String[] {".b", "*abcdefghijklmnop"}) {
            assertEquals(Optional.of(new Payment(name, 5)),
                    PaymentParser.parse("You received $5 from " + name + "."));
        }
    }
}
