# Gatekeeper UX Audit

Scope: main menu, stage selection, briefing, gameplay, feedback, timeout,
pause/rules/settings, terminal disruption/recovery, result, leaderboard/name
entry, restart, host return, and standalone 960x640 plus 800x600/720x600
smaller-desktop layouts.

## Blocking

- **Fixed — wrong-decision continuation:** the feedback card's preferred
  height exceeded its available center area, and the last row (`Weiter`) was
  clipped by the centered panel. The result/delta is now fixed in the visible
  summary, educational content scrolls vertically, and `Weiter` stays pinned
  in the card footer. The explanation and `-1 Leben` remain visible. A wrong
  Regionalliga decision now advances to ticket 2 through the button.
- **Fixed — smaller feedback layouts:** `Weiter` remains 220x50 and inside all
  ancestor bounds at 960x640, 800x600, and 720x600.

## High

- **Fixed — keyboard focus visibility:** themed buttons and the settings
  checkbox now paint keyboard focus. Feedback requests focus on `Weiter`;
  Enter and the `W` mnemonic remain bound to continuation.
- **Verified intentional — zero lives:** a decision that removes the final life
  goes directly to Result; it does not show a stranded Feedback screen.
- **Verified — rapid guessing:** resolved cases reject another controller
  decision, so double clicks cannot score or deduct twice. Existing controller
  tests cover this state guard.
- **Verified — darkIT boundary:** `GatekeeperPanel`'s public embedding shape and
  host `Runnable` remain unchanged. Standalone `Beenden` closes the local
  window; an embedded host receives the callback.

## Medium

- **Fixed — responsive education panel:** feedback's explanation, timer
  reminder, and everyday-safety guidance share a width-tracking vertical
  scroller. No horizontal scrolling is required, while the primary action is
  never inside the scroller. Every new feedback result resets the scroller to
  the explanation, so a ticket cannot reopen at a previous ticket's scroll
  position.
- **Intentional — timeout behavior:** timeout advances immediately to the next
  ticket (or Result), without a blocking modal. The HUD updates the remaining
  lives and Result reports the timeout count; this avoids an extra time-cost
  interruption.
- **Verified — timers and overlays:** feedback, rules, and pause do not consume
  ticket time. Recovery uses its own timer, failure/timeout costs one life,
  and terminal disruption remains confined to the game.
- **Manual check — compressed content:** Rules and the larger game workspace
  use scrolling/compression at 800x600; primary actions did not clip in the
  audit. Confirm long localized text and non-default system font scaling on
  the target darkIT host.

## Low

- **Verified — action consistency:** stage cards have mouse selection plus
  numbered keyboard buttons; result, leaderboard, name entry, back, replay,
  menu, and host-exit actions are present once in their active screen.
- **Verified — safety language:** Briefing, Rules, and Feedback use the same
  everyday-safety guidance and discourage guessing/rushing. Gameplay feedback
  explicitly states the decision and score/life delta.
- **Manual check — final polish:** confirm contrast under the host's display
  profile, native focus rings, audio toggle feedback, and keyboard mnemonics
  on Windows/macOS.

## darkIT/manual acceptance checks

Run the real host at its minimum supported embedded size; verify:

1. Entering and leaving Gatekeeper invokes exactly one host-return callback.
2. A wrong Regionalliga choice exposes `Weiter` without mouse scrolling at the
   normal host size and the action has visible keyboard focus.
3. Small-screen vertical scrolling reads the complete educational guidance.
4. Real keyboard focus, Alt mnemonics, terminal-recovery key input, and repeated
   key presses behave as expected on the deployment OS.
5. Leaderboard persistence permissions and the host restart produce a fresh
   game state without losing standalone behavior.

## Regression coverage

`GameplayFlowUiTest` now covers the complete wrong-Regionalliga feedback flow,
educational text preservation, continuation, feedback scroll reset, and EDT
bounds checks at the three representative sizes. Full `mvn test` passes with
51 tests.
