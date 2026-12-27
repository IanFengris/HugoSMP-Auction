# 005: Auction menu and item picker

Status: DONE

## Goal
One beautiful amethyst menu that shows and controls the whole auction.

## Files
`gui/AuctionScreen.java`, `gui/ItemPickerScreen.java`, `gui/Theme.java` (shared drawing), `lang/Text.java` (only if a text is missing).

## Details

Layout: centered window, title bar with the mod title, a status badge and the `DE | EN` switch. Left column: item card, big countdown with progress bar, four settings, main button. Right column: top 10.

- Must fit without overlap or clipping at 427x240 scaled pixels and may grow on larger windows, up to a sensible maximum. German texts are longer than English ones.
- `isPauseScreen` is false. The world stays visible behind a dark violet overlay.
- **Item card**: the item at a larger scale, its hover name and count. Click opens the picker (only while IDLE). Hovering the item shows its vanilla tooltip.
- **Picker**: shows the 36 inventory slots, armor and offhand. It only reads the inventory and calls `AuctionHugoClient.setItem`; it never moves items or sends packets. Click selects and returns; Back and Escape return without a change.
- **Settings** (IDLE only editable): starting bid via `Money`, duration, snipe window and extension via `TimeText`, with the ranges from ticket 004. Invalid input gets a red border and disables Start. Valid input is written to the config; save when the auction starts and when the screen closes.
- **Main button**: IDLE shows START (enabled only with an item and valid settings), RUNNING shows STOP, ENDED shows NEW AUCTION, which calls `reset()`.
- **Countdown**: live. Turns to the error color inside the snipe window. In IDLE it shows the configured duration.
- **Top 10**: rank, name, total right-aligned. Ranks 1 to 3 use gold, silver and bronze, the leader's row is highlighted. Long names are cut with an ellipsis. With no bids only a muted `NO_BIDS` line, no placeholder rows.
- **Ended**: a prominent winner panel with name, amount and item, or `NO_WINNER`. The final ranking stays readable.
- **Language switch**: works in every state, takes effect at once, and typed values are kept.
- The screen must follow the auction when it ends while the menu is open.

## Acceptance criteria
- [x] Screenshots of every state at 427x240, each language covered; running and ended also on a large window
- [x] No vanilla buttons
