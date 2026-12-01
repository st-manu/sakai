# Video Training — Niobe reference

Modules/engines: `video-training` (api · impl · tool), **Spring MVC + Thymeleaf**, DataTables,
Sakai `sakai-reorderer`, Plyr/HLS · Status: **All phases shipped; full verification complete**
Prompt: [`tool-navigation-refactor-prompt.md`](../tool-navigation-refactor-prompt.md) ·
Model: [`navigation-model.md`](../navigation-model.md) ·
Chrome: [`library/docs/sakai-ui-chrome.md`](../../library/docs/sakai-ui-chrome.md) ·
Roadmap: [`sakai-ui-tool-migration.md`](../sakai-ui-tool-migration.md)

This tool is a single webapp with eleven user-visible surfaces and no second view engine. The
refactor covers all of them.

## 1. Module / engine matrix

| Module | Engine | Entry point | Templates | JS | Tests |
|---|---|---|---|---|---|
| `video-training/tool` | Spring MVC + Thymeleaf (WAR) | `mvc/VideoTrainingController.java` | `WEB-INF/templates/video-training/*.html`, `fragments/*.html` | `js/video-training-list.js`, `-edit.js`, `-details.js`, `-categories.js` | `VideoTrainingController*Test.java`; E2E `VideoTrainingTest.java` |
| `video-training/impl` | Spring services, Hibernate, scheduled jobs | `impl/service/*`, `impl/job/*` | — | — | `VideoTrainingServiceImplTest`, jobs, provider tests |
| `video-training/api` | API + models | `api/service/*`, `api/model/*` | — | — | — |
| `library/src/skins/default` | SCSS skin | `tool.scss` → `modules/tool/video-training/_video-training.scss` (730 lines) | — | — | — |
| Portal registration | tool XML | `WEB-INF/tools/sakai.video.training.xml` (`sakai.video.training`) | — | — | E2E `SakaiHelper.toolClick("Video Training")` |

No `.navIntraTool` exists outside the shared `fragments/common.html` menu fragment. No
`actionToolBar` / `actionToolbar` markup. The tool is **not** JS-generated navigation: the menu is
server-rendered by the fragment.

## 2. Current tree (before)

```text
Video Training (portal tool, portal breadcrumb = site › Video Training)
├─ navIntraTool (flat chip row, repeated on nearly every page)
│  ├─ Library            → /videos                 current chip
│  ├─ Add video          → /videos/new             current chip on the form
│  ├─ Upload jobs        → /upload-jobs            managers
│  ├─ Categories         → /categories             categories.manage
│  ├─ Analytics          → /analytics              analytics permission
│  ├─ Favorites          → /favorites              view permission
│  └─ Watch later        → /watch-later            view permission
├─ Library (H1 "Video Training")
│  ├─ Search + Clear                       D (ad-hoc toolbar)
│  ├─ Cards / Table view toggles           D
│  ├─ Viewable / Manageable icon toggles   D/M (only manage-own, not manage-all)
│  ├─ Publication status legend (collapse) help
│  ├─ Categories offcanvas + tree links    D
│  ├─ Card grid: card <a> wraps title, category badges AND the favourite/watch-later <form>s
│  ├─ Manager card strip: Edit, Delete, Publish/Submit/Approve/Reject/Withdraw/Archive/Restore
│  ├─ Table: Title (+ favourite/watch later + same action strip), Visibility, Status, Release, Retract
│  ├─ DataTables sorting (column-index maps are out of sync with the template)
│  ├─ Pager: first/prev/next/last + page size       D
│  └─ Empty: info banner, no action
├─ Favorites        → same list shell, H1 "Favorites", empty info banner
├─ Watch later      → same list shell, H1 "Watch later", empty info banner
├─ Upload jobs      → table (Title, Provider, Status, Submitted, Updated) + "OAuth credentials"
├─ Categories       → inline "Add category" card + tree rows (drag, up/down, edit modal, delete) + pager
├─ Analytics        → category filter + table (Video, Views, Unique viewers) + "Back"
├─ OAuth credentials → superuser-only form, no nav at all, Save + "Back" text link
├─ Video detail (L2, H1 = video title)
│  ├─ No R; bottom "Back" primary button
│  ├─ Withdraw + Archive  (both btn-primary on a published video)
│  ├─ Edit (pencil icon-button), Delete (trash icon-button)
│  ├─ Publish / Submit for approval / Approve / Reject approval / Publish / Restore to draft
│  ├─ Player, processing banner, source-deleted badge
│  ├─ Metadata <dl> (managers only), description
│  └─ No A2 object views
├─ Add video (L3, H1 "Add video")   → flat form; Save + "Back"; nav still visible with Add current
├─ Edit video (L3, H1 "Edit video") → same form; Save + "Back"
└─ Category delete (L3)             → impact cards + Delete primary + Cancel
```

## 3. Inventory

Roles are the **target** classification; “Current” records what exists today.

| Label | Bundle key | Source | Destination | Role | Zone | Current state | Scope | Permission | Notes |
|---|---|---|---|---|---|---|---|---|---|
| Library | `video.training.menu.library` | `fragments/common.html` menu | `/videos` | A1 | Tool nav | Current chip, clickable; no `aria-current` | Tool | `canView` for the list, managers get manageable mode | Home |
| Add video | `video.training.menu.add` | menu + `list.html` toolbar | `/videos/new` | P0-S | Page header + empty state | Nav peer + duplicate secondary button | Tool | `canManage && !isGlobalSite` | Must become one primary |
| Upload jobs | `video.training.menu.uploadJobs` | Library header `…` | `/upload-jobs` | P3 admin utility | Page header `…` | Flat peer | Tool | `canManage` | R back to parent |
| Categories | `video.training.menu.categories` | Library header `…` | `/categories` | P3 admin utility | Page header `…` | Flat peer | Tool | `canManageCategories` | R back to parent |
| Analytics | `video.training.menu.analytics` | Library header `…` | `/analytics` | P3 admin utility | Page header `…` | Flat peer | Tool | `canAnalytics` | R back to parent |
| Favorites | `video.training.favorites` | menu | `/favorites` | A1 | Tool nav | Flat peer | Tool | `canView` | User list |
| Watch later | `video.training.watchLater` | menu | `/watch-later` | A1 | Tool nav | Flat peer | Tool | `canView` | User list |
| OAuth credentials | `video.training.credentials` | `upload-jobs.html` header | `/credentials` | P3 (link to form) | Header `…` | Primary button in page header | Global admin | `securityService.isSuperUser()` | Not in nav today; reachable only from Upload jobs |
| Search | `video.training.search.label/submit/clear` | `list.html`, `preferred-videos-list.html`, `categories.html` | GET same page | D | List toolbar | Ad-hoc `.vt-search-view-toolbar` + Bootstrap form | List | — | Keep server GET |
| Cards / Table | `video.training.view.mode.*` | `list.html`, preferred fragment | GET `viewMode` | D | List toolbar | Icon buttons, `title` + `aria-label` | List | — | Session-backed view mode |
| Viewable / Manageable | `video.training.access.mode.*` | `list.html` | GET `accessMode` | D scope | List toolbar | Two icon toggles with tooltips | List | `canManageOwn && !canManageAll` | Classified as a **scope filter**, not M |
| Category filter | `video.training.categories` | `list.html` offcanvas | GET `categoryId` | D | List toolbar + offcanvas | Always-present trigger; tree links; Clear | List | — | Keep offcanvas; re-label “Filter by category” |
| Publication status legend | `video.training.status.legend.*` | `list.html` | — | Help | List | Bootstrap collapse + inline utilities | List | managers, not global | Always-visible `.vt-status-legend__body` (revision) |
| Pager | `video.training.pagination.*` | `fragments/pager-controls.html` | GET `page/size` | D | List footer | `.sakai-table-toolBar` + custom buttons | Lists | — | Names clash with shared pager; reuse `.sakai-table-pager*` |
| Card link | — | `fragments/video-library.html` | `/videos/{id}` | Row/object link | Cards | Outer `<a>` also wraps forms (invalid) | Row | view | Restructure card |
| Favourite | `video.training.favorites.add/remove` | `video-library` preference buttons | POST `/favorite` (+ `/ajax`) | Row data action | Card/row | Icon-only, 4 icon states, AJAX | Row | `canView` | Keep AJAX hook; add `aria-pressed` |
| Watch later | `video.training.watchLater.add/remove` | same | POST `/watch-later` (+ `/ajax`) | Row data action | Card/row | Same | Row | `canView` | Same |
| Edit | `video.training.edit` | `video-library`, `details.html` | `/videos/{id}/edit` | P1 (row) / P0-O (detail) | Row menu / object header | Pencil icon-button | Object | manage/owner | |
| Delete | `video.training.delete` | same | POST `/videos/{id}/delete` | P4 | Row menu / object `…` | Trash icon-button, no confirmation | Object | manage/owner | Keep POST; add confirmation? |
| Publish | `video.training.publish` | `video-library`, `details.html` | POST `/publish` | P1 (detail) / row action | Object header / row menu | `btn-primary` strip | Object | manage + status | |
| Submit for approval | `video.training.submitApproval` | same | POST `/submit-approval` | P1 | Object header / row menu | `btn-primary` strip | Object | manage, moderation, !canApprove | |
| Approve | `video.training.approve` | same | POST `/publish` | P1 | Object header / row menu | `btn-primary` strip | Object | canApprove + PENDING | |
| Reject approval | `video.training.rejectApproval` | same | POST `/reject-approval` | P3 | Object `…` / row menu | `btn-primary` strip | Object | canApprove + PENDING | |
| Withdraw | `video.training.withdraw` | same | POST `/withdraw` | P3 | Object `…` / row menu | `btn-primary` strip | Object | manage + PUBLISHED | |
| Archive | `video.training.archive` | same | POST `/archive` | P3 | Object `…` / row menu | `btn-primary` strip | Object | manage + PUBLISHED | |
| Restore to draft | `video.training.restoreDraft` | same | POST `/restore-draft` | P3 | Object `…` / row menu | `btn-primary` strip | Object | manage + ARCHIVED | |
| Back | `video.training.back` | `details.html`, `edit.html`, admin pages | `/videos` | R / flow exit | Bottom of page | Primary button on detail, secondary elsewhere | — | — | Replace with R on detail, footer Cancel on flows |
| Add category | `video.training.categories.add` | `categories.html` | POST `/categories` | P0-F (inline) | Inline form | Card with Save | Categories | `canManageCategories` | **Exception:** stay inline (one-field task) |
| Edit category | `video.training.categories.edit` | `categories.html` modal | POST `/categories` | Row action | Row `…` | Icon-button + modal | Categories | `canManageCategories` | |
| Move up / down | keys **missing** (`video.training.categories.reorder.up/down`) | `categories.js` | JS reorder POST | Row action | Row `…` | Icon-buttons with broken aria-label | Categories | `canManageCategories` | Add bundle keys |
| Drag category | `video.training.categories.drag` | `categories.js` (shared reorderer) | POST `/categories/reorder` | Row action (pointer/keyboard) | Row handle | Drag handle | Categories | `canManageCategories` | Replaced by nested `sakai-reorderer` |
| Delete category | `video.training.categories.delete.aria` | `categories.html` | `/categories/{id}/delete` | P4 (row) | Row `…` | Red icon-button | Categories | `canManageCategories` | Confirmation page |
| Confirm delete | `video.training.categories.delete.confirm` | `category-delete.html` | POST | P0-F | Form footer | Primary + Cancel | Categories | `canManageCategories` | Use danger button |
| Save (video) | `video.training.form.submit` | `edit.html` | POST `/videos` | P0-F | Form footer | `.vt-form-actions` Save + Back | Video form | manage | |
| Fetch metadata | `video.training.metadata.fetch` | `edit.html` | POST `/videos/metadata` | P2 (form helper) | Form | Secondary button | Video form | manage | Keep AJAX |
| Use title / description | `video.training.metadata.use*` | `edit.html` | JS | Form helper | Suggestion box | Link-buttons | Video form | manage | Keep |
| Manage categories | `video.training.categories.manage` | `edit.html` | offcanvas | Form helper | Form | Secondary button + offcanvas | Video form | manage | Use choice group |
| Save (credentials) | `video.training.form.submit` | `credentials.html` | POST `/credentials` | P0-F | Form footer | Save + Back | OAuth form | superuser | |
| Authorize with Google | `video.training.credentials.youtube.authorize` | `credentials.html` | `/credentials/youtube/connect` | P1 | OAuth form | Secondary button | OAuth form | superuser | Keep; show status as text |
| Filter analytics | `video.training.search.submit/clear` | `analytics.html` | GET `categoryId` | D | List toolbar | Label says Categories; button says Search | Analytics | `canAnalytics` | Label “Filter” |
| Analytics video link | — | `analytics.html` | `/videos/{id}` | Row link | Table | Plain link | Analytics | `canAnalytics` | Pass `returnTo=/analytics` |
| Upload job video link | — | `upload-jobs.html` | `/videos/{id}` | Row link | Table | Plain link | Upload jobs | manage | Pass `returnTo=/upload-jobs` |
| Back links (admin) | `video.training.back` | analytics, upload jobs, credentials | `/videos` | R today | Page bottom | Plain/secondary link | — | — | Replaced by A1 (admin) or flow Cancel (credentials) |

### Forms, tables and states inventory

| Surface | Fields / columns | Current markup | Notes |
|---|---|---|---|
| Video form | title (required), description, source mode (3 radios), provider hidden, external source + inherit checkboxes, upload file + storage destination, resources select, visibility scope, publication status, release/retract datetime, category checkboxes | Bootstrap `form-control/form-select/form-check`, `.vt-form-section`, custom grid; no sections, no required marker | Preserve ids: `title`, `description`, `sourceMode*`, `sourceReference`, `inherit*`, `nativeFile`, `storageDestination`, `existingResourceReference`, `visibilityScope`, `publicationStatus`, `releaseDate`, `retractDate`, `categoryIds`; data-* contract on the form |
| Categories | name, parent; rows | Form sections + nested reorderer + modal | Keep `#vt-category-root-body`, `#vtCategoryModal`, `#vt-category-modal-*`, `data-category-id`, reorder URL |
| Credentials | client id, secret, read-only refresh token | Cards + Bootstrap grid | Keep names `youtubeClientId`, `youtubeClientSecret` |
| List table | Title, Visibility, Publication status, Release, Retract (+ actions) | Bootstrap `table` + DataTables | Raw enums; action strip in title cell; no `thead` actions column |
| Analytics table | Video (thumb/title/badges), Views, Unique viewers | Bootstrap table | Thumbnail video/img with retry |
| Upload jobs table | Title (link + error), Provider, Status, Submitted, Updated | Bootstrap table | Status already localized |
| Empty states | videos, favorites, watch later, categories, analytics, upload jobs | `sak-banner-info` with text only | No action |
| Banners | success / error / info / warn | `sak-banner-*` | Keep message semantics |
| Loading | HLS processing banner; thumbnail retry | info banner + JS retry | No skeleton/spinner |

## 4. Browser findings (localhost:8080, Playwright)

Environment: local Tomcat at `http://localhost:8080`, site `TEST_001`, users `instructor1`
(maintain), `student011` (access), `admin`. Screenshots: [`screenshots/vt-*.png`](../screenshots/).
The tool renders **inline** inside `.sakai-page-content` (not an iframe) in this build, so the
portal overflow script is available.

| Check | Result |
|---|---|
| Instructor nav | Seven equal chips: Library, Add video, Upload jobs, Categories, Analytics, Favorites, Watch later. |
| Student nav | Library, Favorites, Watch later only; Analytics hidden (confirmed). |
| Current item | Rendered as a chip/link; **no `aria-current`**; only the portal tool crumb has `aria-current="page"`. |
| List H1 | “Video Training” (repeats the breadcrumb); student and instructor. |
| Add video | Exists both as a nav chip and a header button; the form still shows the full nav with Add current. |
| Detail | No R; bottom “Back” primary button; Withdraw + Archive both primary; Edit/Delete icon-only; metadata below. |
| Row actions | Inline strip under the title: pencil, trash, Publish/Withdraw/Archive, etc. Not in a `…` menu. |
| Table at compact (390 px) | Horizontally clipped; only the Title column is visible. Nav collapses into “Tool options” (`.navIntraToolMobile`). |
| Cards | Card `<a>` contains the favourite/watch-later `<form>`s (invalid interactive nesting). |
| Categories | Up/down buttons render `[missing key (mre): bundle.video-training video.training.categories.reorder.up/down]` in the aria-label (missing bundle keys). Pager says “Show 1 items per page” because `size` is set to the total count. |
| Analytics | Filter label “Categories”, submit button “Search”; table has no wrapper; bottom “Back” is visually a text link. |
| Upload jobs | “OAuth credentials” is a primary button in the page header even though it is a superuser utility. |
| Credentials | No intra-tool nav and no R; Save + “Back” text link; authorization help prints a raw URL. |
| Empty states | Plain info banners; no primary action. |
| Click count | Open a video from the library: **1** click. Instructor add video: Add (1) → fill → Save (2) → library. Manage a video from the row: 1 click. |
| Console | No console errors observed during the walk-through. |

## 5. Diagnosis

| Area | Finding |
|---|---|
| Navigation F1 | Flat soup: places, create, admin and user lists share one chip row and one weight. |
| F2 | The global menu is re-emitted on detail and both video forms; “Add video” is current on the form. |
| F3 | Current item is a clickable chip; no `aria-current`. |
| F6 | Add video is a peer destination, not P0-S; it is duplicated as a button. |
| F8 | Row/lifecycle actions live in a strip inside the title cell and in the page action row. |
| F9 | “Library” vs page title “Video Training”; generic “Back”; access mode only icon+tooltip. |
| F13 | The list repeats the tool name as H1. |
| F15 | “Back” is a primary button on detail and a secondary/plain link on flows and admin pages. |
| F16 | No zone split: Withdraw/Archive are both primary; Save is in the form footer but the page header/action strip mixes object actions. |
| F12 | `.navIntraToolMobile` is an all-or-nothing dropdown; no P1/P2 tiers; no `…` for utilities. |
| Legacy markup | `.navIntraTool`, `sak-banner-*`, Bootstrap `table`, `form-*`, `btn`, grid/spacing utilities, `text-muted`, `d-flex`, `col-*`, `row g-4`, `me-*`, `mb-*`, inline `style`. |
| Tables | No `.sakai-table`, `__primary`, `--stack`, `data-label`, actions column, row `…`; raw enums; DataTables index maps do not match the rendered columns (`context`/`lesson` indexes are dead). |
| Forms | No `.sakai-form-section` / `.sakai-form-field` / `.sakai-form-label.required` / `.sakai-form-choice-group`; no `.sakai-actions`; Back is a secondary button. |
| Empty states | Info banner only; no P0-S; no “browse library” exit. |
| Responsive | Viewport `@media (max-width: 1199.98px)` hides thumbnails; no container queries; table clips; header does not tier. |
| Accessibility | A1 current has no `aria-current`; icon-only controls sometimes rely on `title`; cards nest forms in an anchor; visibility/status badges are icon+tooltip only (colour/icon-only status); category reorder buttons have broken accessible names. |
| i18n | Missing `video.training.categories.reorder.up/down`; hardcoded English `aria-label="Cards view"`, `aria-label="Table view"`, `aria-label="Close"`, `Video player`, `Video thumbnail`; raw enum labels (`COURSE`, `DRAFT`, provider types). |
| Print | No `.sakai-no-print`; filters, actions, nav and pager print. |
| CSS | `!important`, raw `0.2s` / `#000` / `rgba()`, old `$standard-*`/`--sakai-*-color-*` aliases, viewport media query, dead `.vt-caption*`, `.vt-transcript`, `.vt-category-child-*`, `.vt-view-switch-label`, `.vt-category-table`. |

## 6. Target tree and surfaces

```text
Video Training
├─ A1 Library (home)                     P0-S Add video (managers, not global site)
│  ├─ D: search, scope (All / Mine), cards/table, category filter, pager
│  ├─ Table/cards: __primary title, category/status text, row/card `…`
│  │  ├─ Edit                              row P1
│  │  ├─ Publish / Submit / Approve        row P1/P2 (state)
│  │  ├─ Withdraw / Archive / Restore      row P3
│  │  └─ Delete                            row P4 (separated)
│  ├─ Favourite / Watch later              row data actions (icon + aria-pressed)
│  └─ Empty: Add video (managers) / no-videos message
├─ A1 Favorites                           D search/view/pager; empty → Browse library
├─ A1 Watch later                         same
├─ Admin utilities (P3 in the Library header `…`, permission-gated)
│  ├─ Categories                          R back; inline add form; nested sakai-reorderer; row `…` Edit/Delete
│  ├─ Analytics                           R back; D category filter; table; empty state
│  └─ Upload jobs                         R back; table; P3 OAuth credentials (superuser) in `…`
├─ L2 Video detail
│  ├─ R ← Back to Library / Favorites / Watch later / Analytics / Upload jobs (origin)
│  ├─ A1 current = origin surface
│  ├─ P0-O Edit
│  ├─ P1 lifecycle primary: Publish / Submit for approval / Approve
│  ├─ P3 Withdraw / Archive / Restore to draft / Reject approval
│  ├─ P4 Delete
│  └─ No A2 (there are no object views)
├─ L3 Add video                           P0-F Save; footer Cancel → Library
├─ L3 Edit video                          P0-F Save; footer Cancel → origin (Video detail; list when opened from a row)
├─ L3 OAuth credentials                   P0-F Save; footer Cancel → Upload jobs
└─ L3 Delete category                     P0-F Delete (danger); footer Cancel → Categories
```

No bulk selection exists, so there is **no P0-B** and none will be invented. Admin surfaces are
P3 utilities in the Library header `…`, with an R back link from each admin surface. Ordinary peer
views (Favorites, Watch later) stay in A1.

### Surface contracts

| Surface | Header | Navigation | Actions | Data / forms | Exit |
|---|---|---|---|---|---|
| Library | H1 “Library”, P0-S Add video, P3 admin `…` | A1 views only | P0-S; D; row `…` | Table/cards, toolbar, pager, empty | Portal |
| Favorites / Watch later | H1, no P0 | A1 views only | D; row `…` | Table/cards, toolbar, pager, empty | Portal / A1 |
| Video detail | H1 video title, R, P0-O Edit, P1 lifecycle | A1 current = origin | P0-O, P1, P3/P4 in `…` | Player, metadata, description | R |
| Add / Edit video | H1 task | none | P0-F + Cancel | Sectioned form | Footer Cancel |
| Categories | H1, R back | none | P0-F inline; visible move controls; row `…` Edit/Delete | Inline create + nested reorderer + edit modal | R |
| Analytics | H1, R back | none | D | Toolbar + table + empty | R |
| Upload jobs | H1, R back | none | P3 OAuth in `…` | Table + empty | R |
| OAuth credentials | H1 | none | P0-F + Cancel | Sectioned form | Footer Cancel |
| Delete category | H1 | none | P0-F danger + Cancel | Impact summary | Footer Cancel |

### Action placement

- **R** only on Video detail. It is `.sakai-back-link`, labelled with the real origin
  (“Back to Library”, “Back to Favorites”, …) and preserves the list URL/filters through an
  optional, validated `returnTo` parameter. Old URLs still work.
- **Flows** (Add, Edit, OAuth, Delete category) have **no header R**; the footer Cancel is the exit.
- **P0-S** Add video: page header on Library and repeated in the empty state. **Categories** keeps
  its inline create form (documented exception) so the one-field task stays two clicks.
- **P0-O** Edit on detail; **P1** the single applicable lifecycle action; **P3/P4** in `…`.
- **P0-F** Save / Delete in `.sakai-actions`.
- No Save/Submit/bulk in a page header; no duplicate footer Cancel.

## 7. Mapping (current → target)

| Current | Target |
|---|---|
| `.navIntraTool` chips | `.sakai-tool-nav` A1 (Library / Favorites / Watch later); admin utilities in the header `…` |
| Add video nav chip + toolbar button | Single P0-S in `.sakai-tool-header__actions` + empty state |
| Library H1 “Video Training” | H1 “Library” (breadcrumb owns the tool name) |
| Current chip `<span class="current">` | current nav item with `aria-current="page"` |
| Bottom “Back” primary button (detail) | `.sakai-back-link` R at the top, origin-aware |
| “Back” secondary/text links (flows/admin) | Flow footer `Cancel` (ghost); admin surfaces stay on A1 |
| Withdraw + Archive primary buttons | P3 utilities in `…`; Edit P0-O; lifecycle P1 |
| Inline row action strip | trailing `.sakai-table__actions` / card `…` menu |
| `sak-banner-*` | `.sakai-banner sakai-banner--*` |
| Bootstrap tables | `.sakai-table sakai-table--stack`, `__primary`, `__nowrap`, `data-label`, `__actions` |
| Raw enum visibility/status | localized text (+ icon where useful), never colour-only |
| Bootstrap forms | `.sakai-form-section` / `__title`, `.sakai-form-field`, `.sakai-form-label.required`, `.sakai-form-control`, `.sakai-form-choice-group`, `.sakai-form-help`, `.sakai-errors` |
| `.vt-form-actions` Save + Back | `.sakai-actions` Save (primary) + Cancel (ghost) |
| `.vt-search-view-toolbar` / `.vt-pagination` | `.sakai-table-toolbar` + `.sakai-table-pager*` |
| Card `<a>` wrapping forms | link covers only media/title; forms are siblings |
| Inline “OAuth credentials” primary button | P3 in Upload jobs header `…` |
| `.vt-status-legend` collapse | Always-visible `.vt-status-legend__body` with the title integrated |
| Viewport thumbnail media query | `@container sakai-tool` |
| 730-line legacy SCSS | token-based SCSS, no `!important`, dead classes removed |

## 8. Zones and priorities

| Surface | Page header | List toolbar | Object header | Footer | Overflow `…` |
|---|---|---|---|---|---|
| Library | H1, Add video (P0-S) | search, scope, view, category, pager | — | — | none (row menus separate) |
| Favorites / Watch later | H1 | search, view, pager | — | — | none |
| Video detail | H1, R, Edit (P0-O), lifecycle (P1) | — | A1 current | — | Withdraw/Archive/Restore/Reject (P3), Delete (P4) |
| Add / Edit | H1 | — | — | Save (P0-F), Cancel (ghost) | — |
| Categories | H1, R | — | — | inline Save (P0-F) | visible Move up/down; row `…`: Edit, Delete (P4) |
| Analytics | H1, R | category filter (D) | — | — | — |
| Upload jobs | H1, R | — | — | — | OAuth credentials (P3, superuser) |
| Credentials | H1 | — | — | Save (P0-F), Cancel | — |
| Delete category | H1 | — | — | Delete (P0-F danger), Cancel | — |

P1 max 1 (the lifecycle action), P2 max 2 (metadata fetch is a form helper, not a header action),
P3/P4 always in `…`. No surface has two P0s; no page header holds Save, bulk or object actions.

## 9. Responsive plan

| Tier | Container | Header | Collapsed |
|---|---|---|---|
| Compact | `< 36rem` | R + P0 only | P1/P2/P3/P4 in `…` (detail) |
| Medium | `36rem–47.999rem` | R + P0 + P1 | P2/P3/P4 in `…` |
| Wide | `>= 48rem` | R + P0 + P1 + P2 | P3/P4 in `…` (persistent when they exist) |

- Use `@container sakai-tool` in tool SCSS; add `.sakai-tool-body` to the tool root for correctness
  even though `.sakai-page-content` already defines the container.
- A1 wraps; no count-based collapse, no `Tool options` dropdown. The current item stays visible
  (`aria-current`).
- Tables use `--stack` + `data-label`; cards drop to one column; table thumbnails stay in the
  stacked row instead of a viewport media query.
- Category offcanvas stays available at all widths; it is D, not navigation.
- Test compact/medium/wide, long German/Spanish labels, light/dark/L0 brand and print.
- No FAB.

## 10. Shared primitives and code changes

| Need | Change |
|---|---|
| Header / back / nav / tables / forms / banners / actions / overflow | Reuse shared `sakai-*` primitives |
| Destructive confirmation button | `.sakai-btn-danger` (+ `a[href].sakai-btn-danger`), using `--sakai-status-error-*` tokens; shipped in Phase 2 |
| Stacked table header | Fixed `_sakai-table.scss` `flex-wrap: balance` (invalid) to `wrap` in Phase 3 |
| Admin utilities in `…` | Shared `adminMenu` fragment in `common.html`; P3 links with a back link on the destination. Ordinary peers stay in A1 |
| Empty state | Shared `.sakai-empty-state` (text + P0-S or a secondary browse link) |
| Status text | Localized labels from `video.training.status.*`, `visibility.*`, provider type keys; no new colour system |
| Overflow menus | Shared `sakai-overflow-menu` + `sakai-overflow-menu__separator`; one per row/card |
| Return origin | Optional `returnTo` (validated by existing `resolveReturnPath`) on detail/edit links; no URL removal |
| JS | Keep DataTables (fix column maps), preference AJAX, status AJAX, shared `sakai-reorderer`, Plyr/HLS; add focus return after overflow actions |

## 11. Phase plan

| Phase | Scope | Surfaces | Depends on | Verification | Docs |
|---|---|---|---|---|---|
| **1** | Target design and phase plan | all | discovery | this review | this file |
| **2** | Navigation shell: header, R, A1, P0-S/P0-O, admin `…`, remove `navIntraTool`, flow exits, origin `returnTo` | all templates + `common.html` + controller model attrs + bundle keys | 1 | Playwright nav by role, `aria-current`, no `navIntraTool`, compact/medium/wide header | reference nav |
| **3** | Tables and lists: toolbar, columns, `__primary`, row/card `…`, stacked, empty, pager, status/visibility labels | Library, Favorites, Watch later, Analytics, Upload jobs, Categories tree | 2 | Playwright list/table/cards, pager, row menu, empty states, widths | reference tables |
| **4** | Forms: sections/fields/choices/required/errors, `.sakai-actions`, category create/edit/delete, credentials | Add, Edit, Categories form+modal, Credentials, Delete category | 2 | Playwright add/edit/cancel, source modes, categories, credentials, validation | reference forms |
| **5** | Rest: detail player/metadata, banners/states, tokens/SCSS cleanup, responsive/print/a11y/i18n, dead CSS | all | 2–4 | full matrix: light/dark/brand/print, keyboard, long labels, no console errors | reference complete |

Why this split: one engine, but eleven surfaces. Navigation is a single coherent commit; tables and
forms are independent layers that can ship without blocking each other, and the rest phase absorbs
the SCSS/token/i18n cleanup after the markup stabilises. Each phase keeps the tool usable.

**Riskiest decisions (need explicit approval):**

1. **Admin utilities in the header `…`** (Upload jobs, Categories, Analytics) instead of A1 or a
   second nav. Keeps URLs and permissions; each surface renders R back to the parent.
2. **R on detail only**, with origin-preserving `returnTo`; flows rely on footer Cancel. This
   removes the bottom “Back” button.
3. **Lifecycle actions demoted**: Edit becomes P0-O; Publish/Submit/Approve P1; Withdraw/Archive/
   Restore/Reject P3; Delete P4 with a confirmation step.
4. **Categories keeps an inline create form** (no header P0-S) as a deliberate efficiency exception.
5. **No bulk actions/FAB**: none exist today; the list will not gain selection.
6. **Table sorting stays DataTables**; column order is preserved and the stale index maps are fixed.

## 12. Phase log

### Phase 2 — Navigation shell (shipped)

- Replaced `fragments/common.html :: menu` with `toolNav(current, canManage, canAnalytics, canView, canManageCategories)`:
  one `.sakai-tool-nav` for Library / Favorites / Watch later and a second **Manage** nav for
  Upload jobs / Categories / Analytics. Current item uses `is-active` + `aria-current="page"`.
- Added `.sakai-tool-header` to every surface: view H1 (`Library`, `Favorites`, `Watch later`,
  video title, `Categories`, `Analytics`, `Upload jobs`, `OAuth credentials`, `Delete category`).
- Library header: P0-S **Add video** (single action, hidden on the global site). Removed the duplicate
  nav entry and the toolbar button.
- Video detail: R `.sakai-back-link` (origin-aware), P0-O **Edit**, P1 lifecycle action
  (Publish / Submit / Approve), P3/P4 in a persistent `…`, and hidden forms referenced by
  `form="…"` so the menu buttons keep the shared overflow styling. Removed the bottom Back button.
- Upload jobs: OAuth credentials moved from a primary header button to a P3 `…` entry for
  superusers.
- Flows (`Add video`, `Edit video`, `OAuth credentials`, `Delete category`) no longer render the
  global A1 nav. Footer exits are `Cancel` (ghost); no duplicate header R.
- Controller: optional validated `returnTo` on detail/edit/credentials, `currentMenu`, parent label
  and `returnToPath` model attributes. A1 origin is preserved from Library, Favorites, Watch later,
  Analytics and Upload jobs. Existing URLs keep working.
- Bundles: new `menu.views`, `menu.manage`, `title.library`, `backTo*`, `moreActions`,
  `categories.reorder.up/down`, `categories.delete.title` in `en` and `es`.
- Shared addition: `.sakai-btn-danger` (status-error tokens, anchor/input aliases) for the category
  delete confirmation.
- Tool SCSS: `.vt-tool-navs`, `.vt-title-badge`, `.vt-menu-danger`, `.vt-action-forms`, and
  compact hiding of the header P1 (`.vt-header-priority-1`) via `@container sakai-tool`.
- E2E: `VideoTrainingTest` now asserts no `.navIntraTool`, no Analytics for a student, and
  `aria-current` on the current A1 item.
- Browser verification: instructor/student/admin on `localhost:8080`; `aria-current` on every A1
  page; R returns to the encoded origin list; P1 appears at wide and moves into `…` at 390 px;
  external `form` references resolve; no Thymeleaf errors. Screenshots: `vt-p2-*.png`.
- Deviation: Edit Cancel defaults to the **video detail** when no `returnTo` is supplied; row edits
  pass their list path so Cancel returns to the filtered list. The reference tree text above was
  updated accordingly.

### Phase 3 — Tables and lists (shipped)

- **Library/Favorites/Watch later toolbar:** search + clear, scope switch (All videos / My videos)
  as a segmented control, cards/table toggle with `aria-pressed`, category filter + clear, and the
  status legend as an always-visible `.vt-status-legend__body`. All in
  `.sakai-table-toolbar`; no ad-hoc `.vt-search-view-toolbar`.
- **Tables:** `.sakai-table sakai-table--stack` with `__primary`, `data-label`, short column heads
  (`Visibility`, `Status`) and a trailing `__actions` cell. Dates use `.vt-date-cell` and wrap
  instead of forcing horizontal scroll (verified table/wrap 953/953 at the wide container).
- **Row/card actions:** one `…` per row/card. Buttons use `form="…"` against hidden
  `.vt-inline-form` forms inside the same row/article, so the existing list AJAX still finds the
  row and updates/removes it. Menu order: Edit, lifecycle primary, lifecycle utilities, separator,
  Delete (P4).
- **Cards:** the `<a>` now wraps only media/title/meta; favourite/watch-later forms are siblings.
  Status is text (`.sakai-badge`), not icon-only; all status variants remain in the DOM for the AJAX
  update. Manager `…` is outside the link.
- **Localized values:** publication status, visibility (`Course`/`Global`/`Lessons`) and provider
  type are localized; after an AJAX transition the table label uses per-row `data-status-*` text
  instead of the raw enum.
- **Empty states:** `.sakai-empty-state` with the same P0-S on the Library; a “Browse library” secondary on
  Favorites / Watch later; message-only for Analytics and Upload jobs; the category tree uses the
  same empty block. The old info banner is gone.
- **Pager:** uses `.sakai-table-pagerContainer` / `__label` / `__controls` / `__pageSize` + icon
  buttons with accessible names; keeps the existing GET form and page-size JS.
- **Categories:** each tree row has visible Move up/down controls and one `…` with Edit + Delete
  (P4). The non-paginated tree no longer renders a pager. The search was removed in the reorder
  revision because filtering the tree would save a partial order.
- **Analytics:** category filter in `.sakai-table-toolbar` (“Category”, “Filter”); `.sakai-table`
  with primary video cell, thumbnails, category badges; empty `.sakai-empty-state`.
- **Upload jobs:** `.sakai-table` with primary title/error cell, localized provider, status badge,
  nowrap dates; empty `.sakai-empty-state`.
- **DataTables:** sort index maps now match the six rendered columns; the actions column is
  non-orderable; the server reload still fires (verified `sortBy=release&sortDir=asc`).
- **UI correction:** with moderation enabled, DRAFT/WITHDRAWN now offers **Submit for approval**
  (not Publish) for every user, matching `getValidPublicationStatusTransitions` (a direct
  DRAFT → PUBLISHED is invalid). Approve/Reject stay on PENDING_APPROVAL.
- **Shared fixes:** `.sakai-btn-danger` (from Phase 2) and `_sakai-table.scss`
  `flex-wrap: balance` → `wrap` (invalid value that clipped the stacked header).
- **Verification:** instructor table/cards, row menu items, AJAX status transition to Pending
  Approval, student with no manager menu, pager 1↔2, empty state, compact stack (no horizontal
  overflow: wrap 314/314, body 390/390), categories menu, analytics and upload jobs.
  Screenshots: `vt-p3-*.png`.

### Phase 4 — Forms and flows (shipped)

- **Video add/edit:** five `.sakai-form-section`s (Details, Source, Metadata, Publication,
  Categories), `.sakai-form-field` per field, `.sakai-form-label.required` on Title,
  `.sakai-form-choice-group` for source mode and inherit checkboxes, `.sakai-form-control` for
  inputs/selects, `.sakai-form-help` for hints, `.sakai-actions` with Save + ghost Cancel.
  Preserved every JS hook: `#title`, `#description`, `#sourceMode*`, `#externalSourceSection`,
  `#uploadSourceSection`, `#resourcesSourceSection`, `#storageDestinationSection`, `#nativeFile`,
  `#fetchMetadataButton`, `#metadataSuggestionBox`, category ids, and the form `data-*` contract.
- **Category picker offcanvas:** `.sakai-form-choice` rows with label/`for`, sticky
  `.vt-category-search`, `.vt-selected-categories`; search now toggles `hidden` instead of inline
  `style.display`; preview chips use `.sakai-badge`.
- **Categories:** inline create form is a `.sakai-form-section` with `.sakai-form-grid` and
  `.sakai-actions`; edit modal uses `.sakai-form-field`/`.sakai-actions`; the row menu closes before
  opening the modal.
- **Delete category:** warning banner is `.sakai-banner--warn`; impact blocks are form sections
  with `.vt-impact-list`; footer `.sakai-actions` with `.sakai-btn-danger` + ghost Cancel; the
  category name is named in the subtitle.
- **Credentials:** YouTube form is a section with a two-column grid, `.sakai-form-control`, help
  text, status as icon + text (`.vt-connection-status--connected/--disconnected`, not colour-only),
  a secondary “Authorize with Google”, and a `.sakai-actions` Save/Cancel footer. The raw
  authorization URL in help text is replaced by real copy + a link.
- **Delete video confirmation:** hidden delete forms carry
  `data-confirm-message="Delete "<title>"? …"`; the list AJAX handler and the detail confirm listener
  ask before deleting. No confirmation was added to non-destructive transitions.
- **Origin-aware links:** `th:href="@{${returnTo}}"` / `@{${cancelPath}}` so Thymeleaf adds the tool
  context. Raw `${returnTo}` rendered host-root URLs and 404'd; fixed and verified.
- **Verification:** add form (source modes, category search with no inline styles, save), edit form
  (row origin → Cancel returns to the filtered list), delete with confirmation, category
  create/edit/delete, credentials entry/cancel. Legacy `.form-label/.form-control/.form-select/
  .form-check` count is **0** on the touched pages. Screenshots: `vt-p4-*.png`.
- **Deliberate exception:** the Categories page keeps its inline create form (no header P0-S) so a
  one-field creation stays two clicks and works without opening a modal.

### Phase 5 — Rest, tokens and verification (shipped)

- **Detail:** full-width player (`width: 100%`, `max-height: 32rem`, black letterbox), `.vt-metadata__row` definition grid
  (collapses to one column at compact), `.vt-video-description`, localized provider/visibility/
  status values, localized player label, processing banner outside the player. Player and actions
  are `.sakai-no-print`.
- **Print:** `.sakai-no-print` on A1, table toolbar, status legend, pager, row/card actions,
  detail actions and player. Verified: toolbar, pager, row actions, nav, player and actions all
  `display:none` in print; table content and metadata remain.
- **Tokens/SCSS:** rewrote `_video-training.scss` on `sakai-*` roles and `@container sakai-tool`;
  removed `!important`, raw `#000`/`#ccc`/`rgba`, legacy `$standard-*`/`--sakai-*-color-*` aliases,
  the viewport media query, and dead `.vt-caption*`, `.vt-transcript`, `.vt-category-*`,
  `.vt-form-*`, `.vt-search-*`, `.vt-toolbar*`, `.vt-icon-toggle` rules. `.vt-is-hidden` moved after
  the display rules so it wins without `!important` (the placeholder play icon no longer bleeds over
  thumbnails). `vt-card-badges` transition is disabled under `prefers-reduced-motion`.
- **Icons/legacy:** deployment now relies on `.sakai-video-training`; removed
  `Mrphs-sakai-video-training` and `Mrphs-toolBody` from the tool templates.
- **Accessibility:** icon buttons keep accessible names and `aria-pressed`; table row actions reveal
  on hover/focus and are always visible on touch; status is text, not colour-only. The Library header
  exposes the admin utilities in a P3 `…`; the A1 nav stays content-width. Categories drag handles
  are focusable and the shared reorderer supports `e`/`d` keyboard moves.
- **i18n:** localized status/visibility/provider/format labels; added all new keys in `en` + `es`;
  missing reorder labels fixed. The only intentional raw strings are the YouTube brand and enum
  values in URLs.
- **Verification:** dark mode (`sakaiUserTheme-dark`) renders with semantic roles; reduced motion
  matches; detail/player/metadata; list at 1440/760/390; print. Console 404s are the pre-existing
  missing Plyr webjar assets (`/library/webjars/plyr/...`), not tool regressions.
- **Tests:** `mvn -pl video-training/tool -am test` (unit + checkstyle) passes; the full
  `VideoTrainingTest` (6 tests, navigation/table/pager/form/category/student) passes against
  `localhost:8080`. A temporary discovery test was removed.

### Revision after review (shipped)

- **Actions column:** explicitly `no-sort` / `data-orderable="false"`; DataTables adds
  `dt-orderable-none` and the header has no sort cursor/affordance. CSS also removes any pseudo
  sort content.
- **Manage destinations:** Upload jobs, Categories and Analytics moved from the second A1 row into
  the P3 `…` next to Add video (Library only). They are no longer A1; admin pages render a
  `.sakai-back-link` (“Back to Library”/origin) and no A1. Library passes the filtered `returnTo`.
- **A1 width:** the single Library/Favorites/Watch later nav is content-width (293 px vs 953 px
  content at 1440), no longer stretched by a grid wrapper.
- **Toolbar alignment:** `.vt-list-controls .sakai-form-label { margin-bottom: 0 }`; “View” and the
  view-mode icons share the same centre line, aligned with “Filter by category”.
- **Status legend:** always visible for managers, no `<details>`/“click to show/hide”, no info
  banner wrapper. The “Publication Status” title and the definition grid live inside the same
  bordered `.vt-status-legend__body`.
- **Empty states:** `.vt-empty` was promoted to the shared `.sakai-empty-state` component and
  migrated to Polls, Messages, Forums, Resources and Video Training. Documented in
  `library/docs/sakai-ui-foundations.md` §3.9.1 and `sakai-ui-chrome.md`.
- **Player:** full content width again; `max-height: 32rem` with the wrapper and native player on
  black, `object-fit: contain` for native video. The video keeps its aspect ratio and the margins
  are the black surface (953 px wide at the wide container).

### Revision — Categories uses the shared reorderer (shipped)

- Categories now uses **nested `sakai-reorderer`** instances: one for root categories and one per
  parent for its subcategories. The shared component handles drag, `apply-dom` and keyboard `e`/`d`
  on the drag handle.
- **SortableJS was removed** from the page, as was the cross-level drag. Moving a category to another
  parent is still possible through the edit modal's **Parent category** field; the reorder payload
  (`id`, `parentCategoryId`, `sortOrder`) and `/categories/reorder` endpoint are unchanged.
- Move up/down are visible `.sakai-btn-icon` controls on every row; the row `…` now only holds Edit
  and Delete (P4), so no action is duplicated.
- Disabled states are recalculated after each move; the component is `refresh()`ed after external
  DOM moves; the menu closes and focus returns to the drag handle.
- The category search was **removed**. `/categories?q=…` still loads but the GET ignores `q` and
  always renders the full tree, so a reorder payload can no longer contain only the filtered
  categories. The count remains as a subtitle; there is no list toolbar on this surface.
- E2E: `instructorCanReorderCategoriesWithSakaiReorderer` creates a parent + two children, reorders
  with `d`, restores with Move up, and deletes the parent (cascade) — 7/7 tests pass.

## 13. Risks and follow-ups

- **Behaviour:** permissions, moderation, visibility scopes, release/retract, global-site
  restrictions, embedded mode and persistence were not changed. URLs are unchanged; optional
  validated `returnTo` parameters are the only addition. `@{${returnTo}}` / `@{${cancelPath}}` were
  required so Thymeleaf adds the tool context (raw `${...}` produced host-root 404s).
- **Moderation:** DRAFT/WITHDRAWN now offers **Submit for approval** when moderation is enabled,
  matching the service's valid transitions. Approve/Reject remain on PENDING_APPROVAL. This corrects
  a UI/service mismatch; revisit only if the service starts allowing approver direct publish.
- **Delete confirmation:** uses the native `window.confirm` with the object title. If a styled
  shared confirmation primitive is introduced, switch both list and detail to it.
- **Row AJAX:** status/favourite/watch-later forms and external `form=` buttons were verified; the
  menu closes after a status change. The menu action list is not re-rendered after an in-place
  status change (pre-existing partial-update behaviour); a reload is required to see the new set.
- **DataTables:** column order is Title, Visibility, Status, Release, Retract, Actions; index maps
  were fixed. The actions column is non-orderable.
- **Categories:** the non-paginated tree no longer renders a pager. Reordering is handled by nested
  `sakai-reorderer` instances; the parent change is done in the edit modal (cross-level drag was
  removed).
- **Bundles:** `en` and `es` are the only tool bundles; all new keys are present in both.
- **Admin utilities in `…`:** Upload jobs, Categories and Analytics are P3 header utilities with a
  back link, not A1. This is a deliberate user-approved exception recorded in
  `navigation-model.md` and `sakai-ui-chrome.md`; ordinary peer views stay in A1.
- **Empty state:** the former `.vt-empty` is now the shared `.sakai-empty-state`; Video Training no
  longer owns empty-state CSS.
- **Pre-existing environment issue:** `includeWebjarLibrary('plyr')` requests
  `/library/webjars/plyr/3.7.8/...` and the local instance returns 404. Native/video detail still
  works; external players use the provider iframe. This is not caused by the refactor.
- **Verification:** browser verification was run against `http://localhost:8080`; no verification is
  blocked.

## 14. Key files## 14. Key files

| Kind | Path |
|---|---|
| Controller | `video-training/tool/src/main/java/org/sakaiproject/videotraining/tool/mvc/VideoTrainingController.java` |
| Config | `.../tool/config/VideoTrainingToolConfig.java`, `VideoTrainingWebMvcConfig.java`, `VideoTrainingWebApplicationInitializer.java` |
| Shared fragment | `video-training/tool/src/main/webapp/WEB-INF/templates/fragments/common.html` |
| List fragments | `fragments/video-library.html`, `fragments/preferred-videos-list.html`, `fragments/pager-controls.html` |
| Templates | `video-training/{list,details,edit,categories,category-delete,analytics,upload-jobs,credentials,favorites,watch-later}.html` |
| JS | `js/video-training-{list,edit,details,categories}.js` |
| SCSS | `library/src/skins/default/src/sass/modules/tool/video-training/_video-training.scss`; imported by `tool.scss` |
| Bundles | `tool/src/main/resources/bundle/video-training.properties`, `video-training_es.properties` |
| Tool registration | `tool/src/main/webapp/WEB-INF/tools/sakai.video.training.xml` |
| Unit tests | `video-training/tool/src/test/.../VideoTrainingController*Test.java` |
| E2E | `e2e-tests/src/test/java/org/sakaiproject/e2e/tests/VideoTrainingTest.java` (4 tests, currently skipped without a site URL) |
| E2E helpers | `e2e-tests/.../support/SakaiHelper.java`, `SakaiEnvironment.java`, `SakaiUiTestBase.java` |
| Skin components | `library/src/skins/default/src/sass/components/_sakai-{tool-header,segmented-control,table,table-toolbar,form,actions,banner,overflow-menu,btn}.scss` |

## 15. Playwright coverage

`e2e-tests/.../VideoTrainingTest` now has six tests and passes locally against
`http://localhost:8080` with `-DPLAYWRIGHT_VIDEO_TRAINING_SITE_URL=/portal/site/TEST_001`:

1. `canCreateNewCourse` — creates/falls back to a configured site.
2. `instructorAndStudentCanPageThroughLibraryAndPreferenceLists` — table/cards, pager, favourites
   and watch later for both roles.
3. `instructorCanUseAllSourceModesInForm` — source-mode radios, upload mode, save, success banner.
4. `analyticsMenuRespectsPermissions` — student sees no Analytics and no manager `…`; A1 current uses
   `aria-current`; `.navIntraTool` count is 0.
5. `instructorListUsesToolbarRowMenuAndEmptyState` — `.sakai-table-toolbar`, `.sakai-table`, status
   label, row `…` Edit/Delete, empty state P0.
6. `instructorCanManageCategoriesThroughNiobeForms` — create, edit modal, confirmation page, delete.

Additional verification (manual/temporary Playwright, screenshots under `screenshots/vt-*`):
admin credentials entry/cancel, detail P0-O/P1/P3/P4, origin-aware R, status AJAX (Publish /
Submit / Approve), delete confirmation, dark mode, print, reduced motion, 1440/760/390 containers.

Permissions: student sees only Library/Favorites/Watch later; instructor sees Manage A1; admin sees
OAuth credentials. Old URLs still load; status transitions persist.

## 16. Deliberate exceptions

| Exception | Reason | Follow-up |
|---|---|---|
| Categories inline create form (no header P0-S) | One-field task; keeps two-click creation and works without the edit modal | Revisit if category creation grows fields |
| Detail status transitions split across P1 and P3 | The legal transition depends on status/moderation; only one primary applies at a time | None |
| Table sorting stays DataTables | Existing server-sort reload behaviour; no need to replace in a UI refactor | Could move to `.sakai-table__sort` in a later pass |
| Table dates wrap instead of `__nowrap` | Two localized date columns do not fit the wide container; wrapping avoids horizontal scroll | Revisit with a compact date format or a responsive column |
| Video delete uses the native confirm dialog | No shared confirmation primitive exists; keeps the AJAX flow unchanged | Move to a shared modal when one exists |
| Print: player iframe/video is not printed | Print shows title, metadata and description; the player is not printable | None |

## 17. Approval

Phase 0 discovery and the Phase 1 target design were approved before implementation. Phases 2–5
(navigation, tables, forms, rest/verification) are shipped and verified. Product behaviour,
permissions, persistence and URLs are unchanged; the only URL addition is the optional validated
`returnTo` parameter.

Verification summary: `mvn -pl video-training/tool -am test` passes (unit + checkstyle);
`VideoTrainingTest` 6/6 passes against `localhost:8080`; dark/print/reduced-motion/compact checks
pass. Pre-existing Plyr webjar 404s are unrelated to the tool.
