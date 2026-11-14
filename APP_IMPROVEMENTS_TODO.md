# App Experience Improvements

Prioritized checklist of small features to make lessons easier to find, resume, and use. All items are suggestions and are not started.

## Phase 1 — Quick wins

- [ ] **Add lesson favorites.** Add a favorite toggle to lesson cards/details and a way to view saved lessons. The database already has an `isFavorite` field and DAO queries, so connect the existing storage to the UI.
- [ ] **Add a share action for a lesson.** Share the lesson title and its website link using Android's Sharesheet; handle lessons that do not have a usable link.
- [ ] **Improve search empty states.** Offer a clear-search action and helpful messages for blank searches and searches with no results.

## Phase 2 — Make listening and learning easier

- [ ] **Resume audio where the listener stopped.** Save the playback position per lesson and offer to resume it on the next play; reset it when playback finishes or the user restarts.
- [ ] **Remember the last lesson in each course.** Surface a clear “Continue learning” action and verify it opens the right lesson after app restart.
- [ ] **Add a sleep timer.** Let listeners stop playback after a short preset interval and provide a visible way to cancel the timer.
- [ ] **Make offline status clear.** Distinguish downloaded lessons from online-only lessons and explain when a lesson cannot be played without a connection.

## Phase 3 — Polish and confidence

- [ ] **Improve accessibility labels.** Check interactive icons and controls for meaningful TalkBack descriptions and adequate touch targets.
- [ ] **Add feature-focused tests.** Cover favorite persistence, playback-position restoration, and the empty-search state.
- [ ] **Review sample-data fallbacks.** Ensure sample lessons and placeholder audio URLs are clearly identified as samples and cannot be mistaken for real course content.

## Suggested order

Start with Phase 1, especially favorites: it is a visible feature and the local database support is already present. Then prioritize audio resume and last-lesson continuity in Phase 2. Phase 3 can be done alongside those features as each is implemented.
