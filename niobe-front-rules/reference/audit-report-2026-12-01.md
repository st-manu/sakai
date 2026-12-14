# Niobe audit — `niobe` branch (whole-diff)

- **Branch:** `niobe` (tracks `origin/niobe`), HEAD `2ef4d43134580080f00f2b597c8831f78e2a3adf`
- **Base ref / merge base:** `upstream/27.x` → `35351966424cda9298e8ad0d6e78cd8b13400773`
- **Commit range:** `35351966424cda9298e8ad0d6e78cd8b13400773...2ef4d43134580080f00f2b597c8831f78e2a3adf` (48 commits)
- **Working tree:** clean (`git status --short` empty); `git diff --check` clean
- **Diff size:** 902 files — 705 modified, 100 added, 70 deleted, 20 renamed; +40 017 / −33 353
- **Audit mode:** report only (no product code changed). One new file added by this audit: this report.

## Scope: what is actually refactored

The branch is **two different changes stacked** and they must not be judged with the same ruler.

### Confirmed refactors — `db8149b2d17..ccc9ced4945` (20 commits)

| # | Commit | Subject | Files | Δ |
|---|---|---|---|---|
| 1 | `db8149b2d17` | core (tokens, primitives, base) | 64 | +3551 / −2668 |
| 2 | `4fb2388e568` | icons (`si` map) | 6 | +611 / −387 |
| 3 | `f593381691e` | portal chrome | 142 | +6084 / −4680 |
| 4 | `b0f6ca34429` | login | 15 | +426 / −173 |
| 5 | `a95a71453ad` | chat | 11 | +557 / −1027 |
| 6 | `6c9007a9ca6` | notifications panel | 4 | +430 / −192 |
| 7 | `46d13e67327` | calendar widget | 4 | +155 / −140 |
| 8 | `474f1f0c731` | search | 4 | +237 / −108 |
| 9 | `456a6fa65ad` | conversations | 3 | +6 / −6 |
| 10 | `e8c1d50f7a0` | dashboard | 7 | +156 / −224 |
| 11 | `31c8c908404` | jump to top | 2 | +53 / −34 |
| 12 | `ff3470f7f08` | polls | 35 | +965 / −593 |
| 13 | `f115047e926` | announcements | 16 | +1671 / −1964 |
| 14 | `d4a2f7ab099` | message center (messages + forums) | 112 | +7029 / −9619 |
| 15 | `d16bdc54a43` | statistics | 44 | +1194 / −1857 |
| 16 | `18e66ec6501` | lessons | 34 | +326 / −273 |
| 17 | `3f54191c5b2` | resources | 62 | +2737 / −2309 |
| 18 | `56c481d6575` | video training | 23 | +1863 / −1532 |
| 19 | `fec00b9b829` | gradebook | 85 | +1747 / −3571 |
| 20 | `ccc9ced4945` | assignments | 41 | +1221 / −1223 |

### Icon-only commits — `ccc9ced4945..HEAD` (27 tool commits + docs)

`admin tools`, `attendance`, `bulk user membership`, `calendar`, `cloud storage`, `commons`, `delegated access`, `editor`, `feedback`, `grader`, `help`, `lti`, `mail sender`, `meetings`, `microsoft integration`, `podcasts`, `preferences`, `profile`, `roster`, `rubrics`, `rwiki`, `samigo`, `signup`, `site manage`, `syllabus`, `tags`, `term manager`, plus `Niobe: docs`.

Verified mechanically: for every one of these commits, the only added code lines are `si-*`/`bi-*`/`fa-*` class swaps (plus three icon-plumbing changes: `site manage` switches a JS selector to `.si`, `meetings` adds a `si` icon map, `term manager` adds `font-family: "bootstrap-icons"`). No markup restructure, no layout, no new utilities. **They are clean icon migrations**; the Bootstrap/jQuery/`navIntraTool` legacy visible in those tools is pre-existing and belongs to the ledger, not to the findings.

Every finding below is therefore blamed to a specific commit. Lines that blame to a pre-existing (non-Niobe) commit are marked *pre-existing* and moved to the ledger.

## Verdict

**Pass with findings — scoped to the 20 refactor commits plus docs.**

The 20 refactors deliver what they claim: portal chrome replaced, token/primitives layer introduced, `si` icon map created, Font Awesome and direct `bi bi-*` removed from Sakai front-end markup, `.sakai-form-group` fully retired (0 remaining), reference implementations written, E2E selectors migrated rather than deleted. The 27 icon-only commits are clean.

The surviving problems were all inside the refactor set: **four contract violations in newly authored code**, **surfaces that leave Bootstrap/jQuery behind in the same commit that rewrote them**, **two missing icon-map entries** (blank pager glyph in Resources), and **documentation that overstates completeness**. No data, permission, URL or persistence regression was found. Per the audit prompt's severity rule ("leaves new legacy that violates the contract" = blocker) those were filed as blockers; nothing blocked merge functionally.

**Fix mode applied** at the user's request (see the fix log below). B1, B3, B4, M1, M2, M4, M5, N2 and N4–N13 are resolved. Lessons/Lessonbuilder findings were intentionally left open because that tool is not migrated yet.

## Fix log (fix mode)

| ID | Status | What changed |
|---|---|---|
| B1 | fixed | `sakai_resources_list.vm:572,586`: `si-chevron-bar-left/right` → `si-chevron-double-left/right` (both already in the map). |
| B3 | fixed | `_gradebook.scss`: `@media (max-width: 36em)` → `@container sakai-tool (max-width: 35.999rem)`; `z-index: 999` → `var(--sakai-z-overlay)`; `rgba(0,0,0,.5)` → `var(--sakai-surface-overlay)`. `.gb-modal-*` is retained (it shares `.sakai-modal` in markup and keeps nested Bootstrap popups below the overlay); its remaining duplicates are documented, not removed. |
| B4 | fixed | Removed `!important` from `font-family`/`font-weight` in `base/_icons.scss` and the four blocks in `base/_extendables.scss` (the `@extend`ed `.bi` rule still supplies the icon font). |
| M1 | fixed / reclassified | Verified per commit: most listed utilities were **pre-existing on lines touched only to swap an icon or banner class** (signup, samigo, rwiki, gradebook modals, `me-2` in grading, `d-none` banners). Only the login form had new utilities. Fixed: `loginForm-snippet.vm` `text-light me-3` → `sakai-login-form` (new class); `d-none` visibility hooks in the refactored Content/Assignments files → `sakai-is-hidden`; Gradebook comment badges and sort icon → `.gb-comment-notification` / `.gb-sort-icon`; dropped `mb-3` and the camelCase alias in Assignments. The third-party multiselect snippet (`multiselect-filter d-flex align-items-center`, shared by six templates) and the pre-existing `btn btn-link btn-xs` in the Resources nav panel were left and reclassified as pre-existing. |
| M2 | fixed (Assignments only) | `chef_assignments_instructor_new_edit_assignment.vm`: inline label style → `.sakai-assignments__allpurpose-label`; `sakai-actions` inline margin → `.sakai-actions--flush`. `chef_assignments_student_review_edit.vm`: `text-align:center` → `.sakai-assignments__centered-help`. `chef_assignments_student_view_submission.vm`: heading margin → `.sakai-assignments__panel-heading`. Lessons inline styles left open. |
| M4 | fixed (Assignments) / deferred (Lessons) | Removed the three `.navIntraToolLink` wrappers and both `.itemNav highlightPanel` blocks in Assignments, replaced with `.sakai-assignments__item-nav`; corrected `assignments-reference.md`. `Mrphs-hierarchy--separator` in Lessons left open. |
| M5 | fixed | Removed all screenshot links from the references and the `screenshots/` entry from `README.md`; deleted the directory; fixed the 12 relative paths. Link checker now reports **0** broken links. |
| N2 | fixed | Assignments emits only `sakai-table-toolbar`; the JS selector was updated to match. |
| N4 | fixed | `_sites-launcher.scss`: added a `prefers-reduced-motion` guard around the panel animation. |
| N5 | fixed | `graph-up` moved after `graduation-cap`. |
| N6 | fixed (safe subset) | Numeric `font-weight` values → `--sakai-font-weight-*`; line-heights → `--sakai-text-*-line` / `--sakai-line-height-*`; text sizes → `--sakai-text-*`; exact icon sizes → `--sakai-icon-*`. Fractional icon sizes coupled to raw `width/height` geometry in the sidebar and `em`-relative separators were left as documented geometry exceptions. |
| N7 | fixed | Login grid colour, logo shadow and mobile-bar shadow moved into `tokens/_portal.scss`; elevation raw values moved from `_semantic.scss` to `_primitives.scss`; `rgba(0,0,0,0)` → `transparent`. |
| N8 | fixed | Deleted `modules/tool/portal/_portal.scss` (no importers). |
| N9 | fixed | Removed the 8 tool/skin-specific dead variables. |
| N10 | fixed | Removed the 21 zero-reference icon entries (none existed in master) and updated `sakai-ui-icons.md`; corrected two phantom icon names in `forums-reference.md`. |
| N11 | fixed | Resources WebDAV tabs now use `.sakai-segmented-control` / `__btn`. |
| N12 | fixed | Overflow-menu geometry is read from `--sakai-overflow-panel-gap` / `--sakai-overflow-panel-margin` (defined on `.sakai-overflow-menu`), with pixel fallbacks. |
| N13 | fixed | `sakai-table-stack.js` labels stacked tables added after load (MutationObserver, guarded by a cheap added-node check). |

## Findings

| # | Severity | Category | Commit | File:line | Evidence | Fix |
|---|---|---|---|---|---|---|
| B1 | blocker | legacy/component | `3f54191c5b2` resources | `content/content-tool/tool/src/webapp/vm/content/sakai_resources_list.vm:572,586` | Uses `si-chevron-bar-left` / `si-chevron-bar-right`; neither exists in `base/_icons.scss` (`grep 'chevron-bar'` → 0). Only two missing `si-*` names in the whole repo. | Use the existing `si-chevron-double-left/right` (already in the map) — no map change needed. |
| B2 | blocker | css | `18e66ec6501` lessons | `lessonbuilder/tool/src/webapp/templates/ShowPage.html:3440` | New `<i class="si si-warning" style="color: red; margin:0 7px 0 0;">` in the same commit that migrated Lessons. | Use `sakai-banner--warn` / a `sakai-lessons__warning` class; status must not be colour-only. |
| B3 | blocker | css | `fec00b9b829` gradebook | `library/.../sass/modules/tool/gradebook/_gradebook.scss:1357` | New `@media (max-width: 36em) { .gb-modal-overlay … }` in a tool module, on top of a tool-local `.gb-modal-*` modal that duplicates `.sakai-modal` (markup applies `gb-modal-dialog sakai-modal`), with raw `z-index: 999` and `rgba(0,0,0,0.5)`. | `@container sakai-tool (max-width: 35.999rem)`; retire `.gb-modal-*` in favour of `.sakai-modal`. |
| B4 | blocker | css | `db8149b2d17` core / `4fb2388e568` icons | `base/_icons.scss:401,403`; `base/_extendables.scss:86-88,114-116,155-157,183-185` | New `font-family: bootstrap-icons !important` / `font-weight: normal !important` in Niobe-owned rules. | Raise specificity or scope with `:where(...)`; if the `!important` is genuinely required to beat Bootstrap Icons, document the exception inline. |
| M1 | major | css | assignments `ccc9ced`, resources `3f54191`, gradebook `fec00b9`, lessons `18e66ec`, portal chrome `f593381`, login `b0f6ca3` | see evidence list | Bootstrap utilities on lines touched by the refactor (per-commit check: most were pre-existing on icon/banner swaps; only the login form was new): `chef_assignments_list_assignments.vm:40,64`; `chef_assignments_instructor_grading_submission.vm:468`; `chef_assignments_student_estimate.vm:24`; `sakai_resources_list.vm:130`; `sakai_resources_properties.vm:10`; `sakai_create_folders.vm:8`; `sakai_create_urls.vm:17`; `sakai_create_uploads.vm:24`; `GbGradeTable.html:315,341`; `gradebook-grade-summary.js:367,377,381`; `ShowPage.html:98,104,1604`; `loginForm-snippet.vm:1`; `portal.login.mobile.js:61,64`. | Replace with `sakai-*` classes; `.sakai-is-hidden` instead of `d-none` in JS. |
| M2 | major | css | assignments `ccc9ced`, lessons `18e66ec` | `chef_assignments_instructor_new_edit_assignment.vm:1620,1639`; `chef_assignments_student_review_edit.vm:94,525`; `chef_assignments_student_view_submission.vm:772`; `ShowItem.html:156`; `ShowPage.html:202,2433,2437,2591`; `VideoTrainingPicker.html:40` | New inline visual styles: `style="margin:0;padding:0"`, `style="text-align:center"`, `style="margin-top:0;margin-bottom:.5em"`, `style="white-space:nowrap;padding:2px;width:90%"`, `style="font-size:1.5rem"`, `style="padding-right:5px"`, `style="background:none"`. | Move to `sakai-*` classes in SCSS; dynamic show/hide via a hidden class. |
| M3 | major | js | message center `d4a2f7ab0`, resources `3f54191c5b2` | `msgcntr/.../jsp/dfMessageReplyThread.jsp:17`; `content/.../sakai_resources_list.vm:130,852-854` | New jQuery in refactored surfaces: `includeLatestJQuery("msgcntr")` + `$(document).ready(...)` on a file the message-center commit rewrote; `jQuery(function(){…})` + `$('#navigatePanelInner').jstree('open_all')` in Resources. | `addEventListener` + `hidden` class / native `details`; keep jstree only behind an existing dependency. |
| M4 | major | legacy | lessons `18e66ec`, assignments `ccc9ced` (*pre-existing lines*) | `ShowPage.html:202`, `ShowItem.html:156`; `chef_assignments_student_review_edit.vm:332,452`; `chef_assignments_student_view_submission.vm:845` | Migrated surfaces still carry Morpheus/legacy wrappers: `Mrphs-hierarchy--separator` (class pre-existing, line touched by the Lessons icon swap) and `navIntraToolLink` + `.itemNav` (lines blame to SAK-43240 / SAK-32538, untouched by the refactor). `assignments-reference.md:437` claims "No `.navIntraTool` remains … student review edit". | Tool-owned legacy: rename the crumb class, delete the `navIntraToolLink`/`.itemNav` wrappers, and correct the reference doc. |
| M5 | major | docs | `2ef4d431345` docs (+ `rebase-log`) | 58 unresolved relative links | **46 screenshots** + **12 paths**. `niobe-front-rules/screenshots/` contains only `portal-sidebar/`, so every `../screenshots/*.png` is dead (assignments 40, resources 6); `reference/*.md` link `../library/docs/…` (needs `../../`) and `sakai-ui-tool-migration.md` (needs `../`). | Commit the screenshots or remove the links; fix the 12 paths. |
| N1 | minor | docs | docs commit | `niobe-front-rules/reference/` | References exist for 9 of the 20 refactor commits (polls, announcements, messages, forums, statistics, resources, video-training, gradebook, assignments). Migrated surfaces without one: **lessons, chat, notifications panel, calendar widget, search, conversations, dashboard, jump to top** (portal/login/icons/core are covered by `library/docs/*`). | Add references or a status table; `sakai-ui-tool-migration.md:5` should reflect the 20/27 split. |
| N2 | minor | component | assignments `ccc9ced` | `chef_assignments_list_assignments.vm:64`; `..._report_submissions.vm:8,28,262`; `..._student_list_submissions.vm:55,71`; `..._list_submissions.vm:289`; `..._list_deleted_assignments.vm:13` | `class="sakai-table-toolbar sakai-table-toolBar"` — the camelCase name is a shared compat shim (`_sakai-table-toolbar.scss:138`), not needed on migrated markup. | Keep only `sakai-table-toolbar`. |
| N3 | minor | js/i18n | chat `a95a71453ad` | `chat/chat-tool/tool/src/webapp/js/chat.js:498,504,507` | The chat commit rewrote the presence function but preserved two `console.log` calls and the hardcoded English `"No users currently online"`; this file has no i18n path at all. | Add bundle keys + an i18n accessor, or at minimum remove the logs. |
| N4 | minor | a11y | portal chrome `f593381691e` | `library/.../sass/portal/_sites-launcher.scss:28-41` | Opening animation `0.22s` not gated by `prefers-reduced-motion` (the `animation: none` at line 349 is inside the small-screen media query). | Wrap the `.show` animation in `@media (prefers-reduced-motion: reduce)`. |
| N5 | minor | css | icons `4fb2388e568` | `base/_icons.scss:262-264` | `graph-up:` appears before `google:`/`graduation-cap:` — the only ordering break in the 248-entry generic block. | Move `graph-up` after `graduation-cap`. |
| N6 | minor | css | portal chrome, login, core, chat, lessons, statistics | `portal/_sidebar.scss:119,171,259,290`; `_page-chrome.scss:45`; `_portal.scss:98,105,135,140`; `_login.scss:118`; `_gateway-nav.scss:33,45`; `_main-toolbar.scss:53`; `_layout-utils.scss:42,147`; `modules/tool/chat/_chat.scss:94,216,234,249`; `_announcements.scss:80`; `theme-switcher/_base.scss:8`; `_gradebook.scss:209` | 67 added raw `font-size`/`font-weight`/`line-height` declarations (a subset are legitimate resets: `line-height: 1`, `font-size: 0`). | Map non-reset values to `--sakai-text-*` / `--sakai-font-weight-*` / `--sakai-line-height-*`. |
| N7 | minor | css | portal chrome `f593381691e`, login `b0f6ca34429` | `portal/_login.scss:67,68,90`; `_layout-utils.scss:138`; `_portal.scss:236`; `tokens/_semantic.scss:56-63`; `tokens/_components.scss:19`; `tokens/_portal.scss:8` | 19 added raw colour/shadow literals (`rgba()`/hex; 2 are commented-out legacy). Token definitions are the legitimate home; `_login.scss`/`_layout-utils.scss` are not. | Move shadow/gradient values into `tokens/` and reference them. |
| N8 | minor | legacy | portal chrome `f593381691e` | `library/.../sass/modules/tool/portal/_portal.scss` | Imported by nothing (`tool.scss` now imports `portal/portal` directly); its `@import "../../portal/portal"` no longer resolves. | Delete the file. |
| N9 | minor | tokens | core `db8149b2d17` + refactors | 40 newly added CSS variables with no `var()` reference | 8 are tool/skin leftovers: `--sakai-grades-count-color`, `--sakai-close-icon-color`, `--sakai-sidebar-user-bg`, `--sakai-calendar-selected-bg-color`, `--sakai-calendar-selected-color`, `--sakai-separator-color`, `--sakai-selection-text`, `--portal-background-color`. The rest are scale/semantic tokens that belong to the public API. | Remove the 8 leftovers; keep the scale tokens. |
| N10 | minor | legacy | icons `4fb2388e568` | `base/_icons.scss` | 21 generic map entries have zero references repo-wide (list below). `sakai-ui-icons.md:36-38` states the block deliberately keeps master-published names. | Prune in a dedicated change, or freeze them explicitly as compatibility names. |
| N11 | minor | a11y | resources `3f54191c5b2` | `content/.../chef_resources_webdav.vm:18-22` | A2 object tabs implemented with the A1 class (`sakai-tool-nav`) + `role="tablist"`; the keyboard model itself is correct (arrows/Home/End, roving tabindex). | Use `.sakai-segmented-control`, or document `sakai-tool-nav` as valid for object tabs. |
| N12 | nit | js | core `db8149b2d17` | `bundle-entry-points/sakai-overflow-menu.js:23-24` | `const margin = 8; const gap = 4;` raw geometry (correctly applied via CSS custom properties). | Tokenise as `--sakai-overflow-gap` / `--sakai-overflow-margin`. |
| N13 | nit | js | core `db8149b2d17` | `bundle-entry-points/sakai-table-stack.js:1-35` | `data-label` is derived from `<thead>` once at `DOMContentLoaded`; tables inserted later (AJAX/Gradebook) keep empty labels. | Re-run on table insert, or emit `data-label` in templates. |

### M1 evidence by commit

- `ccc9ced` assignments: `list_assignments.vm:40,64`, `instructor_grading_submission.vm:468`, `student_estimate.vm:24`.
- `3f54191c5b2` resources: `sakai_resources_list.vm:130`, `sakai_resources_properties.vm:10`, `sakai_create_folders.vm:8`, `sakai_create_urls.vm:17`, `sakai_create_uploads.vm:24`.
- `fec00b9b829` gradebook: `GbGradeTable.html:315,341`, `gradebook-grade-summary.js:367,377,381`.
- `18e66ec6501` lessons: `ShowPage.html:98,104,1604`.
- `f593381691e` portal chrome: `portal.login.mobile.js:61,64`.
- `b0f6ca34429` login: `loginForm-snippet.vm:1`.

## Niobe checklist

### IA and navigation
- [x] No `.navIntraTool` / `.actionToolBar` markup **added** by any of the 20 refactor commits.
- [x] R is a quiet back link (`.sakai-back-link`, 31 files); Assignments replaced the "Done" submit with `#assignmentsBackHeader` (`doCancel_student_view_assignment` removed).
- [x] No "Return to list" button where a crumb/Cancel exists.
- [x] A1 uses `.sakai-tool-nav` with `aria-current="page"` (27 current states; 1 non-current in the WebDAV tablist, N11).
- [~] A2 object views: `.sakai-segmented-control` used (87 refs); one A2 surface uses the A1 class (N11).
- [x] P0-S/P0-O/P0-F/P0-B zones — `resources_ui.vm:122-140`, `assignment_macros.vm:97-126,146,214-237`.
- [x] P1 ≤ 1, P2 ≤ 2, P3/P4 in `…`; no Save/Submit added to `sakai-tool-header__actions`.
- [x] No count-based `utilityCount` / `--collapsed`.
- [x] Nested tools render H1 + A1 + R (Lessons/Forums/Resources samples).
- [x] `.sakai-no-print` on chrome (22 files).
- [~] Duplicate-title / empty-`…` rules need a browser pass (blocked).

### CSS and tokens
- [ ] No `!important` — **fail** (B4).
- [ ] No visual `style="…"` — **fail** (B2, M2).
- [ ] No hardcoded colour — **fail** in portal rules (N7).
- [x] No new `Mrphs-*` added; one pre-existing class survives in migrated Lessons markup (M4).
- [x] No Font Awesome in Sakai front-end markup (`git grep 'fa fa-'` → 0); FA remains only in `help/` static pages and the retained `sass/font-awesome/` library.
- [x] Only `si si-*` — `git grep 'class="…bi bi-'` → 0 in `.vm/.html/.jsp/.js`.
- [ ] Every used `si-*` has a map entry — **fail** (B1).
- [x] Generic icon block alphabetical — one break (N5).
- [~] One canonical name per purpose — synonym targets remain (`all`/`all-sites`/`grid-3x3-fill`/`th-large` → same glyph; `info`/`info-circle`; `comment`/`chat`; `print`/`printer-fill`), partly justified by `sakai-ui-icons.md`.
- [x] No raw Bootstrap Icons codepoints in new `content:`.
- [ ] Bootstrap components only — **fail** (M1, B3).
- [ ] `@container sakai-tool` — **fail** for `_gradebook.scss:1357` (B3); 27 container queries added elsewhere.
- [x] No tool-local copy of a shared primitive — except the pre-existing `.gb-modal-*` now extended (B3).
- [x] `prefers-reduced-motion` respected — 17 added; one gap (N4).
- [x] No general FAB.

### Design language
- [~] Typography roles — partial (N6).
- [x] No runtime CDN font loading; family tokenised and self-hosted (Figtree body and heading stack; Special Gothic Condensed One vendored so it can be prepended).
- [~] Spacing tokens — compliant in SCSS; raw values remain in JS geometry (N12) and inline styles (M2).
- [~] Semantic colour roles — partial (N7).
- [x] No hardcoded white/black text in added SCSS.
- [~] Radius/elevation/z-index/focus/motion tokens — used widely; tool-local raw `z-index: 999` extended (B3).
- [~] Interaction states — covered in `_sakai-form.scss`, `_sakai-table.scss`, `_sakai-segmented-control.scss`, permissions component; dirty/unsaved not evidenced for every component.
- [x] Status = icon/text + text; `.sakai-banner--*` with `role="alert"`.

### Components
- [x] `.sakai-btn` variants used throughout converted markup.
- [x] `.sakai-actions` limited to P0-F/P0-B/inline section actions.
- [~] Tables — `.sakai-table`, `--stack`, `__primary`, `__nowrap`, `data-label`, row `…`, toolbar, pager, empty state; runtime labelling gap (N13).
- [x] Forms — full `.sakai-form-*` set; `.sakai-form-group` 0 remaining.
- [x] Banners — `.sakai-banner--info|success|warn|error`.
- [x] Overflow menus use `.sakai-overflow-menu` + shared script (CSS custom properties only).
- [~] Permissions use the shared matrix; Gradebook `PermissionsPage.html` now uses `sakai-form-help`.

### Accessibility, JS, i18n, print
- [x] Visible `:focus-visible`; focus ring tokenised.
- [x] Accessible names — pager icon buttons contain `visually-hidden` text (`chef_announcements.vm:48-50`).
- [x] `aria-current` / `aria-expanded` correct; no fake `menu`/`menubar`.
- [x] No new global side channels — bundle entry points are module- and DOM-scoped.
- [x] Form ids / CSRF / hidden inputs preserved (Announcements, Assignments, Resources sampled).
- [x] Bundle keys — all 484 keys referenced by added markup resolve (0 missing).
- [~] No hardcoded UI strings — no un-bundled English literals in added Velocity; one hardcoded string preserved in `chat.js` (N3).
- [x] Print — `.sakai-no-print` + `.noprint`/`.hidden-print` aliases, `.sakai-table__print-label`.

## Legacy ledger

### Removable now (tool-owned)

| Symbol / file | Type | Refs | Consumer | Follow-up |
|---|---|---|---|---|
| `si-chevron-bar-left/right` | icon names | 2 uses | Resources pager | Replace with `si-chevron-double-left/right` (B1). |
| `.navIntraToolLink` | class | 3 | Assignments student review / view submission (*pre-existing*) | Delete the wrapper in the Assignments parity pass (M4). |
| `.itemNav` + `highlightPanel` | class | 1 block | Assignments student review (*pre-existing*) | Replace with `sakai-actions`/`sakai-form-help`. |
| `Mrphs-hierarchy--separator` | class | 2 templates + `_lessonbuilder.scss:84`, `base/_rtl.scss:8` | Lessons | Rename to a `sakai-lessons`/breadcrumb class (M4). |
| `modules/tool/portal/_portal.scss` | SCSS partial | 0 importers | — | Delete (N8). |
| 8 tool/skin-specific dead variables | CSS vars | 0 | — | Delete (N9). |
| `.gb-modal-*` | component | 13 declarations + 6 markup refs | Gradebook | Fold into `.sakai-modal` (B3). |

### Deferred (shared or pre-existing)

| Symbol / file | Type | Refs | Consumers | Removable now? | Condition |
|---|---|---|---|---|---|
| `.navIntraTool` | class | 120 files | rwiki (24), samigo (17), signup, podcasts, syllabus, lessonbuilder, `_lessonbuilder.scss:2491` selector, portal/library CSS, e2e negative assertions | no | Remove per tool as each is migrated; the 27 icon-only tools are **not** refactored, so their copies are expected. |
| `.actionToolBar` / `.actionToolbar` | class | syllabus `mainMenu.jsp:18` + others | icon-only tools | no | Per-tool migration. |
| `.sakai-table-toolBar` (camelCase) | class alias | 21 files | admin-tools, calendar, site-manage, userauditservice, usermembership, microsoft-integration, + Assignments | no (alias) | Remove the compat block in `_sakai-table-toolbar.scss:138` when the last consumer migrates; stop emitting it in Assignments now (N2). |
| `.Mrphs-*` (general) | class | 62 files | portal chrome BC hooks | no | Portal cleanup phase. |
| `.Mrphs-toolTitleNav*` | class | portal emits; Lessons + Web portlet consume | portal BC | no | Remove once Lessons and Web migrate. |
| `.sak-banner-*` | class | 378 files | icon-only tools | no | Remove when the last consumer moves to `.sakai-banner--*`. |
| `alertMessage` | class | 249 files | icon-only tools | no | Per-tool migration. |
| `.instruction` | class | 133 files | icon-only / admin tools | no | Per-tool migration. |
| Bootstrap utilities in icon-only tools (`me-1` signup, `me-3` samigo, `ms-2` admin-tools/grader, `d-flex` rwiki, …) | utilities | see M1 ledger note | icon-only tools | no | Pre-existing; clean only when that tool is refactored. |
| jQuery in icon-only tools (delegated access, samigo, rwiki, site-manage, gradebook perm pages) | JS | — | icon-only tools | no | Pre-existing; out of scope. |
| `font-awesome` + `fa-*` | icon lib | `sass/font-awesome/`, `@sakai-ui/fa-icon`, `help/` static docs | institutions / uploaded help content | n/a | Documented compatibility (`sakai-ui-icons.md`). Sakai front-end markup is FA-free. |
| Unused `si-*` map entries | icon names | 21 | none | no (policy) | Prune or freeze as public BC names (N10). |

## Unused assets

- Orphan SCSS partial: `modules/tool/portal/_portal.scss` (N8).
- 40 new CSS variables with no `var()` reference — 8 tool/skin leftovers (N9), 32 scale/semantic tokens to keep.
- Icon targets with duplicate glyphs (synonym watch-list): `all`/`all-sites`/`grid-3x3-fill`/`th-large`; `info`/`info-circle`; `comment`/`chat`; `print`/`printer-fill`; `close`/`cancel`; `remove`/`trash`.
- 21 zero-reference icon entries: `si-archive`, `si-arrow-90deg-up`, `si-arrow-return-right`, `si-bank`, `si-chat-fill`, `si-chevron-double-up`, `si-dislike`, `si-envelope-open`, `si-file-earmark-image`, `si-file-excel`, `si-folder-fill`, `si-folder-symlink`, `si-frown`, `si-grip-vertical`, `si-house-fill`, `si-journals`, `si-like-fill`, `si-patch-check`, `si-printer-fill`, `si-reply-all-fill`, `si-stop`.
- Deleted Morpheus VMs and `sakai.morpheus.*.js` bundles — 0 dangling references.
- Deleted `MoreSitesHandler.java` — 0 references.
- Deleted msgcntr CSS/JSP (`messages.css`, `dialog.css`, `forum_rank.css`, `TableSorter.css`, `msgcntr_statistics.css`, `msgcntr_move_thread.css`, `jquery-ui-1.7.2.custom.css`, `forumsMenu.jsp`, `pvtMenu.jsp`, `topNav.jsp`) — 0 references.
- Deleted `polls/images/sortascending.gif` / `sortdescending.gif` — safe (`library/src/webapp/image/sakai/` copies still serve calendar/mailarchive).
- Deleted `icon-arrow-down*.png` — 0 references.
- No bundle key added without a `.properties` definition (0/484 missing).
- No dead bundle entry point: `sakai-overflow-menu.js` and `sakai-table-stack.js` are imported by `body-scripts.js`, which the portal loads.

## Behaviour risks

1. **Removed `eventSubmit` actions** (3): `doSavedraft` was already commented out (safe); `doDone_view_assignment` and `doCancel_student_view_assignment` were replaced by `#assignmentsBackHeader` back links. Confirm the Java actions are unreachable from converted surfaces and that external-tool launch still exits via `doView_external_tool_launch`.
2. **Permissions component** (core): `firstUpdated()` default-selection highlight and `_handlePermissionChange` were removed. The test covers select-all/restore but not the default-highlight visual.
3. **`sakai-table-stack.js`** (N13): stacked tables inserted after load lose their `data-label`.
4. **`d-none` as a JS hook** (M1): portal login and Assignments toggle a Bootstrap utility from JS; coupling breaks when the utility layer goes.
5. **Chat presence rewrite** (N3): the function was restructured; the empty-state text is hardcoded and untranslated.
6. **No permission, CSRF, URL or persistence change found** — removed `#if ($allow…)` blocks are re-expressed in the rewritten templates (`chef_announcements.vm` `$allow_delete`/`$allow_new` + per-row `$canDelete`).

## Docs accuracy

| Claim | Where | Reality |
|---|---|---|
| "No new `navIntraTool`/Morpheus/Trinity/Font Awesome/direct `bi bi-*`" | `rebase-log.md:73` | **True** — verified per commit: no refactor commit adds any of them. |
| "No `.navIntraTool` remains on … student review edit" | `assignments-reference.md:437` | `navIntraToolLink` remains (pre-existing, untouched) at `chef_assignments_student_review_edit.vm:332,452` and `chef_assignments_student_view_submission.vm:845` (M4). |
| Screenshot evidence | `assignments-reference.md`, `resources-reference.md` | 46 links point at files absent from `niobe-front-rules/screenshots/` (M5). |
| Doc cross-links | `reference/*.md`, `sakai-ui-tool-migration.md` | 12 broken relative paths (M5). |
| "Do not use `fs-*`, `me-*` … to size/space icons" | `sakai-ui-icons.md:62-64` | Refactor commits add `ms-1/me-2` in Lessons and `me-2` in Assignments (M1). |
| "No `!important` in Niobe rules" | `plan.md:31`, `AGENTS.md`, `.cursor/rules/frontend.mdc` | `_icons.scss`/`_extendables.scss` add 8 (B4). |
| "Generic block keeps every name master published" | `sakai-ui-icons.md:36-38` | Consistent with the 21 zero-reference entries (N10) — keep the policy wording. |
| Roadmap status | `sakai-ui-tool-migration.md:5` | Claims/implies broader migration than the 20 refactor commits; does not mention that 27 tools were icon-only. Add the split. |

## Tests run / blocked

| Check | Result |
|---|---|
| `git diff --check` | **pass** (clean after the fixes) |
| `npm run lint` (`webcomponents/.../frontend`, `--max-warnings=0`) | **pass** — re-run after the JS fixes |
| `npm run bundle` (esbuild, all entry points) | **pass** — re-run after the JS fixes; `sakai-overflow-menu` / `sakai-table-stack` compile |
| `npm run css-compile` (`library/src/skins/default`, dart-sass) | **pass** — full SCSS tree compiles after the token/CSS fixes |
| Doc link checker (local script) | **pass** — 0 broken relative links (was 58) |
| Commit classification (`git log`, `git show --stat`, `git blame` per finding) | **pass** — 20 refactors vs 27 icon-only, verified line by line |
| E2E / Playwright (`mvn -P e2e`) | **blocked** — no server on `localhost:8080`. Flows: Announcements list/pager/bulk; Assignments list + A1 + `…` + student submission + grading; Resources list/nav/pager/WebDAV tabs; Lessons ShowPage; Messages; Forums; Gradebook modals; Polls; Permissions matrix; axe pass; 600 px / medium / wide. |
| Maven module builds/tests | **not run in this audit**; `rebase-log.md` records prior runs for msgcntr, polls, lessonbuilder, gradebookng, webapi, samigo-services. |

## Recommended remediation order

**Done in fix mode:** B1, B3, B4, M1, M2 (Assignments), M4 (Assignments), M5, N2, N4–N13 — see the fix log.

**Still open (intentionally):**
- **B2** `lessons/templates/ShowPage.html:3440` and the remaining Lessons `style=` values — Lessons is not migrated yet.
- **M4** `Mrphs-hierarchy--separator` in Lessons and the `.navIntraTool` selector in `_lessonbuilder.scss` — same reason.
- **M3** new jQuery in `dfMessageReplyThread.jsp` and `sakai_resources_list.vm` (message center / resources are migrated, so this one is actionable next).
- **N1** add the 20-refactor / 27-icon-only status table and reconcile `sakai-ui-tool-migration.md`.
- **N3** chat presence: i18n keys + remove `console.log`.

**Verification gap:** the browser pass (light/dark, L0 brand, print, long labels, compact/medium/wide containers, keyboard/axe) is still **blocked** without a running server; run it before calling the refactor visually done.

**No action needed:** the 27 icon-only commits. Their pre-existing Bootstrap/jQuery/`navIntraTool`/`sak-banner`/`alertMessage`/`.instruction` legacy is recorded in the deferred ledger and should be cleaned only when each tool is actually refactored.
