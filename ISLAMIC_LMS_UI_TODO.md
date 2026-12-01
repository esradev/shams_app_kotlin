# Islamic LMS UI Improvement Checklist

UI-focused roadmap based on the current Compose screens and components. Phase 1 is complete; the remaining phases are the next suggested improvements.

## Phase 1 — Establish a consistent visual system

- [x] **Define a calm Islamic-learning visual identity.** Centralize the emerald/warm-neutral palette, spacing, corner radii, and subtle card elevations; use semantic Material colors in light and dark themes.
- [x] **Make Persian typography consistent.** Use the platform sans-serif fallback with Persian-friendly line heights, consistent text hierarchy, scalable UI text, and Persian digits for visible numeric labels.
- [x] **Standardize screen structure.** Use the shared app header/back navigation, consistent page margins and card spacing, shared background and navigation colors, and Material-based loading/error/empty states.
- [x] **Keep theme colors predictable.** Disable Android dynamic colors for the app's visual identity and follow the system light/dark setting until the user chooses a persisted theme.

## Phase 2 — Improve the learner's main journey

- [ ] **Strengthen the Courses screen.** Add a welcoming but compact learning header and make course title, teacher, lesson count, and available learning status easy to scan. Use course-specific information rather than repeated or decorative details.
- [ ] **Clarify course-to-lesson hierarchy.** On the lesson list, show the selected course context, lesson order, date, and completed/downloaded states with consistent, compact visual badges.
- [ ] **Improve lesson detail readability.** Give the lesson title and teacher/date clear hierarchy, make long lesson content comfortable to read, and keep the audio controls visually prominent without covering content.
- [ ] **Make learning progress glanceable.** Use consistent progress bars and concise counts, distinguish “continue” from opening a course, and make completed courses visually clear without relying on color alone.

## Phase 3 — Refine navigation and common interactions

- [ ] **Polish bottom navigation.** Ensure Persian labels are legible, selected state is obvious, icons and labels align in RTL, and the bar does not obscure screen content or the mini-player.
- [ ] **Unify search UI.** Keep the search field easy to reach, make clear/no-result states visually helpful, and use the same lesson card treatment as course browsing.
- [ ] **Improve settings layout.** Group text-size, theme, downloads, and app information into clearly labeled sections; make destructive download actions distinct and easy to understand.
- [ ] **Polish audio player states.** Visually distinguish playing, paused, buffering, downloading, downloaded, and unavailable states in both full and mini players.

## Phase 4 — Accessibility and device checks

- [ ] **Audit tap targets and screen-reader labels.** Make all important actions comfortably tappable and give icon-only controls meaningful Persian TalkBack descriptions.
- [ ] **Check contrast and non-color signals.** Verify text and controls in both themes and use labels/icons as well as color for completion, downloads, errors, and selection.
- [ ] **Test RTL and text scaling.** Review screens on narrow and large displays, with long Persian lesson titles, large system fonts, and each supported app text-size setting.
- [ ] **Review visual states.** Check loading, empty, offline/error, long-list, and downloaded-content screens for consistent spacing and clear next actions.

## Suggested implementation order

Start with Phase 1 so the shared components inherit a consistent system. Then improve the Courses → Lessons → Lesson detail journey in Phase 2. Finish navigation/settings/player consistency, followed by accessibility and device checks. Implement one screen or shared component at a time and verify it in both light and dark themes.
