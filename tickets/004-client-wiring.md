# 004: Settings, key and chat

Status: DONE

## Goal
Payments in chat reach the auction, J opens the menu and settings survive a restart.

## Files
`AuctionHugoClient.java`, `config/AuctionConfig.java`, `lang/Text.java` (only if a text is missing), `assets/auctionhugo/lang/en_us.json`, `de_de.json`.

## Details
- Settings are JSON through Gson in `config/auctionhugo.json` (Fabric config folder). A missing or broken file, `null` or out-of-range values give defaults for the affected values and never crash the game. Ranges: starting bid at least 1, duration 1 s to 24 h, snipe window and extension 0 to 1 h. A failed save is logged.
- `setLanguage` updates `Text` and the config and saves. The saved language is applied at startup.
- Key: Fabric `KeyBindingHelper`, default J, rebindable in Controls in an own category. Key and category names are translated in both language files (`de_de.json` in UTF-8). It opens `AuctionScreen` when no other screen is open.
- Client tick: call `auction().tick(now())`. When it returns true, show one local chat line with `Text.CHAT_WINNER` or `Text.CHAT_NO_WINNER`. Never send anything to the server. The auction must keep running with the menu closed.
- Chat: `ClientReceiveMessageEvents.GAME` and `GAME_CANCELED` (other mods may hide the line), ignoring overlay messages; also `CHAT` and `CHAT_CANCELED`, but only when the sender profile is null. Messages with a real player sender are ignored, they could be fakes. Pass `message.getString()` to `PaymentParser`. A payment must never be counted twice.

## Acceptance criteria
- [x] Nothing is sent to the server
- [x] A broken config file does not crash the game
