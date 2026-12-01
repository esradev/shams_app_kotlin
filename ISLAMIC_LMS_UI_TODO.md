# Islamic LMS UI Improvement Checklist

UI-focused roadmap based on the current Compose screens and components. Phases 1-3 are complete; accessibility and device checks in Phase 4 remain.

## Phase 1 — Establish a consistent visual system

- [x] **Define a calm Islamic-learning visual identity.** Centralize the mint/teal palette, spacing, corner radii, and subtle card elevations; use semantic Material colors and restrained geometric accents in light and dark themes.
- [x] **Make Persian typography consistent.** Use the platform sans-serif fallback with Persian-friendly line heights, consistent text hierarchy, scalable UI text, and Persian digits for visible numeric labels.
- [x] **Standardize screen structure.** Use the shared app header/back navigation, consistent page margins and card spacing, shared background and navigation colors, and Material-based loading/error/empty states.
- [x] **Keep theme colors predictable.** Disable Android dynamic colors for the app's visual identity and follow the system light/dark setting until the user chooses a persisted theme.

## Phase 2 — Improve the learner's main journey

- [x] **Strengthen the Courses screen.** Add a welcoming but compact learning header and make course title, shared teacher attribution, actual lesson count, saved progress, and next action easy to scan. Remove repeated teacher cards and estimated durations.
- [x] **Clarify course-to-lesson hierarchy.** Show selected course context, continuous lesson order across pages, date, and completed/downloaded states with consistent, compact badges.
- [x] **Improve lesson detail readability.** Give the lesson title and teacher/date clear hierarchy, improve content spacing, and keep prominent audio controls in the Scaffold bottom bar with content insets applied.
- [x] **Make learning progress glanceable.** Use consistent progress bars and concise counts, distinguish continuing a course from opening it, and mark completed courses with both labels and icons.

## Phase 3 — Refine navigation and common interactions

- [x] **Polish bottom navigation.** Improve Persian label hierarchy and RTL alignment, clarify selected state, and add a subtle geometric accent while keeping the bar below content and the mini-player.
- [x] **Unify search UI.** Keep the search field easy to reach, add clear and helpful no-result states, and use the shared ordered lesson-card treatment with real download status.
- [x] **Improve settings layout.** Group text-size, theme, downloads, and app information into labeled sections; make destructive download actions distinct and confirmable.
- [x] **Polish audio player states.** Distinguish playing, ready/paused, buffering, playback errors/retry, downloading, downloaded, and download errors in the full and mini players; explain unavailable audio on the lesson screen before a player is shown.

## Phase 4 — Accessibility and device checks

- [ ] **Audit tap targets and screen-reader labels.** Make all important actions comfortably tappable and give icon-only controls meaningful Persian TalkBack descriptions.
- [ ] **Check contrast and non-color signals.** Verify text and controls in both themes and use labels/icons as well as color for completion, downloads, errors, and selection.
- [ ] **Test RTL and text scaling.** Review screens on narrow and large displays, with long Persian lesson titles, large system fonts, and each supported app text-size setting.
- [ ] **Review visual states.** Check loading, empty, offline/error, long-list, and downloaded-content screens for consistent spacing and clear next actions.

## Suggested implementation order

Phases 1-3 established the visual system, improved the learner journey, and refined shared navigation and interactions. Continue with Phase 4 accessibility and device checks, validating both light and dark themes on narrow and large displays.
