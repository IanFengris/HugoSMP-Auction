# 002: Auction logic and payment parsing

Status: DONE

## Goal
The mod understands payment messages and knows at any time who leads. Plain Java, no Minecraft imports.

## Files
`payment/Money.java`, `payment/PaymentParser.java`, `auction/Auction.java`, `auction/TimeText.java` and their tests in `src/test/java`.

## Details

### Payment message
- German (seen on the server): `[HugoSMP] Du hast $500.000 von papkarton_ erhalten.`
- English (not confirmed): `[HugoSMP] You received $500,000 from papkarton_.`
- The `[HugoSMP] ` prefix is optional. Strip `§x` color codes and surrounding whitespace first.
- The whole line must match (`matches()`, never `find()`), otherwise players could fake bids in chat.
- The amount needs its `$`; the same sentence without it would be about something other than money.
- Player names: 2 to 17 characters of `A-Z a-z 0-9 _ . *`.

### Money
- Optional leading `$`, optional suffix `K`, `M`, `B` or `T` in either case, spaces around are fine.
- Without suffix: plain digits, or groups of exactly three digits split by one kind of separator (`.` or `,`). `500.000` is 500000. A final group of 1 or 2 digits after the *other* separator, or after a single separator, is cents and is dropped (`1.234,50` is 1234, `12,50` is 12).
- With suffix: one separator followed by 1 or 2 digits is a decimal (`1.5M` and `1,5M` are 1500000). Three digits after a single separator are also a decimal with suffix (`1.234M` is 1234000).
- Zero, garbage and values that overflow a `long` give an empty result, never an exception.
- `format` always uses dots: `$1.234.567`.

### Auction
- All payments while running are summed per player. Only totals of at least the starting bid are ranked; players below it can top up.
- Equal totals: whoever reached the total first is ahead (`Bid.order`).
- Anti-snipe: a payment with `remaining <= snipe window` whose player is ranked afterwards adds the extension to the end time. It can repeat. Payments of players still below the starting bid do not extend. A window of 0 turns it off.
- A payment at or after the end time does not count, even if `tick` has not run yet.
- Totals must not overflow (cap at `Long.MAX_VALUE`).
- `stop` ends early and keeps the result until `reset` or `start`.

### TimeText
- Accepts `m:ss`, `h:mm:ss`, a plain number of seconds, or a number with `s`, `m` or `h`. Zero is valid. Everything else, and results above 24 hours, gives an empty result.

## Acceptance criteria
- [x] Unit tests cover each rule above, including faked lines like `<Bob> [HugoSMP] Du hast $5 von Bob erhalten.`
