# Tickets

Every piece of work is one Markdown file in this folder.

## Workflow

1. Copy the template below to `NNN-short-name.md` with the next free number.
2. Add a row to the board with status `TODO`.
3. Set the status to `IN PROGRESS` when you start, in the ticket and on the board.
4. When all acceptance criteria are checked and `gradlew.bat build` passes, set it to `DONE`.

## Board

| Ticket | Title | Status |
|---|---|---|
| [001](001-project-setup.md) | Project setup | DONE |
| [002](002-auction-logic.md) | Auction logic and payment parsing | DONE |
| [003](003-widgets.md) | Amethyst theme and widgets | DONE |
| [004](004-client-wiring.md) | Settings, key and chat | DONE |
| [005](005-screens.md) | Auction menu and item picker | DONE |
| [006](006-integration.md) | Client test and documentation | DONE |
| [007](007-hud-and-heads.md) | Starting bid on screen and player heads | DONE |

## Template

```markdown
# NNN: Title

Status: TODO

## Goal
What should be different for the user afterwards, and why.

## Files
Which files change.

## Details
Exact rules, formats and edge cases.

## Acceptance criteria
- [ ] Something that can be checked
```
