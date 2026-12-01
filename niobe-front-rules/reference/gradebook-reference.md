# Gradebook — Niobe reference

Modules/engines: `gradebookng` (Wicket 10, Tabulator grid) · Status: **implemented** (phases 2–7), pending TA and full E2E verification
Prompt: [`../tool-navigation-refactor-prompt.md`](../tool-navigation-refactor-prompt.md) ·
Model: [`../navigation-model.md`](../navigation-model.md) · Chrome: [`../../library/docs/sakai-ui-chrome.md`](../../library/docs/sakai-ui-chrome.md)

Discovery was done on the local instance (`http://localhost:8080`, site `TEST_001`, instructor and
student roles) and from source. Screenshots are in [`../screenshots/`](../screenshots):
`gradebook-home-compact-final.png`, `gradebook-home-dark.png`, `gradebook-home-polished.png`,
`gradebook-home-final.png`, `gradebook-summary-modal.png`, `gradebook-summary-mode.png`,
`gradebook-summary-compact.png`, `gradebook-student-print.png`, `gradebook-item-modal.png`,
`gradebook-modal-polished.png`, `gradebook-settings-open-final.png`,
`gradebook-settings-polished.png`, `gradebook-settings-final.png`,
`gradebook-quickentry-final.png`, `gradebook-quickentry-polished.png`,
`gradebook-import-final.png`, `gradebook-import-polished.png`, `gradebook-view-columns.png`,
`gradebook-item-order.png`, `gradebook-custom-export.png`, `gradebook-mobile.png`.

## 1. Modules and engines

| Module | Engine | Entry point | Templates | JS | Tests |
|---|---|---|---|---|---|
| `gradebookng/tool` | Wicket 10 | `GradebookNgApplication` (`/grades`, `/settings`, `/importexport`, `/permissions`, `/gradebook` = student) | `tool/pages/*.html`, `tool/panels/**/*.html`, `tool/component/GbGradeTable.html`, `tool/model/GbModalWindow.html` | `tool/src/webapp/scripts/gradebook-gbgrade-table.js` (Tabulator grid), `gradebook-grade-summary.js` (DataTables summary), `gradebook-sorter.js`, `gradebook-quick-entry.js`, `gradebook-settings.js`, `gradebook-import.js`, `gradebook-modal.js` | `GradebookTest`, `GradebookFilteredGradeEntryTest`, `GradebookFirstKeystrokeTest` |
| `gradebookng/bundle` | — | Bundle keys | — | — | — |
| `gradebookng/api`, `gradebookng/impl` | — | Business/permission rules (not changed) | — | — | — |
| `library` skin | SCSS | — | `sass/modules/tool/gradebook/_gradebook.scss`, `print.scss` | — | — |

Tool id: `sakai.gradebookng` (`gradebookng/tool/src/webapp/WEB-INF/tools/sakai.gradebookng.xml`).
`postem` is a separate tool (Post'Em) and is **not** part of this refactor.

One app, several surfaces: instructor home grid, Quick Entry flow, Import/Export flow, Settings flow,
Permissions flow, student grade report, plus modals (add/edit item, student summary, comments,
course-grade override/log, ungraded/zero, bulk edit, delete, statistics, rubric). All are in scope.

## 2. Current tree (before)

```
Gradebook (Wicket tool, no tool H1)
├─ navIntraTool (instructor/TA only)
│  ├─ Grades                  current <a class="current" aria-current="page"> (no href)
│  ├─ Quick Entry             → /wicket/bookmarkable/...QuickEntryPage
│  ├─ Import / Export         → /importexport
│  ├─ Permissions             → /permissions          (instructor only)
│  └─ Settings                → /settings             (can edit assessments)
├─ Grades (home)
│  ├─ Add Gradebook Item      toolbar button above the grid
│  ├─ Group filter            toolbar select
│  ├─ Student filter          toolbar search
│  ├─ Show columns            toolbar button (D)
│  ├─ Item order              toolbar button (D)
│  ├─ Group by category       toolbar toggle (D)
│  ├─ Bulk Edit               toolbar button          (can edit assessments)
│  ├─ Table & keyboard help   toolbar icon
│  ├─ Tabulator grid
│  │  ├─ column gear menus    edit item, Quick Entry, statistics, export rubric, move, preview,
│  │  │                       set ungraded, hide, message students, delete
│  │  ├─ course grade menu    set ungraded to zero, show points, statistics, breakdown
│  │  ├─ student cell         opens Student grade summary modal
│  │  └─ grade cell menus     edit comment, grade log, excuse, rubric, revert, course grade
│  ├─ Empty state: no items   icon + text + Add Gradebook Item (id `addGradeItem2`)
│  └─ Empty state: no students text only
├─ Quick Entry (flow, no H1; H2 + nav row)
│  ├─ item picker, group picker
│  ├─ Set score for empty grades / Fill empty comments (modals)
│  ├─ editable table (legacy .table)
│  └─ Update / Reset / Cancel   (Cancel hidden until an item is selected)
├─ Import / Export (flow, H2 sections + nav row)
│  ├─ Export Gradebook, Custom export
│  ├─ Import file + Continue / Cancel
│  └─ wizard: select items → confirmation → create items (Back/Next/Cancel in each step)
├─ Settings (flow, H2 + nav row)
│  ├─ Expand all / Collapse all
│  ├─ accordion: Grade entry, Grade release, Statistics, Categories, Grading schema
│  └─ Save changes / Cancel
├─ Permissions (flow, H2 + nav row; no exit action)
│  ├─ TA picker, view course grade checkbox
│  ├─ rule rows (Can … in …) + Add rule
│  └─ Save changes / Clear changes / Revert to default
├─ Student grade report (`/gradebook`, no nav)
│  ├─ H2 “Grade report for {student}”
│  ├─ Print (floats next to heading)
│  └─ course grade card + DataTables summary
└─ Modals
   ├─ Student grade summary: tabs “Grade summary” / “Student review mode” (legacy navIntraTool),
   │  previous/next student, Done, Print
   ├─ Add/Edit Gradebook Item: title, points, scale, extra credit, rubric, due date, category,
   │  release, include; Save / Cancel / Create another
   └─ Comments, course-grade override/log, ungraded/zero, bulk edit, delete, statistics, rubric
```

## 3. Inventory (current)

| Label | Bundle key | Source | Destination / effect | Role now | Zone | State | Scope | Permission | Notes |
|---|---|---|---|---|---|---|---|---|---|
| Grades | `link.gradebook` | `BasePage.java` | `GradebookPage` | A1 home (current) | nav row | `<a class="current">` no href | tool | instructor/TA | no `nav` landmark, no `aria-label` |
| Quick Entry | `link.quickentry` | `BasePage.java` | `QuickEntryPage` | A1 peer (really L3) | nav row | link | tool | can edit assessments | flow treated as a place |
| Import / Export | `link.importexport` | `BasePage.java` | `ImportExportPage` | A1 peer (really L3) | nav row | link | tool | can edit assessments | flow treated as a place |
| Permissions | `link.permissions` | `BasePage.java` | `PermissionsPage` | A1 peer (really P3) | nav row | link | tool | instructor | admin utility as peer |
| Settings | `link.settings` | `BasePage.java` | `SettingsPage` | A1 peer (really P3) | nav row | link | tool | can edit assessments | configuration as peer |
| Add Gradebook Item | `button.addgradeitem` | `GradebookPage.html` `addGradeItem` | add/edit modal | P0-S | toolbar above grid | button | tool | can edit assessments | not in a page header |
| Add Gradebook Item (empty) | `button.addgradeitem` | `GradebookPage.html` `addGradeItem2` | add/edit modal | P0-S (empty) | empty state | button | tool | can edit assessments | separate id |
| Student filter | `filter.students` | `GradebookPage.html` | filters grid | D | toolbar | search input | grid | all viewers | label is `sr-only` |
| Group filter | `filter.groups` | `GradebookPage.html` | scope grid | D | toolbar | select / single-group text | grid | all viewers | hidden when one group |
| Show columns | `label.toolbar.toggleitems` | `GradebookPage.html` | item visibility panel | D | toolbar | button | grid | all viewers | `aria-haspopup` |
| Item order | `label.toolbar.sortgradeitems` | `GradebookPage.html` | sort modal | D | toolbar | button | grid | can edit assessments | sort is a data control |
| Group by category | `label.toolbar.togglecategories` | `GradebookPage.html` | view toggle | D | toolbar | button + state | grid | categories enabled | `aria-pressed` |
| Bulk Edit | `label.toolbar.bulkedit` | `GradebookPage.html` | bulk edit modal | P2 (currently peer of D) | toolbar | button | grade items | can edit assessments | action in data zone |
| Table help | `label.toolbar.togglehelp` | `GradebookPage.html` | shows caption | D/help | toolbar | icon-only link | grid | all viewers | visible name via `sr-only` |
| Add item / Edit item | `assignment.option.edit`, `heading.addgradeitem` | column menu | add/edit modal | P0-O (item) | grid header | menu item | item | can edit assessments | gear icon, `title` only |
| Quick Entry (item) | `link.quickentry` | column menu | Quick Entry selected item | P2 (item) | grid header | menu item | item | can edit assessments | same flow from item |
| View statistics | `assignment.option.viewgradestatistics` | column menu | statistics modal | P3 (item) | grid header | menu item | item | all viewers | |
| Move left / right | `assignment.option.moveleft/moveright` | column menu | reorder item | P3 (item) | grid header | menu item | item | can edit assessments | |
| Rubric preview / export | `assignment.option.preview`, `export.zip.template.button` | column menu | rubric modal / download | P3 (item) | grid header | menu item | item | rubric users | |
| Set ungraded | `assignment.option.setungraded` | column menu | ungraded modal | P3 (item) | grid header | menu item | item | can edit assessments | |
| Hide column | `assignment.option.hide` | column menu | UI preference | D (item) | grid header | menu item | item | all viewers | not persisted server-side |
| Message students | `label.submission-messager.title` | column menu | `sakai-submission-messager` | P3 (item) | grid header | menu item | item | all viewers | web component |
| Delete item | `delete.label` | column menu | delete confirmation | P4 | grid header | menu item | item | can edit assessments | |
| Course grade menu | `coursegrade.header.menulabel` | column menu | zero ungraded, points, stats, breakdown | P3 (object) + D | grid header | menu | course grade | mixed | |
| Student summary | `heading.studentsummary` | student cell / grade summary | summary modal | P0-O (student) | grid row | link | student | all viewers | object detail |
| Grade cell menu | `grade.menulabel` | cell menu | comment, log, excuse, rubric, revert, override | P3/P4 (cell) | grid cell | menu | cell | mixed | |
| Summary tabs | `studentsummary.tab.*` | `AjaxBootstrapTabbedPanel` | switch summary panels | A2 + M | modal header | legacy `navIntraTool` tabs | student | all viewers | second tab is review mode (M) |
| Previous/next student | `label.studentsummary.previous/next` | summary modal | object pagination | object pagination | modal footer | links | student | all viewers | keep at the bottom |
| Done | `button.done` | summary modal | close | P0-O (close) | modal footer | primary-ish link | modal | all viewers | |
| Print | `button.print` | summary / student page | print | P3 | modal / page | link/button | view | all viewers | overlaps heading at compact on student page |
| Quick Entry Update | `button.update` | `QuickEntryPage.html` | save grades | P0-F | flow footer | primary, disabled until edit | flow | can edit assessments | |
| Quick Entry Reset | `quickentry.reset` | `QuickEntryPage.html` | reload | P1 | flow footer | link | flow | can edit assessments | |
| Quick Entry Cancel | `button.cancel` | `QuickEntryPage.html` | back to Grades | flow exit | flow footer | link, hidden without item | flow | can edit assessments | dead end when no item |
| Import Continue / Next / Finish | `importExport.button.continue/next/finish` | import steps | advance/save | P0-F | step footer | input submit | flow | can edit assessments | |
| Import Back / Cancel | `importExport.button.back/cancel` | import steps | step/back, exit | secondary/exit | step footer | input submit | flow | can edit assessments | |
| Export Gradebook | `importExport.template.button.fullGradebook` | `ExportPanel.html` | download CSV | P0-S (export section) | export section | button | flow | can edit assessments | |
| Custom export | `importExport.template.button.advancedOptions` | `ExportPanel.html` | custom export modal | P2 | export section | button | flow | can edit assessments | |
| Settings Save/Cancel | `button.savechanges`, `button.cancel` | `SettingsPage.html` | persist / exit | P0-F / exit | form footer | buttons | flow | can edit assessments | legacy `.act` |
| Expand/Collapse all | `button.settingsexpandall/collapseall` | `SettingsPage.html` | view control | D | form header | links | form | can edit assessments | |
| Permissions Save | `button.savechanges` | `PermissionsPage.html` | persist | P0-F | form footer | button | flow | instructor | |
| Permissions Clear / Defaults | `button.clear`, `button.defaults` | `PermissionsPage.html` | reset form values | P1/P2 | form footer | buttons | flow | instructor | |
| Add permission rule | `permissionspage.addrule` | `PermissionsPage.html` | append row | P2 | form body | submit button | form | instructor | |
| Remove rule | `button.remove` | `PermissionsPage.html` | remove row | P4 (row) | rule row | button | row | instructor | |
| Student print | `button.print` | `StudentPage.html` | print | P3 | page header | button | view | student | over heading at narrow |

### Tables

| Table | Engine | Current classes | Issues |
|---|---|---|---|
| Grade grid | Tabulator 6.5 | `#gradeTable`, custom `.gb-*` | not a list table; toolbar is two ad-hoc rows; column/cell menus use gear icon with `title` only |
| Quick Entry | server HTML | `.table.table-striped.table-bordered` | no `sakai-table`, no field labels, no stacked layout, wide at compact |
| Grade summary (modal/student) | server HTML + DataTables | `.table.table-bordered.table-striped.table-hover.table-condensed` | category `tbody` groups; no `__primary`/`data-label`; horizontal overflow at compact |
| Import selection | server HTML | `.table.table-condensed` | no `scope`, no `data-label` |
| Import confirmation | server HTML | `.table.table-striped.table-condensed` | no `scope`, no `data-label` |
| Settings categories / schema | server HTML | `.table` (see panels) | editable rows; keep scroll rather than stack |

### Forms

| Form | Current | Issues |
|---|---|---|
| Settings | `.accordion`, `.form-group`, `.checkbox`, `.radio`, `.instruction`, `.act` | no shared form primitives; Bootstrap grid/utility classes; legacy required/help blocks |
| Permissions | `.form-inline`, `.checkbox`, `.select`, `.button`, `.act` | no section/field structure; inline rule row; no Cancel |
| Quick Entry | unlabelled `<select>`, `<input>`, legacy `.table` | inputs have no accessible names beyond column headers |
| Add/Edit item | `.form-horizontal`, `.form-group`, `col-xs-*`, `.btn-link` | legacy grid and footer; choice rows |
| Comments / override / ungraded / zero / bulk | `.instruction`, `.act`, `.button_color`, `.active` | legacy buttons and confirmation layout |
| Import/Export | `fieldset`, file input, `.act` | no form section, no help/error primitives |

### States and banners

- `sak-banner-warn/info/error/inline` in the grid, settings, import, delete and bulk panels.
- `GbFeedbackPanel` renders `messageError/Warning/Information/Success` classes.
- Empty states: `.gb-noGbItems` (icon + text + add) and `.gb-noStudents` (text) on the grid.
- Loading: grade summary `#loading-grade-summary` with a spinner image; live grading
  `gb-live-feedback` with saving/saved/error.
- No shared `.sakai-empty-state` / `.sakai-banner` usage.

## 4. Browser findings (localhost:8080)

Walked as `instructor1` (maintain/instructor) and `student0011` (student). `admin` sees the same
surfaces as the instructor. TA was not available in the demo site; its code path is described below.

| Finding | Evidence |
|---|---|
| Nav is a flat row of five equal pills; home, two flows and two admin utilities | `gradebook-home-instructor.png` |
| Current item is `<a class="current" aria-current="page">` with no href; the row has no `nav` landmark or label | runtime DOM |
| Every nav link carries a visually hidden “tab” / “tab selected” string, so screen readers announce destinations as tabs | `BasePage.java`, runtime DOM |
| No view H1 on any instructor page; search finds only the summary H2 “Quadre resum” | DOM query |
| Flow pages repeat the full nav row | `gradebook-quickentry.png`, `gradebook-importexport.png`, `gradebook-settings.png` |
| Quick Entry with no item is an empty page with no visible exit (Cancel hidden) | `gradebook-quickentry.png` |
| Permissions has no exit action; only the nav row and the portal crumb leave the page | runtime DOM |
| Add Gradebook Item sits in a toolbar row above the grid, not in a page header | `gradebook-home-instructor.png` |
| Bulk Edit, Show columns, Item order and Group by category share the same toolbar weight as filters/counts | `gradebook-home-instructor.png` |
| At 820 px the nav wraps to two rows and the toolbar to four rows; at 390 px the nav takes three rows and the toolbar three | `gradebook-home-medium.png`, `gradebook-home-compact.png` |
| The grid scrolls horizontally inside the card; no page-level horizontal scroll | responsive run (`bodyScrollWidth == viewport`) |
| Student page has H2 “Grade report for …”; Print overlaps the heading at 390 px | `gradebook-student-compact.png` |
| Student summary modal has no heading element; its two “tabs” are still `navIntraTool`; the second is a review mode | `gradebook-student-summary.png`, runtime DOM |
| Column/cell action buttons show a gear icon and rely on `title` only | `GbGradeTable.html` templates |
| Print hides `#gradebook-navbar` and toolbars via `print.scss`, but the student Print button is not hidden | `print.scss` |
| No FAB or attention animation in the tool | runtime DOM |

Primary-task click counts (current): enter a grade = tool (1) + cell (1) = **2**; add an item = tool
(1) + Add (1) = **2**; open Settings = tool (1) + Settings (1) = **2**. A return from Settings costs
one nav click or one footer Cancel; from Permissions it costs one nav click (no footer exit).

## 5. Diagnosis

| ID | Pattern | Evidence |
|---|---|---|
| F1 | Flat soup: home, two flows and two admin utilities have one weight | nav row |
| F3 | Current item is a dead chip (no href) styled as active; no `nav` semantics | `disableLink` |
| F4 | No hierarchy: the grid, its column tools and the student object detail are one level | grid + summary |
| F5/F6 | Workflows are peers of places; Quick Entry and Import/Export look like sections | nav row |
| F8 | Bulk Edit lives in the data toolbar although it acts on grade items | toolbar |
| F9 | “Grades” vs “Gradebook”, “Permissions” vs “Grader permissions”, trailing ellipsis on the permission label | bundle/runtime |
| F12 | Responsive behaviour is all-or-nothing wrapping; no priority tiers or overflow | 820/390 screenshots |
| F13 | No view H1 at all; flows use H2s | DOM |
| F15 | Return is not modelled; flows have Cancel or nothing; Permissions has no exit | source |
| F16 | Surface actions live in ad-hoc toolbars; Save/Cancel are at the bottom but unrelated to the header | source |

Not present: F7 (search in nav), F10 (two nav rows), F11 (JS-owned menu), F14 (hidden vs disabled
inconsistency beyond permissions), F17 (FAB).

Additional surface findings:

- Buttons mix `.button_color`, `.active`, `.btn-link`, `.btn btn-primary`, `.button`; form footers use
  `.act` and input submits without shared weight.
- Banners use `sak-*`, instructions use `.instruction`; no status text + icon pairing.
- Tables have no `scope`, `__primary`, `data-label` or stacked layout outside Tabulator.
- Field labels are missing in Quick Entry and the grade item modal uses the retired Bootstrap grid.
- Icons: `si si-settings` is used for “more actions”; row menus should use `si si-three-dots` and an
  accessible name.
- Print: the header/nav must be `.sakai-no-print`; the student print button must hide on print.

## 6. Target tree and surfaces

```
Gradebook (tool)
├─ L1 Grades (home, single A1 — no A1 row)
│  ├─ P0-S Add grade item                 page header + empty state
│  ├─ P1 Quick Entry                      header from medium
│  ├─ P2 Bulk edit items                  header at wide, otherwise …
│  ├─ P3 Import / Export                  always …
│  ├─ P3 Settings                         … (can edit assessments)
│  ├─ P3 Permissions                      … (instructor)
│  ├─ D student search, group scope, counts, Show columns, Item order,
│  │   Group by category, table help      .sakai-table-toolbar
│  ├─ Tabulator grid (kept)               column/cell menus = object utilities
│  └─ L2 Student grade summary (modal)
│     ├─ Object H2 (student name)
│     ├─ A2 Grade summary / M Student review mode (segmented control + mode note)
│     ├─ P0-O Done
│     ├─ P3 Print
│     └─ object pagination previous/next at the bottom
├─ L3 Quick Entry
│  ├─ H1 Quick Entry
│  ├─ fields: grade item, group; count; bulk score/comment
│  ├─ editable table
│  └─ footer: Update (P0-F), Reset (secondary), Cancel (ghost, always visible)
├─ L3 Import / Export
│  ├─ H1 Import / Export
│  ├─ sections Export and Import; wizard steps
│  └─ footer per step: Continue/Next/Finish (P0-F), Back (secondary), Cancel (ghost)
├─ L3 Settings
│  ├─ H1 Settings
│  ├─ five sections (collapse kept)
│  └─ footer: Save changes (P0-F), Cancel (ghost)
├─ L3 Permissions
│  ├─ H1 Permissions
│  ├─ TA picker + rule rows
│  └─ footer: Save changes (P0-F), Clear changes / Revert to default (secondary), Cancel (ghost)
└─ L2 Student grade report (student)
   ├─ H1 Grade report for {student}
   ├─ P3 Print (header)
   └─ course-grade card + summary table
```

**R:** this tool has no child surface where the parent is ambiguous. The portal tool crumb resets to
the Grades home from every page (verified), and every flow already ends with a footer Cancel/Back.
The target therefore adds **no header back link** — adding one would duplicate the portal crumb or the
footer Cancel, which the prompt forbids. Permissions is the only flow without an exit action; it gets
a footer **Cancel (ghost)** so the form has one visible exit like Settings. The student page has no
parent surface inside the tool.

### Surface contracts

| Surface | Header | Navigation | Actions | Data/forms | Exit |
|---|---|---|---|---|---|
| Grades (home) | H1 “Gradebook“ | none (single home) | P0-S Add, P1 Quick Entry, P2 Bulk edit, P3 Import/Export + Settings/Permissions in `…` | toolbar D, Tabulator grid, row/cell menus, empty states | portal |
| Student summary modal | object H2 | A2/M segmented control | P0-O Done, P3 Print, prev/next pagination | summary table | Done / close |
| Quick Entry | H1 Quick Entry | none | P0-F Update, Reset, Cancel | pickers, editable table | footer Cancel |
| Import / Export | H1 Import / Export | wizard Back/Next | export primary, custom export, P0-F Continue/Finish | form sections, selection/confirmation tables | footer Cancel |
| Settings | H1 Settings | section accordions | P0-F Save, Cancel | five form sections | footer Cancel |
| Permissions | H1 Permissions | none | P0-F Save, Clear/Defaults, Cancel | TA + rule sections | footer Cancel |
| Student report | H1 Grade report | none | P3 Print | course-grade card, summary table | portal |

## 7. Mapping (current → target)

| Current | Target role | Target zone | Change |
|---|---|---|---|
| Nav “Grades” current chip | — | — | removed; the H1 names the home |
| Nav “Quick Entry” | P1 | page header | moved to action cluster (medium+) and `…` |
| Nav “Import / Export” | P3 | `…` | always in the overflow; not a header peer |
| Nav “Permissions” | P3 | `…` | moved; instructor only |
| Nav “Settings” | P3 | `…` | moved; can edit assessments |
| Toolbar “Bulk Edit” | P2 | page header | moved out of D; `…` at narrow |
| Toolbar “Add Gradebook Item” | P0-S | page header + empty state | moved into header |
| Toolbar/filters/counts | D | `.sakai-table-toolbar` | regrouped; ids kept |
| “Show columns”, “Item order”, “Group by category”, help | D | table toolbar scope | kept |
| Column/cell gear menus | object utilities / row actions | grid header/cell | icon `si-three-dots`, accessible names, shared overflow styling |
| Student cell → summary | P0-O (student) | grid row → modal | heading + A2/M |
| Summary tabs | A2 + M | modal header | `.sakai-segmented-control`; review mode gets a banner |
| Summary Done / Print | P0-O / P3 | modal footer | `.sakai-btn` weights; keep focus return |
| Quick Entry H2 + nav | flow H1 | page header | nav removed; footer Cancel always visible |
| Import H2 sections + nav | flow H1 | page header | nav removed; sections |
| Settings H2 + nav | flow H1 | page header | nav removed; footer `sakai-actions` |
| Permissions H2 + nav | flow H1 | page header | nav removed; Cancel added |
| Student H2 + Print | H1 + P3 | page header | Print moved into actions; no overlap |
| `sak-banner-*` | banner | content | `.sakai-banner sakai-banner--*` |
| `.instruction` / `reqStarInline` | help | forms | `.sakai-form-help` / `.sakai-form-error` |
| `.act` | actions | footers | `.sakai-actions` |

## 8. Zones and priorities

| Zone | Contents |
|---|---|
| Page header (home) | H1, Add (P0-S), Quick Entry (P1), Bulk edit (P2), Import/Export + Settings/Permissions in `…` (P3) |
| Page header (flows) | H1 only (footer owns the exit and P0-F) |
| Object header (summary modal) | student name H2, A2/M segment, Done, Print |
| List toolbar | student search, group scope, counts, column controls, help |
| Table/row | grid data, column/cell menus, student summary link |
| Empty state | same Add (P0-S) for no items; text only for no students |
| Action footer | Save/Update/Continue/Finish (P0-F), Reset/Back/Clear/Defaults (secondary), Cancel (ghost) |

P1 max 1 (Quick Entry). P2 max 1 (Bulk edit). P3/P4 only in `…`; Import/Export is always P3. The home is the only
surface with a page-header action cluster; flows never repeat it.

## 9. Responsive plan

Container queries only, on the tool body (`.portletBody.sakai-tool-body`), never viewport queries
inside the tool.

| Tier | Container | Visible in the home header | In `…` |
|---|---|---|---|
| Compact | `< 36rem` | Add | Quick Entry, Bulk edit, Import/Export, Settings, Permissions |
| Medium | `36rem–47.999rem` | Add, Quick Entry | Bulk edit, Import/Export, Settings, Permissions |
| Wide | `>= 48rem` | Add, Quick Entry, Bulk edit | Import/Export, Settings, Permissions |

Implementation: keep the shared `.sakai-tool-header__secondary` (≥48rem) for P2, add a shared
additive modifier `.sakai-tool-header__secondary--from-medium` (≥36rem) for P1, and use
`.sakai-tool-header__more--persistent` for the P3 overflow. Panel items carry `data-priority="1|2"`
so the shared CSS hides P1/P2 from the panel at their visible tiers. No `utilityCount`, no
`--collapsed`, no empty `…`.

Table toolbar at compact: filters and scope stack; the toolbar wraps naturally, the grid keeps its
own horizontal scroll. Quick Entry, summary and import tables use `--stack` with `data-label`.

## 10. Tables, forms and states

### Tables

- **Grade grid stays Tabulator.** It is an editable spreadsheet, not a list: header/cell menus,
  keyboard model, frozen columns, inline editors and virtual rows are the product. Keep
  `#gradeTable`, `data-assignment-id`, `data-student-id`, `data-col-index` and all existing hooks.
  Do not convert it to `.sakai-table`. The grid has **no fixed internal height**; the page scrolls
  and the Tabulator header is sticky so the first row stays visible. Frozen columns are limited to
  containers `>= 48rem`; below that they are disabled and the student/course-grade widths are
  reduced so item columns are reachable by horizontal scroll.
- **Quick Entry** → `.sakai-table` + `.sakai-table-wrap` + `--stack`, `scope="col"`, `data-label` on
  cells, `.sakai-table__primary` on the student cell, form controls inside cells.
- **Grade summary** (modal and student page) → `.sakai-table` + `--stack`, `__primary` on the item
  title, `data-label` from the six headers, keep `#gradeSummaryTable` and the category `tbody`
  groups; keep DataTables sorting.
- **Import selection/confirmation** → `.sakai-table` + `--stack`, `__primary` on the title,
  `data-label`, `scope`, keep checkbox ids/names.
- **Settings category/schema** tables are editable form tables: `.sakai-table` without `--stack`,
  inside `.sakai-table-wrap` (horizontal scroll), keep row inputs and ids.
- Empty states: `.sakai-empty-state` (`__icon`, `__text`, `__actions`) for no items/no students and
  for the Quick Entry “choose an item” state. No info banner as an empty state.

### Forms

`Settings` (`SettingsGradeEntryPanel`, `SettingsGradeReleasePanel`, `SettingsStatisticsPanel`,
`SettingsCategoryPanel`, `SettingsGradingSchemaPanel`), `PermissionsPage`, `QuickEntryPage`,
`AddOrEditGradeItemPanel(Content)`, comments, course-grade override, ungraded/zero, bulk edit,
delete and import steps:

- `.sakai-form-section` + `__title`; `.sakai-form-field` only; `.sakai-form-label` (+ `.required`);
  `.sakai-form-control`; `.sakai-form-choice-group` + `.sakai-form-choice` (+ `--scroll` for long
  lists); `.sakai-form-help`; `.sakai-form-error`.
- Keep the Settings accordion containers (collapse state is part of the form) but move content to
  the shared field/choice primitives. Keep ids/names and Wicket component ids.
- Keep the add/edit modal footer shape: P0 (Save/Create) primary, Cancel ghost, “Create another”
  choice after the primary.
- No native `<select multiple>`, no `.sakai-form-group`, no `instruction`/`reqStarInline`.
- Every form closes with `.sakai-actions`: P0-F primary, secondary alternatives, ghost Cancel/Back.

### States

- `sak-banner-*` → `.sakai-banner sakai-banner--info|success|warn|error` (content only, no icon
  markup).
- Modals use the shared `.sakai-modal` contract: H2 title, one close control, scrolling body,
  `.sakai-actions` footer and focus restoration (foundations §3.9.2).
- `GbFeedbackPanel` maps levels to the same banner classes and keeps its markup id for AJAX.
- Live grading keeps `gb-live-feedback` text (saving/saved/error) and adds an `aria-live` region.
- Empty/loading/error states get text; no icon-only status.
- Every interactive state: rest/hover/active/focus-visible/selected/disabled/loading/error/success/
  read-only/dirty.

## 11. Phase plan

| Phase | Scope | Surfaces | Depends on | Verification | Docs |
|---|---|---|---|---|---|
| 1 | Target design (this document) | all | discovery | review | reference draft |
| 2 | Navigation and page chrome: `sakai-tool-body`, H1s, home header (P0-S/P1/P2/P3), remove nav, empty states, Permissions Cancel, shared medium tier, print hide | home + all flows | 1 | Playwright nav/role/width/a11y; axe | reference nav |
| 3 | Home data toolbar + grid chrome: `.sakai-table-toolbar`, move Bulk edit, column/cell menu labels/icons, summary modal A2/M, banners | home + summary modal | 2 | filtered-entry regression; summary keyboard; widths | reference tables/grid |
| 4 | Quick Entry + student report: table + forms + header + exits + empty state | Quick Entry, student report | 2 | grade save/cancel; student permissions; compact | reference tables/forms |
| 5 | Settings + Permissions: sections, choices, errors, footers, banners | Settings, Permissions | 2 | categories/settings regression; permissions save/clear/defaults | reference forms |
| 6 | Item/grade modals + Import/Export: add/edit item, comments, override, ungraded/zero, bulk edit, delete, wizard steps, tables | modals + import flow | 2, 3 | add/edit, bulk delete, import/export; axe | reference forms |
| 7 | Rest: icons/tokens/print/long labels/dark/brand, remaining banners/states, docs/tests | all | 2–6 | full matrix | reference complete |

Each phase is independently shippable: a phase may leave untouched panels in their current markup,
but must not leave a touched surface with `navIntraTool`, legacy buttons, or a dead end.

Why the split: the grid and its modals are one large surface with a keyboard model and existing
regression tests; the two config flows and the import wizard have separate persistence and
validation paths; Quick Entry and the student report are their own surfaces. Mixing them would make
a failing phase impossible to bisect.

## 12. Primitives and shared code

| Pattern | Classes |
|---|---|
| Header | `.sakai-tool-header`, `__title`, `__actions`, `__secondary`, `__secondary--from-medium` (new), `__more`, `__more--persistent` |
| Buttons | `.sakai-btn`, `-primary`, `-secondary`, `-ghost`, `-icon`, `-danger` (also on `<a href>` and `<input type=submit>`) |
| Overflow | `.sakai-overflow-menu`, `__toggle`, `__panel`, `data-priority="1|2"`; shared `sakai-overflow-menu.js` |
| Tables | `.sakai-table`, `--hover`, `--sm`, `--stack`, `.sakai-table-wrap`, `__select`, `__sort`, `__actions`, `__primary`, `__nowrap` |
| Toolbar | `.sakai-table-toolbar`, `__filters`, `__scope` |
| Forms | `.sakai-form-section`, `__title`, `__intro`, `.sakai-form-field`, `.sakai-form-label`, `.required`, `.sakai-form-control`, `.sakai-select`, `.sakai-form-choice`, `.sakai-form-choice-group`, `--scroll`, `.sakai-form-help`, `.sakai-form-error`, `.sakai-actions` |
| Modals | `.sakai-modal`, `__header`, `__title`, `__close`, `__body`, `__footer` (foundations §3.9.2) |
| Empty | `.sakai-empty-state`, `__icon`, `__text`, `__actions` |
| Banners | `.sakai-banner`, `--info`, `--success`, `--warn`, `--error` |
| Segments | `.sakai-segmented-control`, `__item`, `__btn`, `aria-selected` |
| Icons | `si si-add`, `si si-three-dots`, `si si-arrow-left` (not needed here), `si si-print`, `si si-table` |
| Print | `.sakai-no-print` |

New shared code: the additive `.sakai-tool-header__secondary--from-medium` tier in
`_sakai-tool-header.scss` (documented in `sakai-ui-chrome.md`). No other design-system change.
No new Wicket component is planned for this tool; the home header is explicit markup in
`GradebookPage.html` because its primary action is a modal Ajax button, not a page link.

## 13. Wicket and grid gotchas

- Keep all Wicket component ids, form ids, hidden fields and CSRF fields (`gradebookSpreadsheet`,
  `gradebookSettings`, `gbQuickEntryForm`, `settingsAccordion`, `#gb-bulk-edit-*`, `#gradeSummaryTable`...).
- Navigation links are `BookmarkablePageLink`; the modal actions are `GbAjaxButton`/`GbAjaxLink`.
  Removing the nav must not remove the page link fields used by other code; only their markup moves.
- `disableLink()` currently appends `current` and `aria-current` and disables the link. It becomes
  unused when the nav is removed; delete it, do not leave dead helpers.
- The home header duplicates Quick Entry/Import links in the header and `…`; Wicket cannot render the
  same component twice, so create two components with the same destination and permission gate.
- The Tabulator column/cell menus are rendered from `<script type="text/template">` blocks inside
  `GbGradeTable.html`. Change labels/icons there, not in the Java that injects rows.
- The summary table is server HTML + DataTables; keep `#gradeSummaryTable`, the category `tbody`
  groups and `gb-summary-*` hooks used by `gradebook-grade-summary.js`.
- `#gradebookGradesToolbar` and `#grades-toolbar-1` are used by `gradebook-gbgrade-table.js` and
  `gradebook-grade-summary.js`; preserve both ids even when the markup is regrouped.
- `#filterByGroup`, `#studentFilterInput`, `#toggleGradeItemsToolbarItem`,
  `#sortGradeItemsToolbarItem`, `#toggleCategoriesToolbarItem`, `#captionToggle` are JS hooks.
- `StudentPage` is mounted at `/gradebook`; Settings/Import/Permissions redirect students to it.
  Preserve the redirects and mounted URLs.
- Wicket `rendered` is evaluated at render; permission gates stay in the Java (`isVisible`).
  Do not re-derive permissions in the markup.
- `GbModalWindow` owns focus trap/restore and `aria-labelledby`; keep its markup ids. The title is a
  `<span>` today; make it an `<h2 class="gb-modal-title">` and keep the same class/id.
- The grade summary tabs are a Wicket `AjaxTabbedPanel`; converting to `.sakai-segmented-control`
  must keep the AJAX tab links and `aria-selected`, and the “Student review mode” tab is **M**
  (mode), not a second object view.
- The skin root font size is 14px, so `36rem` = 504px and `48rem` = 672px.

## 14. Key files

- Pages: `gradebookng/tool/src/java/org/sakaiproject/gradebookng/tool/pages/{BasePage,GradebookPage,QuickEntryPage,ImportExportPage,SettingsPage,PermissionsPage,StudentPage}.{java,html}`
- Grid: `tool/component/GbGradeTable.{java,html}`, `tool/src/webapp/scripts/gradebook-gbgrade-table.js`
- Item Order: `tool/panels/SortGradeItemsPanel.{java,html}`, `SortGradeItemsByGradeItemPanel.html`, `SortGradeItemsByCategoryPanel.html`, `tool/src/webapp/scripts/gradebook-sorter.js`, shared `webcomponents/.../sakai-reorderer`
- View Columns: `tool/panels/ToggleGradeItemsToolbarPanel.{java,html}`
- Modals/panels: `tool/model/GbModalWindow.{java,html}`, `tool/panels/**/*.{java,html}`,
  `tool/panels/importExport/*.{java,html}`, `tool/panels/AjaxBootstrapTabbedPanel.{java,html}`;
  shared contract in `library/src/skins/default/src/sass/components/_sakai-modal.scss`
- Feedback: `tool/component/GbFeedbackPanel.java`
- App and URLs: `GradebookNgApplication.java`, `WEB-INF/tools/sakai.gradebookng.xml`
- Bundle: `gradebookng/bundle/src/main/bundle/gradebookng.properties`
- Skin: `library/src/skins/default/src/sass/modules/tool/gradebook/_gradebook.scss`,
  `library/src/skins/default/src/sass/print.scss`,
  `library/src/skins/default/src/sass/components/_sakai-tool-header.scss`,
  `library/src/skins/default/src/sass/components/_sakai-overflow-menu.scss`
- Modal focus fallback: `gradebookng/tool/src/webapp/scripts/gradebook-modal.js`
- Migrated-tool modal audit: `polls/tool/.../polls/list.html`, `msgcntr/messageforums-app/.../df*View*.jsp`,
  `content/content-tool/tool/.../sakai_filepicker_attach.vm`,
  `video-training/tool/.../video-training/categories.html`
- E2E: `e2e-tests/src/test/java/org/sakaiproject/e2e/tests/GradebookTest.java`,
  `GradebookNavigationTest.java`, `GradebookFilteredGradeEntryTest.java`, `GradebookFirstKeystrokeTest.java`

## 15. Playwright coverage plan

- Navigation: home header shows Add/Quick Entry/Import/Bulk edit/Settings/Permissions by role and
  width; no nav row; `aria-current` absent (no A1); `…` never empty.
- Flows: Quick Entry (with/without item) → Cancel; Settings → Cancel; Permissions → Cancel; Import
  → upload/cancel; every page returns to the Grades home via the portal crumb.
- Grid: existing filtered entry, first keystroke, summary previous/next, rubric preview, bulk delete
  tests stay green; add a toolbar/D test (filter, group, show columns, item order).
- Add checks that Import/Export is only in the overflow, View Columns shows real checkboxes, Item
  Order has `<sakai-reorderer>` and keyboard reorder updates hidden order inputs, the grid has no
  inner vertical scrollbar and no frozen columns under 48rem, and summary table scrollWidth equals
  clientWidth.
- Summary modal: A2/M segmented control, Done focus return, Print hidden on print, compact layout.
- Student: grade report H1, print action, table stacking at 390px; student never sees instructor
  actions.
- Roles: instructor (all), student (report only). TA is **blocked** in the local demo site (no TA
  member); verify with a TA fixture before shipping.
- Widths: 390 / 820 / 1280 containers, long German labels, light/dark, `prefers-reduced-motion`,
  axe on home/flows/summary.
- Added `GradebookNavigationTest` (header contract, no nav row, Settings return, student report).
  `GradebookTest` selectors were updated for the overflow menu, `.sakai-actions` and the preview
  field. Execution on this local server is blocked by the Worksite Setup fixture; the classes compile
  and are ready for CI or a seeded course fixture.

## 16. Phase log

| Phase | Shipped |
|---|---|
| 1 | Target design approved by the user; reference recorded. |
| 2 | `BasePage` nav removed; `.sakai-tool-body`; view H1s on home, Quick Entry, Import/Export, Settings, Permissions, student report; home header (Add, Quick Entry, Bulk Edit, Import/Export/Settings/Permissions in `…`); empty states; Permissions Cancel; shared `--from-medium` tier; print-safe actions. |
| 3 | Home toolbar regrouped as `.sakai-table-toolbar`; Bulk Edit moved to the header; grid column/cell menus use `si-three-dots` and accessible names; summary modal H2 title, `.sakai-segmented-control` A2 + review-mode banner, stacked summary table; banners migrated; feedback panel uses `sakai-banner`. |
| 4 | Quick Entry form sections/fields/labels, stacked editable table, footer actions, always-visible Cancel; student report H1 + Print in the header; summary table shared with the student report. |
| 5 | Settings footer `.sakai-actions`, form fields/choices/help, category/schema tables and schema layout; Permissions fields/actions and Cancel. |
| 6 | Add/Edit item modal fields/choices/footer; modals moved outside the main form (nested-form fix); cancel is an Ajax link; date-picker library loaded from `BasePage`; Import/Export headers, file field, tables, actions and wizard footers; Bulk Edit/Delete/Zero/Ungraded/Override panels use shared actions and banners. |
| 7 | Print toolbar hiding, dark/brand checks, compact/medium/wide checks, axe on home/flows/summary/student, reference/roadmap updates. |
| 8 | Review polish: Import/Export moved to P3 (always in `…`); shared `.sakai-select` primitive; shared `.sakai-modal` shell + modal contract; ghost button height aligned with primary/secondary; settings accordion spacing/borders; radio/checkbox label rhythm; Quick Entry column widths; import section spacing and sentence-case headings. |
| 9 | Second review: every Gradebook modal uses `.sakai-modal` (custom export, confirmations, GbModalWindow); Polls, Forums, Resources and Video Training modals audited and given the contract (Messages/Announcements/Statistics have no modals); Create Another centered; consistent centered modal positioning and wider Course Grade Override/Breakdown; Item Order uses `<sakai-reorderer>`; View Columns rebuilt as a Niobe panel with real checkboxes; main grid no longer has a fixed internal height; frozen columns disabled under 48rem with narrower mobile columns; summary table overflow removed; Quick Entry hides the group filter when no item is selected. |
| 10 | Third review: the grid no longer autofocuses or scrolls the page to the first student on load, and mouse clicks no longer scroll the page before activating a summary link; the Tabulator header is sticky so the first row utility of the old fixed height is kept without a nested scrollbar; Item Order uses the canonical reorderer markup (`list-group-item reorder-element sakai-reorder-row`, `.btn.btn-icon`, `data-action`) and the shared row radius; View Columns drops the legacy category signals, per-item three-dot menus and dead handlers, and hides the category row when categories are off; migrated-tool modals win over the portal modal defaults (sunken header, primary text, transparent circular close); toolbar/table gap is 24px; grid three-dot menus are 24px circular with an inset hover; dead Gradebook sorter CSS and legacy stylesheet copies removed. |

### Verification snapshot

- Browser: `localhost:8080`, English UI (server JVM set to `en_US` for the check), instructor + student.
- No `.navIntraTool` on any Gradebook page. One H1 per view. Header tiers behave at 390/820/1280.
- Modal open/cancel, summary tabs, review banner, stacked summary at 390, add-item validation, settings/import pages load without Wicket page errors; creating a grade item still succeeds after moving modals outside the main form.
- All Gradebook modals use the shared `.sakai-modal` shell; Custom Export is `800px` and centered; add-item actions are vertically centered; summary table `scrollWidth == clientWidth`.
- Item Order uses the canonical `<sakai-reorderer>` markup and keyboard `e`/`d` reorder updates the hidden order inputs. View Columns is a 280px Niobe panel with real checkboxes and no legacy category signals or per-item menus.
- The grid opens without a page scroll or cell focus, clicking a student summary link opens the modal without moving the view, and only keyboard navigation scrolls the page/cell into view. Migrated-tool modals (Polls, Video Training, Forums) use the shared sunken header and transparent close control; the toolbar/table gap is 24px.
- Main grid has no inner vertical scroll (`scrollHeight == clientHeight`); frozen columns are disabled at 390px and the student/course-grade widths are reduced.
- Cross-tool modal audit: Polls, Forums, Resources and Video Training modals received the same contract classes.
- axe (serious/critical) is clean on Quick Entry, Settings, Import/Export, Permissions and the summary modal. The home grid keeps Tabulator's own grid-role findings and the `sakai-user-photo` command-name finding; they belong to the grid/webcomponent, not this chrome.
- E2E: `GradebookTest`/`GradebookNavigationTest` compile; execution against this local server is **blocked** because the Worksite Setup site-creation fixture does not expose `form[name=addCourseForm]` for `instructor1` and no TA role exists in the demo sites. Run the classes in CI or with a seeded course/TA fixture.

## 17. Exceptions and risks

| Risk / exception | Decision | Follow-up |
|---|---|---|
| Tabulator grid is not `.sakai-table` | Keep the grid engine; migrate its chrome, toolbar and menus | Revisit only if the grid is replaced |
| Settings accordion kept | Collapse state is part of the form; use sakai primitives inside | None |
| Summary table category `tbody` groups | Add `--stack`/`data-label` without flattening categories | Check at 390px |
| No header R | Portal crumb + footer Cancel already provide the exit; R would duplicate | Add R only if the portal crumb changes |
| No A1 row | Single home; Settings/Permissions are P3 | If a second peer view appears, add `.sakai-tool-nav` |
| Shared medium tier | Additive `__secondary--from-medium`; no change to existing tools | Document in chrome contract |
| Permissions Cancel | New footer Cancel (behavior-neutral exit) | Confirm with product |
| Bulk Edit in the header | It is an action on grade items, not a data control | P2, visible at wide |
| Import/Export always in `…` | It is an occasional workflow, not a frequent peer | Keep it P3 unless usage data says otherwise |
| Grade summary title as H2 | Improves modal structure | Keep `aria-labelledby` |
| Modals moved outside the main form | Fixes invalid nested forms and restores modal Ajax actions | Verify all modal actions after future form changes |
| `lang-datepicker.js` loaded from `BasePage` | The AJAX modal's `SakaiDateTimeField` did not load its header script; the due-date field needs `SDP` | Remove if Wicket starts adding it for AJAX content |
| Tabulator axe findings | Grid role structure and `sakai-user-photo` command names are engine/webcomponent findings | Fix in the grid/webcomponent, not the tool chrome |
| Grid height and frozen columns | The grid no longer sets an internal height; the page scrolls naturally and the Tabulator header is sticky. Frozen columns are enabled only at `>= 48rem`; below that the student/course-grade columns narrow and the grid scrolls horizontally only when the data needs it. | Recheck a very large roster for performance; keep the sticky header instead of a nested scrollbar |
| Reorderer | Item Order uses the canonical `<sakai-reorderer apply-dom>` markup and `data-action` move buttons; hidden order inputs are updated from DOM order on the `reordered` event. Shared row radius now wins over Bootstrap `list-group-item` first/last-child rules. | Verify the categorized tab with a site that has categories |
| Grid initial focus | Tabulator's default range remains, but `selectableRangeAutoFocus` is off and table focus uses `preventScroll`; only keyboard navigation scrolls the grid/page. | Recheck Tab/arrow entry into the grid after future Tabulator upgrades |
| View Columns legacy | Category dots, per-item three-dot menus and their handlers are gone; the category row is rendered only when categories are enabled. | Check a categories-enabled site for indeterminate category checkboxes |
| Modal specificity | Shared modal header/close rules use `.sakai-modal--dialog` ancestry so they beat the portal `.modal-content .modal-header` defaults; close controls preserve the Bootstrap X image while using a transparent circular hover. | Keep new modal rules above the portal legacy rules in specificity |
| Dead style copies | `gradebook-*.css` copies in the skin folder were not linked and duplicated `_gradebook.scss`; removed with the sorter stylesheet. | Do not re-add standalone Gradebook CSS files |
| E2E fixture blocked locally | Worksite Setup does not expose `addCourseForm` for `instructor1`; no TA role | Run in CI or seed a course + TA |
| Settings Categories choice rows | Still use a nested `<label><input>` shape in the editable category table | Convert to direct input + `.sakai-form-label` when that table is next touched |
| Print sort indicators | DataTables/TableSorter arrows still print in the student summary | Add a print-only hide for the sort control in a follow-up |

## 18. Approval

Status: **approved** by the user on 2026-11-22; product implementation followed the approved design. The four questions below remain the record of the approved decisions.

Open questions for approval:

1. Approve removing the nav row entirely (no A1) and moving Quick Entry/Import/Bulk edit to the home
   header, Settings/Permissions to `…`.
2. Approve **no header back link** on flows (portal crumb + footer Cancel), with a new Cancel on
   Permissions.
3. Approve keeping Tabulator and the Settings accordions as deliberate exceptions.
4. Approve adding the shared medium-tier modifier to `_sakai-tool-header.scss`.
