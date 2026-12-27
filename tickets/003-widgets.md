# 003: Amethyst theme and widgets

Status: DONE

## Goal
Own buttons and text fields that look good together. Nothing may look like a vanilla button.

## Files
`gui/Theme.java`, `gui/widget/FlatButton.java`, `gui/widget/FlatTextField.java`.

## Details
- Colors only come from `Theme`. Keep the existing color constants; add new ones only if needed.
- `Theme.box`: fill plus 1 px border, with the four corner pixels left out so it looks slightly rounded.
- `FlatButton(int x, int y, int width, int height, Component label, Style style, Runnable onPress)` with `enum Style { PRIMARY, SECONDARY }`. PRIMARY is filled amethyst (subtle vertical gradient is welcome), SECONDARY is a dark panel with a border. Hover and keyboard focus are lighter with a short smooth fade; disabled is clearly muted. Text is centered and never overflows. Enter and Space work, narration works, normal click sound.
- `FlatTextField(Font font, int x, int y, int width, int height, Component label)`: based on vanilla `EditBox` without its border, with the `Theme.box` look, vertically centered text, an accent border when focused, and `setInvalid(boolean)` for an `ERROR` border. x, y, width and height mean the outer box and a click anywhere in it focuses the field. `setValue`, `getValue`, `setResponder` and `active`/`setEditable` keep working.

## Acceptance criteria
- [x] No vanilla button or text field texture is drawn
- [x] Both widgets can be used with mouse and keyboard
