# Auction Hugo

A client-side Fabric mod for Minecraft 1.21.11 that runs auctions on Hugo SMP. Players bid by paying you; the mod reads the payment messages in chat, ranks the bidders, runs the timer and shows the winner.

## Install

1. Install Fabric Loader 0.20.1 or newer and Fabric API for 1.21.11.
2. Put `build/libs/auctionhugo-1.0.0.jar` into the `mods` folder.

## Use

1. Press **J** (change it in Options > Controls > Key Binds).
2. Click the item card and choose an item from your inventory. Nothing is moved.
3. Set the rules and press **START AUCTION**. You can close the menu, the auction goes on.

| Setting | Meaning | Examples |
|---|---|---|
| Starting bid | Total a player must have paid to be ranked | `500.000`, `500k`, `1.5M` |
| Duration | Length of the auction | `5:00`, `90s`, `5m`, `1h` |
| Snipe window | A valid bid in this last part extends the time, 0 turns it off | `5`, `0:05` |
| Extension | How much time is added, every time | `10`, `0:10` |

- All payments of one player are added up. On equal totals, whoever got there first leads.
- While an auction runs and the menu is closed, a small panel at the left edge shows the item, the starting bid, the time left and `/pay YourName`, for example for stream viewers.
- Player heads are loaded by name when a bidder is not online. Bedrock players may show a default skin.
- **DE | EN** switches the language of the mod.
- The result stays until you press **NEW AUCTION**. Closing Minecraft loses a running auction.
- The mod never sends chat, commands or payments. Paying back the other bidders is up to you.

Settings are stored in `config/auctionhugo.json`.

## Build and test

Needs JDK 21 or newer.

```
.\gradlew.bat build                 # jar in build/libs, runs the unit tests
.\gradlew.bat runClientGameTest     # plays auctions in a real client
```

The client test saves screenshots in `build/run/clientGameTest/screenshots`.

## Where to change what

All paths are below `src/main/java/dev/auctionhugo`.

| I want to change... | File |
|---|---|
| the payment message the mod looks for | `payment/PaymentParser.java` |
| how amounts are read or shown | `payment/Money.java` |
| the auction rules, ranking or anti-snipe | `auction/Auction.java` |
| a text or translation | `lang/Text.java` |
| colors | `gui/Theme.java` |
| positions and sizes in the menu | `gui/AuctionLayout.java` |
| what the menu draws | `gui/AuctionPanels.java` |
| the panel shown while playing | `gui/AuctionHud.java` |
| buttons and fields of the menu | `gui/AuctionScreen.java`, `gui/widget/` |
| a setting | `gui/Setting.java` and `config/AuctionConfig.java` |
| the key or the chat events | `AuctionHugoClient.java` |

Planned and finished work is tracked in [tickets/](tickets/README.md).
