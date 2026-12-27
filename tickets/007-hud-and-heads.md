# 007: Starting bid on screen and player heads

Status: DONE

## Goal
Twitch viewers see the starting bid while an auction runs, and every bidder is shown with their head.

## Files
`gui/AuctionHud.java`, `gui/Theme.java`, `gui/AuctionPanels.java`, `AuctionHugoClient.java`.

## Details
- The panel is visible only while an auction runs and the menu is closed. It sits at the left edge, between minimap and chat, and shows item, starting bid, time left and `/pay <own name>`. The menu shows the pay command in its title bar.
- Heads appear in the ranking and in the winner panel. Online players use the skin from the player list, others are looked up by name through Minecraft's own cache.

## Acceptance criteria
- [x] Screenshots of the panel at 427x240 and on a large window
- [x] A real skin is shown for a bidder who is not online
