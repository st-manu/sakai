# Assignments — Niobe full-refactor reference

Modules/engines: `assignment/api`, `assignment/impl`, `assignment/tool` (Velocity/CHEF) ·
Status: **Phases 1–5 shipped; forms 4B field-level follow-up pending** · Prompt: [`../tool-navigation-refactor-prompt.md`](../tool-navigation-refactor-prompt.md)
Model: [`../navigation-model.md`](../navigation-model.md) · Chrome: [`../../library/docs/sakai-ui-chrome.md`](../../library/docs/sakai-ui-chrome.md)

This is the Phase 0 audit and Phase 1 target design. **No product code has been changed yet.**
The tool is the pilot for the full refactor described in `navigation-model.md` §8.

## 1. Module / engine matrix

| Module | Engine | Entry point | Templates | JS | Tests |
|---|---|---|---|---|---|
| `assignment/api` | Java API + bundles | `AssignmentService`, `assignment.properties` | — | — | unit tests |
| `assignment/impl` | Java / Hibernate | `AssignmentServiceImpl`, content producer, jobs | — | — | unit/integration tests |
| `assignment/tool` | **Velocity / CHEF** | `AssignmentAction.java` (17k lines), `WEB-INF/tools/sakai.assignment.grades.xml` | `assignment/tool/src/webapp/vm/assignment/*.vm` (32 templates + `instructor_new_edit/*`) | `assignment/tool/src/webapp/js/{assignments,assignments-reorder,assignmentsByStudent,instructorNewEdit,studentViewSubmission,scoringAgent,video-recorder}.js` | `e2e-tests/.../Assignment*Test.java` |
| `velocity/tool` | Shared Velocity macros | `VM_chef_library.vm`, `permissions.vm` | `#searchFilterPanel`, `#viewFilterPanel`, `#pagerPanel`, `#sakaiToolHeader` | shared overflow/menu JS | shared E2E |
| `library` | Sakai skin | `modules/tool/assignments/_assignments.scss` (696 lines), shared `components/*` | — | — | visual/E2E |

**One app, one view engine.** There is no Wicket, JSF, Thymeleaf or RSF Assignments surface. The only
nested/shared surface is the shared **Permissions** page (`velocity/tool/.../permissions.vm`, Lit
`sakai-permissions`). External tool launch and scoring-agent markup are fragments, not separate
navigable apps. Gradebook, Lessons, Rubrics, Site Info and Date Manager link into Assignments but
are not part of this refactor.

Tool id: `sakai.assignment.grades`; tool title: **Assignments**.

## 2. Current tree (before)

Rendered from the real UI on `localhost:8080` as `instructor1` (AFFV_653D_3978) and `student012`;
screenshots in [`../screenshots/`](../screenshots/).

```text
Assignments (Velocity tool)
├─ Home: Assignments (lisofass1)                       H1 "Assignments"
│  ├─ A1 Assignments                                   current <span class="current">
│  ├─ A1 Add                                            P0-S, lives in the same row
│  ├─ A1 Assignments by Student (lisofass2)
│  ├─ A1 Grade Report (grarep)
│  ├─ A1 Student View (stuvie)
│  ├─ A1 Reorder (flow, doReorder)
│  ├─ A1 Options (utility, doOptions)
│  ├─ A1 Trash (admin list, removed assignments)
│  ├─ A1 Permissions (shared utility)
│  ├─ D tag filter, search, group filter, view filter, pager, page size
│  ├─ Table: title/for/status/open/due/modified/submitted/scale/tags/select
│  ├─ Row actions: Edit | Duplicate | Grade (small links under the title)
│  └─ Bulk: Remove Selected / Publish Selected / Unpublish Selected (always visible, disabled)
├─ Assignments by Student                             H1 + same A1 row + DataTable
├─ Grade Report                                       H1 + same A1 row + search/filter/export/pager
├─ Student View (mode)                                H1 "Assignments" + same A1 row + banner + student table
├─ Trash (admin list)                                 H1 + same A1 row + pager + bulk Restore / Permanently Remove
├─ Permissions (shared)                               H1 "Permissions" + shared table, no A1
├─ Assignment detail (doView_assignment / _as_student) H3 "Viewing assignment..."
│  ├─ no A1, no R, no object actions
│  ├─ summary table + instructions
│  └─ Done (submits doDone_view_assignment)            only exit
├─ Add / Edit assignment                              H1 "Add new assignment" / "<title> - Edit"
│  ├─ A1 repeated as javascript:void(0) links (ASN.submitForm)
│  ├─ no R; footer Cancel
│  └─ `.act`: Post / Preview / Save Draft / Cancel
├─ Preview assignment                                 H3 "Preview" + A1 repeated + Post/Save Draft/Edit/Done
├─ Reorder                                            H1 "Organize Default Assignment List View" + A1 + Save/Cancel
├─ Options                                            H1 "Options" + A1 + two radio groups + Update/Cancel
├─ Submission list (selected assignment)              H1 "<title> - Submissions" + A1 repeated
│  ├─ Grader toggle, default-grade form, send feedback, allow resubmission
│  ├─ Download All / Upload All / Release Grades / Unrelease Grades / Print notes
│  ├─ D group filter, search, pager
│  └─ student table -> grading
├─ Grading submission                                 H3 "<title> - Grading/Re-grading" + A1 repeated
│  ├─ previous/next/previous ungraded/next ungraded + "Return to List"
│  ├─ reminder, submission, grade form, rubric/grader
│  └─ footer Save / Return / Cancel
├─ Student submission                                 H3 "<title> - In progress/Submitted"
│  ├─ A2 time sheet tabs when assignment has an estimate
│  ├─ Submission / Attachments sections
│  └─ footer Confirm / Preview / Save Draft / Cancel (confirmation dialog)
├─ Student grade                                      H3 assignment title + A2 time sheet tabs
│  └─ footer "Back to list"
├─ Student confirmation / preview / honor pledge / group error   H3 + footer buttons
├─ Bulk operation                                     H3 + summary + submit/cancel
└─ Upload All                                         H3 + instructions + file + Download template / Upload / Cancel
```

### Current click counts (measured)

| Task | Wide | Compact |
|---|---|---|
| Create assignment | 1 (Add) + Post | **2** (Tool Options → Add) + Post |
| Open an assignment | 1 (title) | 1 |
| Edit from list | 1 (Edit) | 1 (Edit inside row) |
| Grade a submission | 2 (Grade → student row) | 2 |
| Return from assignment detail | 1 (Done), no back link | 1 |
| Return from edit/preview | 1 footer Cancel/Done | 1 |

## 3. Inventory

Roles follow the decision tree in `navigation-model.md` §4.4. “Current state” is what the browser
actually renders.

### 3.1 Tool-level (A1, P0, P1–P4)

| Label | Bundle key | Source | Destination | Role | Zone | Current state | Scope | Permission | Notes |
|---|---|---|---|---|---|---|---|---|---|
| Assignments | `lisofass1` | `assignment_macros.vm#navBarHREF` | `view=lisofass1&sakai_action=doView` | A1 | nav row | current `<span class="current">` | tool | add/grade | No `aria-current`; equal weight to all |
| Add | `new` | same | `doNew_assignment` | **P0-S** | nav row | link | tool | `asn.new` | Primary action demoted to a tab |
| Assignments by Student | `lisofass2` | same | `view=lisofass2` | A1 | nav row | link | tool | add/grade | DataTables list |
| Grade Report | `gen.grarep` | same | `view=grarep` | A1 | nav row | link | tool | `asn.gradeall` | Export links live in the table toolbar |
| Student View | `gen.stuvie` | same | `view=stuvie` | A1 / mode | nav row | link | tool | `asn.new` | Has an explanatory banner |
| Reorder | `gen.reorder` | same | `doReorder` | **P2** (flow) | nav row | link | tool | `allowAllGroups && assignmentscheck` | Full reorderer; not a peer view |
| Options | `options` | same | `doOptions` | **P3** | nav row | link | tool | `allowUpdateSite && enableViewOption` | Two site display options |
| Trash | `removedAssignmentList` | same | `view=Assignment.mode_list_removed_assignments` | **A1 admin** | nav row | link | tool | `allowRecover` | Admin-only peer list |
| Permissions | `permis` | same | `doPermissions` | **P3** | nav row | link | tool | `allowUpdateSite` | Shared `sakai-permissions` |

### 3.2 Home/list — data and row controls

| Label | Source | Role | Zone | Current state | Notes |
|---|---|---|---|---|---|
| Tag selector + Search using tags + Clear | `chef_assignments_list_assignments.vm` | D | toolbar | `.sakai-table-toolBar mb-3`, legacy wrappers | `#tag_selector`, `#btnSearchTags1`, `#btnSearchTagsClear` |
| Search | `#searchFilterPanel` | D | toolbar | shared macro | keeps `form_search` |
| Filter by group | group filter form | D | toolbar | native `<select>` | only when groups exist |
| View (All/Drafts/Published/Active/Inactive) | filter form | D | toolbar | native `<select>` | `filterOption` |
| Pager + page size | `#pagerPanel` | D | toolbar | `sakai-table-pagerContainer` | duplicate pager markup appears twice in DOM |
| Sort by title/for/status/open/due/modified/submissions/scale | table headings | D | table head | `javascript:void(0)` + icons | no `aria-sort` |
| Title link | table cell | object entry | table | link | detail (instructor) or submission (student) |
| Edit / Duplicate / Grade | `.itemAction` | row actions | table | three inline links under the title | no `…`; Edit is `gen.revi` |
| View Submissions | `viewsubmissions` | row action | table | link | ungraded assignments |
| Select | checkbox | P0-B selection | table | checkbox | `ASN.checkEnableRemove` |
| Remove Selected / Publish Selected / Unpublish Selected | list template | **P0-B** | footer | `.act`, always rendered disabled | should appear only with a selection |
| Empty list | `gen.thearecur1` | empty state | body | `sak-banner-info` | not an actionable empty state |

Student list is the same template with a reduced column set (no For/Submitted/Scale/Tags/Select,
adds Grades) and no A1 row.

### 3.3 Object and detail surfaces

| Label | Source | Role | Zone | Current state | Notes |
|---|---|---|---|---|---|
| Viewing assignment… | instructor/student detail templates | H1 (wrong level) | body | `<h3>` | no view H1; no A1; no R |
| Settings summary | `itemSummary` table | data | body | table | created/open/due/accept/group/grade |
| Assignment instructions + attachments | detail templates | data | body | cards/tables | mixed Bootstrap |
| Done | detail templates | exit | footer | primary button | only exit; no back link |
| Edit | row menu on list | **P0-O** | object header | missing on detail | exists only on list |
| Preview | edit flow | P1 | object header | missing on detail | `doPreview_assignment` is session-based |
| Duplicate | row menu | P3 | object `…` | link on list | no confirmation |
| Grade/View submissions | row menu | P1 (instructor) | object | link on list | opens submission list |
| Assignment / Time sheet | `navBarTimesheet` | A2 | object header | two-chip `navIntraTool` + JS show/hide | only on student submission/grade when `isTimesheet` |

### 3.4 Flows

| Surface | Header today | Actions today | Exit today | Main problems |
|---|---|---|---|---|
| Add/Edit assignment | H1 “Add new assignment” / “<title> - Edit” | Post, Preview, Save Draft, Cancel in `.act` | footer Cancel | A1 repeated as JS links; legacy fields; huge form |
| Preview assignment | H3 “Preview” | Post, Save Draft, Edit, Done | Done | A1 repeated; no H1 |
| Reorder | H1 “Organize Default Assignment List View” | Save, Cancel | Cancel | A1 repeated; primary Save second visually (Cancel secondary) |
| Options | H1 “Options” | Update, Cancel | Cancel | A1 repeated; legacy fieldset/radio markup |
| Bulk operation | H3 | submit, Cancel | Cancel | A1 repeated; no H1 |
| Upload All | H3 | Download template, Upload, Cancel | Cancel | A1 repeated; `reqStarInline` |
| Grading submission | H3 “<title> - Grading” | previous/next/ungraded, Return to List, save/return/cancel | Return to List / Cancel | A1 repeated; navigation inside object |
| Student submission | H3 “<title> - In progress” | Confirm, Preview, Save Draft, Cancel | Cancel | no tool/object header; A2 tabs as chips |
| Student grade | H3 title | Back to list | Back to list button | return rendered as an action |
| Student confirmation | H3 | Back to list | Back to list | return rendered as an action |
| Student preview | H3 | Proceed, Save Draft, Edit | Edit | no header |
| Permissions | H1 Permissions | Save, Cancel | Cancel | shared Lit component, already migrated |

## 4. Browser findings (evidence)

Captured on `http://localhost:8080` only, Chromium, en-US, 1280/900/600 px. Portal timezone and
“pinned sites” banners are portal chrome and not part of this tool.

| # | Finding | Evidence |
|---|---|---|
| B1 | Nine equally weighted chips mix places, the create action, a flow, two utilities and admin. | `assignments-instructor-list.png`; nav dump: Assignments, Add, Assignments by Student, Grade Report, Student View, Reorder, Options, Trash, Permissions |
| B2 | Current item is a dark `<span class="current">`, not a link and not `aria-current`. | `assignments-instructor-list.png`; DOM dump |
| B3 | At compact width the whole row is replaced by a `<div class="dropdown-toggle dropdown-navIntraTool">Tool Options</div>`; Add is not reachable without opening it. | `assignments-instructor-list-compact.png`, `-compact-open.png` |
| B4 | The compact toggle is a **DIV**, not focusable, with no `role`, `aria-expanded` or keyboard handling; only pointer click opens it. | DOM: `DIV||` (no role/aria-expanded); `.dropdown-active` after click |
| B5 | The list table is `table table-hover table-striped table-bordered` with no `--stack`; at 600 px “Modified Date”, “Scale”, “Tags”, “Select” are clipped horizontally. | `assignments-instructor-list-compact.png` |
| B6 | The assignment detail is a dead end: `<h3>Viewing assignment...</h3>`, no A1, no R, no Edit/Grade; the only exit is a Done button. | `assignments-instructor-assignment-detail.png`; DOM `nav: []`, `actions: [Done]` |
| B7 | Add/Edit repeats the full A1 row as `javascript:void(0)` links and has no R. | DOM dump of create/edit; `assignments-instructor-edit.png` |
| B8 | Edit H1 is “Demo Assignment 1 - Edit”, i.e. object title + edit suffix, not a view name. | DOM dump; template line 154 |
| B9 | Grades/options/reorder/trash screens repeat the same A1 row; Reorder and Options are transient flows presented as peers. | `assignments-instructor-reorder.png`; DOM dumps |
| B10 | Grade Report puts “Download Spreadsheet” links in the table toolbar (`sakai-table-toolBar-centre`), mixing D with P3 exports. | DOM toolbar dump |
| B11 | Submission list puts object-level actions (Upload All, Release Grades, Unrelease Grades, Print) as plain links in a `.listNav` strip. | `chef_assignments_instructor_list_submissions.vm` lines 136–164 |
| B12 | Row actions are three separate inline links under the title, not one `…`. | `assignments-instructor-list.png` |
| B13 | Bulk actions are always rendered, disabled before a selection. | Template lines 836–845 |
| B14 | Permissions is already a shared `sakai-permissions__table` with Save/Cancel and a proper H1; it needs only its host header/back contract. | `assignments-instructor-permissions.png` |
| B15 | Student list has no A1 (correct, one view) but also no header actions; submission form has no H1 and no R. | `assignments-student-list.png`, `assignments-student-submission.png` |
| B16 | Timesheet A2 is a JS chip row with hidden `<span>`s and `href="javascript:void(0)"`; current tab is `.current`, not a selected control. | `assignment_macros.vm#navBarTimesheet` |
| B17 | Empty states are info banners, not `.sakai-empty-state`, on Home and Trash. | DOM dumps `gen.thearecur1` |
| B18 | Many forms still use `fieldset/legend > h3`, `div.checkbox`, `instruction`, `reqStarInline`, `alert alert-info`, and Bootstrap grid utilities. | New/Edit template; dump banners include `$reviewSwitchNe2` as literal text |

## 5. Diagnosis

| Pattern | Applies | Detail |
|---|---|---|
| F1 flat soup | **Yes** | B1: A1, P0-S, flow, utilities and admin in one row |
| F2 global menu re-emitted on flows | **Yes** | B7/B9: create/edit/reorder/options/grading all repeat A1 |
| F3 current chip | **Yes** | B2: `<span class="current">`; no `aria-current` |
| F4 no tool/object hierarchy | **Yes** | B6: detail drops A1 but has no object navigation or actions |
| F5 nested tools flat | No | No L4 tool in Assignments |
| F6 flows as peers | **Yes** | Add, Reorder, Options, Permissions in A1 |
| F7 search in navigation | No | Search is in the table toolbar (good), though wrappers are legacy |
| F8 bulk/row actions in header | Partly | Bulk is in the table footer (good place, bad visibility); row actions are inline links |
| F9 inconsistent labels | **Yes** | Reorder vs “Organize…”, Trash vs removed assignments, “Return to List” vs “Back to list” |
| F10 two navigation rows | **Yes** | A1 + timesheet A2 in the same `navIntraTool` style |
| F11 JS-owned menus | No | Menu is server-rendered; compact toggle is JS/CSS |
| F12 all-or-nothing responsive | **Yes** | B3/B4: server row becomes a pointer-only div; table clips |
| F13 title ownership | **Yes** | B6/B8: H3 detail, object title + suffix on edit |
| F14 permission states | Partly | Items disappear (good), but Add/utility gating differs per template |
| F15 return as action | **Yes** | B6 Done; student “Back to list” buttons |
| F16 every action in header | Partly | Object actions live in the list, not the object; submission actions in a strip |
| F17 FAB risk | No current FAB | Do not introduce one |

Surface consistency: the list has an H1 and toolbar, the detail has no H1, the flow repeats A1, and
the submission list mixes object actions with the table. These are different products on the same
tool.

## 6. Target tree

Roles: R return · A1 tool sections · A2 object views · P0-S/O/F/B · P1/P2 · P3/P4 · D · M.

```text
Assignments
├─ A1 Home: Assignments (lisofass1)                   H1 "Assignments"
│  ├─ P0-S Add assignment                             header + empty state
│  ├─ P2 Reorder                                      header from wide, `…` below
│  ├─ P3 Options                                      `…`
│  ├─ P3 Permissions                                  `…`
│  ├─ A1 Assignments | Assignments by Student | Grade Report | Student View [| Trash admin]
│  ├─ D toolbar: tag filter · search · group filter · view filter · pager · page size
│  ├─ table: title primary + metadata, row `…` (Edit, Duplicate, View submissions)
│  ├─ P0-B Remove / Publish / Unpublish (selection bar)
│  └─ empty state: Add assignment
├─ A1 Assignments by Student                          H1 + A1 + DataTable
├─ A1 Grade Report                                    H1 + A1 + toolbar; exports in `…`
├─ A1 Student View                                    H1 + A1 + mode banner + student table
├─ A1 Trash (admin)                                   H1 + A1 + pager + table + bulk Restore/Permanently remove
├─ L3 Reorder                                         H1 "Reorder assignments" + Save/Cancel (no A1)
├─ L3 Options                                         H1 "Options" + Update/Cancel (no A1)
├─ L3 Permissions                                     H1 "Permissions" + shared component (no A1)
├─ L2 Assignment detail                               H1 assignment title
│  ├─ R ← Assignments (preserve A1 view/filter/page)
│  ├─ A2 Details | Submissions (instructor)
│  ├─ P0-O Edit assignment
│  └─ P3 Duplicate (object `…`)
├─ L3 Add/Edit assignment                             H1 "Add assignment" / "Edit assignment"
│  ├─ no A1, no header R (footer Cancel is the exit)
│  └─ P0-F Post · Preview · Save Draft · Cancel in `.sakai-actions`
├─ L3 Preview assignment                              H1 "Preview assignment" + Post/Save Draft/Edit/Done
├─ L2 Submissions (assignment object view)            H1 assignment title
│  ├─ R ← Assignments
│  ├─ A2 Details | Submissions
│  ├─ P2 Upload All
│  ├─ P3 Download All · Print notes · Send feedback · Allow resubmission
│  ├─ P4 Unrelease Grades
│  ├─ P0-B Release Grades (selection bar/footer)
│  └─ table: student primary, status/grade, row `…` (Grade)
├─ L3 Grading submission                              H1 "Grade submission"
│  ├─ R ← Back to Submissions
│  ├─ A2 Assignment | Time sheet when applicable
│  └─ P0-F Save and release · Save without release · Return · Cancel
├─ L3 Student submission                              H1 assignment title
│  ├─ A2 Assignment | Time sheet (`.sakai-segmented-control`, in place)
│  └─ P0-F Submit · Preview · Save Draft · Cancel
├─ L3 Student grade                                   H1 assignment title
│  ├─ R ← Assignments
│  └─ A2 Assignment | Time sheet
├─ L3 Student confirmation                            H1 "Submission confirmation"
│  └─ single exit "Back to Assignments" in footer
├─ L3 Student preview / honor pledge / group error    H1 task name + footer
├─ L3 Bulk operation                                  H1 task name + summary + `.sakai-actions`
└─ L3 Upload All                                      H1 "Upload submissions" + file + `.sakai-actions`
```

`Trash` is kept as the fifth A1 (admin peer list) because `navigation-model.md` §5.1 lists it as an
A1 and it is a peer list of a different object set, not a configuration utility. `Options` and
`Permissions` are P3 admin utilities and never A1. `Reorder` is a flow, not a place.

## 7. Surface contracts

| Surface | Header | Navigation | Actions | Data/forms | Exit |
|---|---|---|---|---|---|
| Home/list | H1 “Assignments” | `.sakai-tool-nav` (2–5) | P0-S Add; P2 Reorder; `…` Options/Permissions | D in `.sakai-table-toolbar`; table; row `…`; empty state; pager; P0-B | Portal crumb |
| By Student | H1 | A1 | none | D + DataTable | Portal crumb |
| Grade Report | H1 | A1 | `…` exports | D + table + pager | Portal crumb |
| Student View | H1 “Assignments” | A1 | mode exit link in banner | banner + student table | Portal crumb / exit link |
| Trash | H1 “Trash” | A1 | P0-B Restore / Permanently remove | pager + table | Portal crumb |
| Assignment detail | H1 assignment title | R + A2 (instructor) | P0-O Edit; `…` Duplicate | summary + instructions + attachments | R |
| Submissions | H1 assignment title | R + A2 | P2 Upload All; `…` Download/Print/Feedback/Resubmission; P4 Unrelease; P0-B Release | D + student table + row `…` | R |
| Add/Edit | H1 task name | none | P0-F Post; Preview, Save Draft, Cancel | `.sakai-form-section` / field / choice | footer Cancel |
| Preview | H1 task name | none | Post, Save Draft, Edit, Done | read-only preview | footer Done |
| Reorder | H1 “Reorder assignments” | none | P0-F Save; Cancel | reorderer list | footer Cancel |
| Options | H1 “Options” | none | P0-F Update; Cancel | two choice groups | footer Cancel |
| Permissions | H1 “Permissions” | none | Save; Cancel | shared component | portal crumb / Cancel |
| Grading | H1 “Grade submission” | R | P0-F save/release; Return; Cancel | submission + grade form | R / Return |
| Student submission | H1 assignment title | A2 segmented | P0-F Submit; Preview; Save Draft; Cancel | submission sections | footer Cancel |
| Student grade | H1 assignment title | R + A2 | none | feedback/rubric | R |
| Confirmation | H1 “Submission confirmation” | none | Back to Assignments | summary | footer |
| Bulk / Upload | H1 task name | none | submit primary; Cancel ghost | summary/file | footer Cancel |

## 8. Mapping (current → target)

| Current | Target | Change |
|---|---|---|
| A1 Assignments | A1 Assignments | keep; current gets `aria-current="page"` |
| A1 Add | P0-S Add assignment | **move** to page header + empty state; not a tab |
| A1 Assignments by Student | A1 | keep |
| A1 Grade Report | A1 | keep; exports move to `…` |
| A1 Student View | A1 | keep; banner already explains mode |
| A1 Reorder | P2 Reorder | **demote/move** to header, flow surface |
| A1 Options | P3 Options | **demote** to `…` |
| A1 Trash | A1 Trash (admin) | keep; admin peer list |
| A1 Permissions | P3 Permissions | **demote** to `…`, shared surface |
| Detail H3 + Done | H1 + R + A2 + P0-O/P1/P3 | **rebuild** object header |
| Row action links | one `…` row menu | **consolidate**; keep accessible names “Edit <title>”, “Grade <title>” |
| Bulk disabled buttons | P0-B selection bar | **show only with a selection** |
| Info banner empty list | `.sakai-empty-state` + Add | **replace** |
| Legacy wrappers | `.sakai-table*`, `.sakai-form*`, `.sakai-actions` | **convert** touched markup |
| A1 repeated on flows | none | **remove** |
| Done/Back-to-list buttons | R back link where it is navigation | **replace** |
| Time sheet chips | `.sakai-segmented-control` | **convert in place**, keep IDs/JS |

## 9. Zones, priorities and responsive plan

Home header:

| Priority | Action | Wide ≥48rem | Medium 36–47.999rem | Compact <36rem |
|---|---|---|---|---|
| P0-S | Add assignment | visible | visible | visible |
| P2 | Reorder | visible | `…` (`data-priority="2"`) | `…` |
| P3 | Options | `…` | `…` | `…` |
| P3 | Permissions | `…` | `…` | `…` |

- No P1 is defined: there is no frequent secondary that is not A1 or P0-S. This is allowed by the
  model (“a tool does not need every role”).
- `…` is rendered only when it has an item (P2 below wide, P3 always).
- At compact, the P0-S stays visible in the header; no “Tool Options” div.
- No FAB; no count-based collapse; no `utilityCount`/`--collapsed`.
- Long labels (German) wrap; the title never gets pushed off-screen.
- Reorder a11y: instruction text references drag and move buttons; keep both.

## 10. Phase plan

Five phases because the tool has two list families (tool-level and assignment-level), a 1,600-line
form, and a separate student flow set. Each phase is independently shippable and testable.

| Phase | Scope | Surfaces | Depends on | Verification | Docs |
|---|---|---|---|---|---|
| 1 | Navigation foundation + home/list + A1 peers | list, By Student, Grade Report, Student View, Trash, shared header macro | discovery | Playwright nav + a11y + compact/medium/wide | reference §nav |
| 2 | Object navigation | assignment detail, submission list, grading, student grade/detail | 1 | Playwright object detail, A2, R, grading | reference §object |
| 3 | Tables | list, By Student, Grade Report, Trash, submission list | 1–2 | Playwright table, row `…`, empty, pager, bulk, widths | reference §tables |
| 4 | Forms | add/edit, preview, options, reorder, bulk, upload | 1 | Playwright form save/cancel/validation, existing JS hooks | reference §forms |
| 5 | Student flows + rest | student submission/confirm/preview/review, time sheet A2, banners, empty states, icons/tokens/print/responsive polish | 1–4 | full role/width/print matrix, existing Assignment* tests | reference complete |

**Phase 1 details**

- Replace `navBarHREF`, `navBarOnClick`, `navBarTimesheet` with typed Velocity macros or a shared
  partial: `assignmentsHeader` (H1, R, P0-S, P2, overflow), `assignmentsToolNav` (A1), and
  `assignmentsObjectHeader` (H1, R, A2, P0-O/P1/P3).
- Render A1 from data (`$allowAddAssignment`, `$allowGradeSubmission`, `$allowRecoverAssignment`,
  `$allowUpdateSite`, `$enableViewOption`, `$view`, `$current`) rather than re-deriving in every
  template.
- Home: `.sakai-tool-header`, Add primary, Reorder secondary, `…` (Options, Permissions); A1 with
  `aria-current="page"`; remove `navIntraTool`.
- By Student / Grade Report / Student View / Trash: same header/A1; no global actions except the
  surface's own.
- All flows (edit, preview, reorder, options, grading, etc.): remove `#navBar*`; keep H1; footer
  actions unchanged in phase 1.
- Detail: H1 + R + object actions (no A2 yet; A2 in phase 2).
- Update E2E selectors (`AssignmentTest`, `AssignmentGroupLockTest`, `AssignmentImportAnnouncementTest`,
  `AssignmentKeepDropCategoryTest`, `AssignmentTeachingAssistantTest`).
- So not break URLs: keep `view`, `sakai_action`, `assignmentId`, `formID`, CSRF fields.

**Phase 2 details**

- Assignment detail H1/R/A2/P0-O/P1/P3; preserve origin (`view`, filter, pager) in R.
- A2 Details/Submissions (instructor) using existing URLs; students get R only on the read-only
  detail (their submission is a flow, not an object view). Do not invent new endpoints.
- Submission list H1 assignment title; R; A2; move Upload All (P2), Download/Print/Feedback/
  Resubmission (P3), Unrelease (P4), Release (P0-B) to their zones.
- Grading: H1 “Grade submission”, R back to submissions; keep prev/next as object pagination in
  the footer, not the header.
- Student grade: R and time-sheet A2; remove “Back to list” button.
- Student detail: R; remove Done.

**Phase 3 details**

- `.sakai-table-toolbar` + `__filters` / `__scope`; keep `#searchFilterPanel`, `#viewFilterPanel`,
  `#pagerPanel` IDs and query parameters.
- `.sakai-table sakai-table--stack`; `caption.visually-hidden`; `__primary`, `__nowrap`,
  `data-label`; `aria-sort` on sortable th.
- Row `…` with Edit, Duplicate, View submissions; accessible names keep “Edit <title>”, “Grade
  <title>”.
- Bulk selection bar: hidden until selection; keep `#btnRemove`, `#btnPublish`, `#btnUnpublish`.
- Empty state with the same P0-S.
- Tags move into the primary cell as `.sakai-badge` metadata; keep `.tag-header` hook.
- By Student DataTables: add `--stack` only if DataTables remains stable; otherwise document a
  wide-table exception with `.sakai-table-wrap` scrolling.
- Grade Report: keep horizontal scroll for 255-row report; document the exception.

**Phase 4 details**

- Add/Edit: `.sakai-form-section` + `__title`, `.sakai-form-field`, `.sakai-form-label` (+
  `.required`), `.sakai-form-control`, `.sakai-form-choice-group`, `.sakai-form-help`,
  `.sakai-form-error`; no native multi-select.
- Keep every `name_*` ID, `eventSubmit_*`, CSRF token, CKEditor textarea IDs and `#new_assignment_*`
  hooks used by JS/E2E.
- Footer `.sakai-actions`: Post primary, Preview/Save Draft secondary, Cancel ghost.
- Options: two choice groups; Update primary, Cancel ghost.
- Reorder: `.sakai-actions`; help text; keep reorderer IDs and `#undo-all`/`#undo-last`.
- Bulk/Upload: `.sakai-actions`; keep `#uploadButton`, `#downloadButton`, `#cancelButton`.
- Convert `sak-banner-*` and `alert alert-info` in touched markup to `.sakai-banner`.

**Phase 5 details**

- Student submission: H1 assignment title; `.sakai-segmented-control` for Assignment/Time sheet;
  sections for submission/attachments; footer `.sakai-actions` with Confirm primary, Preview/Save
  Draft secondary, Cancel ghost; keep `#confirm`, `#preview`, `#save`, `#cancel` and the
  confirmation dialog.
- Confirmation/preview/honor pledge/group error: H1 task name; single exit.
- Preview assignment: H1 “Preview assignment”; footer.
- All banners, loading/error/empty states, `si si-*` icons, tokens, print, reduced motion,
  compact/medium/wide, dark mode and long labels.

## 11. Phase log

### Phase 1 — navigation foundation (shipped 2026-11-22)

**Shipped**

- New Velocity macros in `assignment_macros.vm`:
  - `assignmentsToolNav($current)` — A1 in `.sakai-tool-nav`, current item with `aria-current="page"`.
  - `assignmentsListHeader($current $showActions)` — home H1, P0-S Add, P2 Reorder, P3
    Options/Permissions in `…`, and A1.
  - `assignmentsPeerHeader($title $current)` — peer H1 + A1, no surface actions.
  - `assignmentsFlowHeader($title)` — flow H1 only.
- Removed `navBarHREF` and `navBarOnClick`, and every call site. No `.navIntraTool` remains on
  home, peers, Trash, Reorder, Options, Add/Edit, Preview, grading or peer review.
- Converted home/list, By Student, Grade Report, Student View, Trash, Reorder, Options, Add/Edit,
  Preview assignment, Preview grade, grading, student review edit and the submission-list header.
- Removed `page-header` blocks from the tool; every converted surface now owns
  `.sakai-tool-header__title`.
- Added bundle keys: `toolnav.views`, `actions.label`, `edit.title`, `preview.assignment.title`,
  `preview.grading.title`, `grading.title`, `review.submission.title`,
  `reorder.assignments.title`.
- Updated existing E2E selectors in `AssignmentTest`, `AssignmentGroupLockTest`,
  `AssignmentImportAnnouncementTest`, `AssignmentKeepDropCategoryTest` and
  `AssignmentTeachingAssistantTest`.
- Converted top-level alerts on converted surfaces from `sak-banner-*` to `sakai-banner`.

**Verification**

- Local Phase 1 smoke on `localhost:8080` (instructor1 + student012): home header, A1 current,
  Add/Reorder/`…`, By Student, Grade Report, Student View, Trash, Reorder, Options, Permissions,
  Add form, 600 px compact header, student list. No `.navIntraTool`; no `Tool Options` div;
  Add remains visible at 600 px; student has no A1 and no header actions.
- Screenshots: `assignments-phase1-list.png`, `assignments-phase1-list-compact.png`,
  `assignments-phase1-flow.png`, `assignments-phase1-permissions.png`,
  `assignments-phase1-student.png`, `assignments-phase1-submissions.png`.
- `AssignmentTest` and the other assignment E2E classes compile. Execution against this local
  server is blocked before the assignment flow by the site fixture (`addCourseForm` missing,
  `copySite` returns “Not permitted”), which is an environment limitation, not a tool regression.
  The targeted smoke above covers the changed navigation.

**Deviation**

- The submission list keeps A1 in phase 1 (`#assignmentsToolNav("lisofass1")`) so it is not a dead
  end before Phase 2 adds R + A2. Phase 2 replaces it.
- Permissions already renders its own `.sakai-tool-header` from the shared component; no wrapper
  header was added, to avoid a duplicate H1.

### Phase 2 — object navigation (shipped 2026-11-22)

**Shipped**

- `assignmentsObjectNav($current $assignmentReference $canGrade)` — A2 `Details | Submissions`
  with `aria-current="page"`.
- `assignmentsBackHeader($title)` — R + H1 for student detail and student grade.
- `assignmentsDetailHeader($title $assignmentReference $canUpdate $canGrade)` — R, object H1,
  P0-O Edit, P3 Duplicate in `…`, A2.
- Instructor detail: H1 assignment title, R, A2, Edit, Duplicate. Removed the H3 “Viewing
  assignment…”, the Done/Back-to-list button and the draft Cancel button. Draft Post and external
  tool launch remain.
- Student detail: H1 assignment title, R; removed the H3, the “Settings for” line and Done.
- Student grade: H1 assignment title, R; removed the H3 and footer “Back to list”.
- Submission list: R, object H1, A2, P2 Upload All, `…` Download All / Print notes / Unrelease
  (P4), P0-B Release in `.sakai-actions`; the old `.listNav` link strip is gone. A1 is gone.
- Grading (legacy and Sakai Grader variants): H1 “Grade submission”, R back to Submissions.
- `AssignmentGroupLockTest` now returns via `.sakai-back-link` instead of A1.

**Verification**

- Local smoke: instructor assignment detail (H1, R, A2, Edit, duplicate), A2 → Submissions
  (H1, R, A2, Upload All, Release), A2 → Details, student closed-assignment detail (H1, R, no A2),
  grading with the Sakai Grader (H1, R, component). No `.navIntraTool`.
- Screenshots: `assignments-phase2-detail.png`, `assignments-phase2-submissions.png`,
  `assignments-phase2-student-detail.png`, `assignments-phase2-grading.png`.

**Deviations / follow-ups**

- R currently returns to the list root (`view=lisofass1`). Preserving the A1 view, search, filter
  and pager page is a follow-up; the server does not expose the origin view to Velocity.
- The Sakai Grader component keeps its own “Return to List” link inside the component. The tool
  header supplies the H1 and R; the component is a shared boundary and is not restyled.
- The `Details` page still shows the “Settings for …” collapse control; Phase 3/4 can tidy its
  label and table semantics.
- Grading without the Sakai Grader (`withgrader` pref off) was not exercised locally; the same
  header block is used and the legacy template has no new directives beyond the header.

### Phase 3 — tables (shipped 2026-11-22)

**Shipped**

- Home/list table:
  - `.sakai-table sakai-table--hover sakai-table--stack`, `.sakai-table-wrap`,
    `caption.visually-hidden`, `thead`/`tbody`.
  - `#assignments-list` uses a fixed layout at wide so it no longer scrolls horizontally; the
    time-sheet variant has its own column widths.
  - Title is `__primary`; grade scale moves under the title as a badge; tags move under the title
    with the `.tag-header` hook preserved.
  - Open/Due merge into one **Dates** column; Last Modified user/date merge into one **Modified**
    column. Both headers keep their separate sort links.
  - One `…` row menu per row with Edit, Duplicate and Grade/View submissions; accessible names keep
    “Edit &lt;title&gt;”, “Duplicate &lt;title&gt;”, “Grade &lt;title&gt;”.
  - Bulk actions move to a hidden `#assignments-bulk-actions` `.sakai-actions` bar; it appears only
    when a row is selected, and `assignments.js` no longer overwrites button classes.
  - Empty list uses `.sakai-empty-state` with the same Add action.
- Trash: `.sakai-table` + stack, caption, primary title, `__select`, hidden
  `#trash-bulk-actions`, `.sakai-empty-state`, `si si-sort-*` instead of legacy sort GIFs.
- By Student: `.sakai-table` + caption + `__primary`; DataTables kept (no stack).
- Grade Report: `.sakai-table` + caption + `__primary`; keeps horizontal scroll for the wide
  report.
- Submission list: `.sakai-table`, `.sakai-table-wrap`, caption, `__primary`; keeps horizontal
  scroll and the student name as the row entry.
- All five toolbars now carry both `.sakai-table-toolbar` and the legacy
  `.sakai-table-toolBar` wrapper so the shared toolbar container applies while the shared macros
  still emit their existing child classes.
- Added `openOverflowMenu(Locator)` to `SakaiHelper`; updated assignment E2E classes to open the
  row menu before clicking Edit/Grade/View Submissions.

**Verification**

- Local smoke: list table classes, caption, `thead`/`tbody`, `__primary`, row `…`, bulk bar
  hidden/visible, 600 px stack, By Student, Grade Report, Trash empty state. No horizontal scroll
  at 1280 (`scrollWidth == clientWidth == 953`).
- Screenshots: `assignments-phase3-list-initial.png`, `assignments-phase3-list.png`,
  `assignments-phase3-list-compact.png`, `assignments-phase3-by-student.png`,
  `assignments-phase3-grade-report.png`, `assignments-phase3-trash.png`.

**Deviations / follow-ups**

- By Student is a DataTables surface; stacking it would fight the plugin, so it keeps the table
  with `.sakai-table` and a wide-table fallback.
- Grade Report (255 rows, many columns) and the submission list keep horizontal scroll inside
  `.table-responsive` / `.sakai-table-wrap`. They are dense admin/grade tables, not the home list.
- The submission list uses the student name as the row entry; it has no `…` because the only row
  action is “grade this submission”, already the row link.
- The scale sort link is gone with the Scale column; scale is now a badge under the title.

### Phase 4 — forms (shipped 2026-11-22)

**Shipped**

- Shared `#buttonBar`: `.sakai-actions` with Post primary, Preview/Save Draft secondary and
  Cancel ghost.
- Add/Edit assignment:
  - Top block is a real `.sakai-form-section` (“Assignment Details”) with `.sakai-form-field`,
    `.sakai-form-label.required`, `.sakai-form-control` and `.sakai-form-choice`.
  - Attachments is its own section with `.sakai-form-help` and a secondary attach action.
  - All remaining `form-group`/`checkbox`/`radio` wrappers were converted to
    `.sakai-form-field` / `.sakai-form-choice`; labels now use `.sakai-form-label`; inputs use
    `.sakai-form-control` / `.sakai-select`; banners use `.sakai-banner`.
  - Bootstrap grid column classes were removed from the add/edit form and its assign-to/grading
    sections; fields stack in the shared form layout.
  - Inline `.act` rows and extra-node action rows use `.sakai-actions` / `.sakai-btn`.
- Options: two `.sakai-form-section` blocks with `.sakai-form-choice-group` / `.sakai-form-choice`
  and `.sakai-actions` (Update primary, Cancel ghost).
- Reorder: `.sakai-form-help`, `.sakai-actions` (Save primary, Cancel ghost), Sakai buttons for
  undo.
- Bulk confirmation: flow H1, `.sakai-table--stack` summary, `.sakai-actions` confirm/cancel.
- Upload All: flow H1, `.sakai-form-section__intro`, banner primitives, `.sakai-form-field` file
  input with `.sakai-form-label.required`, `.sakai-actions` upload/download/cancel.
- Preview assignment and preview grade footers use `.sakai-actions`; grading footer uses
  `.sakai-actions` with Save primary, Save/Return secondary, Preview secondary and Cancel ghost.

**Verification**

- Local smoke: create an assignment from the form, verify the section/field/choice/footer contract,
  post it, edit it, cancel; Options sections/choices/footer; Reorder help/footer; Upload All
  file field/footer; bulk delete confirmation H1/table/footer.
- Screenshots: `assignments-phase4-create.png`, `assignments-phase4-options.png`,
  `assignments-phase4-reorder.png`, `assignments-phase4-upload.png`,
  `assignments-phase4-bulk.png`.

**Remaining for the forms follow-up (4B)**

- Grading form internals (grade/comment/rubric wrappers, legacy `.itemSummary` tables) still need a
  field-level pass; the footer is converted.
- Assign-to multi-select (`#selectedGroups`) is still a native `<select multiple>`; replace with a
  `.sakai-form-choice-group--scroll` control when the group picker can be preserved.
- `validationError`/`alertMessage` field errors should become `.sakai-form-error`.
- The 4 remaining `reqStar` markers and the few `col-sm-*/d-flex` utilities in conditional
  extra-node blocks should be removed in the same pass.
- Student submission/confirm/preview/review forms are Phase 5.

### Phase 5 — student flows and rest (shipped 2026-11-22)

**Shipped**

- Time sheet A2: `assignmentsTimesheetNav` renders `.sakai-segmented-control` with native buttons,
  `aria-pressed`, and the existing Assignment / Time sheet labels. `ASN.switchTimesheetTab` now
  toggles `is-active`/`aria-pressed` and the two content panels; the old current/ref chip hack is
  gone.
- Student submission:
  - H1 assignment title (flow header), status as a highlighted line, no duplicate title heading.
  - Heading order corrected: H2 sections instead of H3/H4 under the H1.
  - `.sakai-actions` with Confirm primary, Preview/Save Draft secondary and Cancel ghost; ids
    `#confirm`, `#preview`, `#save`, `#cancel` preserved.
  - Confirmation dialog uses `.sakai-actions` + `.sakai-banner--warn`; banners use `sakai-banner`.
- Confirm submission: H1, `.sakai-actions` with Submit primary and Edit ghost; heading order fixed.
- Submission confirmation/receipt: H1, success/warn/error banners, `.sakai-actions` with Back to
  list primary; submission ID no longer uses the red highlight class.
- Preview submission: H1 “Preview submission”, `.sakai-actions` with Proceed primary, Save Draft
  secondary, Edit ghost.
- Honor pledge: H1 “Honor pledge”, section title for the pledge, `.sakai-actions` with Agree
  primary and Back to list ghost.
- Group error: H1 “Assignment unavailable”, `.sakai-actions`, no inline colour style.
- Peer review: `.sakai-actions` with Submit primary, Save secondary, Cancel ghost.
- Student grade: H1/R already shipped; heading order corrected and time-sheet A2 converted.
- Print: `.sakai-assignments` hides header actions, tool/object nav, `.sakai-actions`, row actions
  and select/action cells in print. Banners and empty states use shared primitives.
- Empty states: list, By Student, Grade Report, Trash and the submission list use
  `.sakai-empty-state`.

**Verification**

- Local smoke: instructor creates an open assignment; student opens it, sees the H1/actions,
  submits text, confirms and posts; receipt shows the success banner and Back to list. Screenshots:
  `assignments-phase5-student-submission.png`, `assignments-phase5-student-receipt.png`.
- `mvn -P e2e -pl e2e-tests -DskipTests test-compile` passes.

**Remaining / follow-ups**

- The 4B form items above (grading internals, assign-to multi-select, validation errors, residual
  `reqStar`/utilities) are still open.
- The time-sheet A2 was not exercised with a real estimate assignment locally; the JS preserves the
  original `StudentAssignmentCurrent` / `StudentTimesheetCurrent` panel contract.
- Student grade with released feedback was not exercised end-to-end; it shares the H1/R and
  time-sheet macro.
- Attachment/toggle expand images and a few legacy `.itemSummary` tables remain in the student
  flows; they are candidates for a later rest pass.

## 12. Risks and unknowns

| Risk | Why | Mitigation |
|---|---|---|
| **1,600-line edit template** | Every field has IDs/JS hooks; a rewrite will break the form | Mechanical section/field wrappers; preserve every `name_*`, `id`, `eventSubmit_*`; diff and run `AssignmentTest` before/after |
| **JS navigate-away contract** | `#navBarOnClick` first submits the form (`ASN.submitForm`) to preserve state. Removing it is correct for navigation but changes “leave mid-form” behavior. | Remove A1 from flows; footer Cancel remains the only discard path; test that no data is posted by navigation |
| **Grader component** | `sakai-grader` and `#grader-save-buttons` have their own layout/contract | Do not restyle the component; only the surrounding header/R/A2/footer; run grader E2E |
| **DataTables** | `#assignmentsByStudent` uses a client-side DataTable; `--stack` can conflict with widths | Test sort/filter at 600/900/1280; fall back to `.sakai-table-wrap` scroll with documented exception |
| **Tag selector** | `sakai-tag-selector` + `#tag_selector` + tag search are critical list D controls | Keep IDs and `#btnSearchTags1`/`#btnSearchTagsClear`; test failed-request and literal-text cases |
| **Bulk JS** | `assignments.js` enables buttons via `ASN.checkEnableRemove` | Keep IDs; hide the bar until selection without changing the enable logic |
| **Timesheet JS** | `ASN.switchTimesheetTab` uses current/ref IDs | Keep IDs; convert classes to segmented control; test both tabs |
| **Upload/Download JS** | `ASN.invokeDownloadUrl`, `#uploadAllForm` target URL is set dynamically | Keep form/button IDs and action flow |
| **Print-only pages** | Additional notes export opens a print view | Add `.sakai-no-print`; verify print CSS |
| **Permissions** | Shared Lit component; already correct | Wrap with header only; do not fork it |
| **Trash classification** | Admin peer list vs admin utility | Kept as A1 per model §5.1; note if product wants P3 instead |
| **Student detail vs submission** | Title link target depends on `canSubmit`/status | A2/entry must use the same booleans; no new permissions |

Unknowns to confirm during implementation:

1. Does the product want `Trash` as A1 (model) or as an admin P3 utility? This design keeps A1.
2. Should `Preview` be an object action from the detail, or only part of the edit flow? This design
   keeps it in the edit/preview flow and does not add it to the detail because it depends on
   unsaved form/session state.
3. Should the assignment detail expose a “Submissions” A2 for instructors? This design says yes
   (existing URL, no new permission), because otherwise the detail remains a dead end.
4. Does `By Student` need a pager/empty state? It uses DataTables paging; keep it and add an empty
   state.

## 13. Key files and tests

Templates and fragments:

- `assignment/tool/src/webapp/vm/assignment/assignment_macros.vm` — nav macros, button bar, paginator
- `chef_assignments_list_assignments.vm` — home/list
- `chef_assignments_instructor_student_list_submissions.vm` — By Student
- `chef_assignments_instructor_report_submissions.vm` — Grade Report
- `chef_assignments_instructor_list_deleted_assignments.vm` — Trash
- `chef_assignments_instructor_view_assignment.vm` — instructor detail
- `chef_assignments_student_view_assignment.vm` — student detail
- `chef_assignments_instructor_list_submissions.vm` — submission list
- `chef_assignments_instructor_grading_submission.vm` / `_withgrader.vm` — grading
- `chef_assignments_instructor_new_edit_assignment.vm` — create/edit
- `chef_assignments_instructor_preview_assignment.vm` — preview
- `chef_assignments_instructor_reorder_assignment.vm` — reorder
- `chef_assignments_options.vm` — options
- `chef_assignments_instructor_bulk_operation.vm`, `chef_assignments_instructor_uploadAll.vm`
- `chef_assignments_student_view_submission.vm`, `_confirm_submission.vm`,
  `_preview_submission.vm`, `_view_grade.vm`, `_review_edit.vm`
- `instructor_new_edit/assignto_section.vm`, `grading_section.vm`
- `velocity/tool/src/templates/permissions.vm` — shared permissions host

Java/JS/SCSS/bundles:

- `AssignmentAction.java` — modes, permissions, template selection
- `assignment/tool/src/webapp/js/assignments.js` — list selection/bulk
- `assignment/tool/src/webapp/js/assignments-reorder.js` — reorderer
- `assignment/tool/src/webapp/js/instructorNewEdit.js` — form toggles
- `assignment/tool/src/webapp/js/studentViewSubmission.js` — student submission
- `library/src/skins/default/src/sass/modules/tool/assignments/_assignments.scss`
- `assignment/api/src/resources/assignment.properties`

E2E:

- `AssignmentTest` — create, rubric, reorder, tags, private note, external tool, deleted lesson
- `AssignmentBulkReleaseTest`
- `AssignmentDraftFeedbackReleaseTest`
- `AssignmentGroupLockTest`
- `AssignmentImportAnnouncementTest`
- `AssignmentKeepDropCategoryTest`
- `AssignmentLessonsDatesTest`
- `AssignmentTeachingAssistantTest`
- `AssignmentUploadAllTest`

Existing tests that use `.navIntraTool` and must be updated in phase 1:
`AssignmentTest`, `AssignmentGroupLockTest`, `AssignmentImportAnnouncementTest`,
`AssignmentKeepDropCategoryTest`, `AssignmentTeachingAssistantTest`.

## 14. Screenshots

- [`assignments-instructor-list.png`](../screenshots/assignments-instructor-list.png)
- [`assignments-instructor-list-compact.png`](../screenshots/assignments-instructor-list-compact.png)
- [`assignments-instructor-list-compact-open.png`](../screenshots/assignments-instructor-list-compact-open.png)
- [`assignments-instructor-list-medium.png`](../screenshots/assignments-instructor-list-medium.png)
- [`assignments-instructor-assignments-by-student.png`](../screenshots/assignments-instructor-assignments-by-student.png)
- [`assignments-instructor-student-view.png`](../screenshots/assignments-instructor-student-view.png)
- [`assignments-instructor-assignment-detail.png`](../screenshots/assignments-instructor-assignment-detail.png)
- [`assignments-instructor-edit.png`](../screenshots/assignments-instructor-edit.png) (create form; edit shares the template)
- [`assignments-instructor-edit-compact.png`](../screenshots/assignments-instructor-edit-compact.png)
- [`assignments-instructor-preview.png`](../screenshots/assignments-instructor-preview.png)
- [`assignments-instructor-reorder.png`](../screenshots/assignments-instructor-reorder.png)
- [`assignments-instructor-grade-report.png`](../screenshots/assignments-instructor-grade-report.png)
- [`assignments-instructor-permissions.png`](../screenshots/assignments-instructor-permissions.png)
- [`assignments-instructor-trash.png`](../screenshots/assignments-instructor-trash.png)
- [`assignments-student-list.png`](../screenshots/assignments-student-list.png)
- [`assignments-student-list-compact.png`](../screenshots/assignments-student-list-compact.png)
- [`assignments-student-submission.png`](../screenshots/assignments-student-submission.png)
- Phase 1: [`assignments-phase1-list.png`](../screenshots/assignments-phase1-list.png),
  [`assignments-phase1-list-compact.png`](../screenshots/assignments-phase1-list-compact.png),
  [`assignments-phase1-flow.png`](../screenshots/assignments-phase1-flow.png),
  [`assignments-phase1-permissions.png`](../screenshots/assignments-phase1-permissions.png),
  [`assignments-phase1-student.png`](../screenshots/assignments-phase1-student.png),
  [`assignments-phase1-submissions.png`](../screenshots/assignments-phase1-submissions.png)
- Phase 2: [`assignments-phase2-detail.png`](../screenshots/assignments-phase2-detail.png),
  [`assignments-phase2-submissions.png`](../screenshots/assignments-phase2-submissions.png),
  [`assignments-phase2-student-detail.png`](../screenshots/assignments-phase2-student-detail.png),
  [`assignments-phase2-grading.png`](../screenshots/assignments-phase2-grading.png)
- Phase 3: [`assignments-phase3-list-initial.png`](../screenshots/assignments-phase3-list-initial.png),
  [`assignments-phase3-list.png`](../screenshots/assignments-phase3-list.png),
  [`assignments-phase3-list-compact.png`](../screenshots/assignments-phase3-list-compact.png),
  [`assignments-phase3-by-student.png`](../screenshots/assignments-phase3-by-student.png),
  [`assignments-phase3-grade-report.png`](../screenshots/assignments-phase3-grade-report.png),
  [`assignments-phase3-trash.png`](../screenshots/assignments-phase3-trash.png)
- Phase 4: [`assignments-phase4-create.png`](../screenshots/assignments-phase4-create.png),
  [`assignments-phase4-options.png`](../screenshots/assignments-phase4-options.png),
  [`assignments-phase4-reorder.png`](../screenshots/assignments-phase4-reorder.png),
  [`assignments-phase4-upload.png`](../screenshots/assignments-phase4-upload.png),
  [`assignments-phase4-bulk.png`](../screenshots/assignments-phase4-bulk.png)
- Phase 5: [`assignments-phase5-student-submission.png`](../screenshots/assignments-phase5-student-submission.png),
  [`assignments-phase5-student-receipt.png`](../screenshots/assignments-phase5-student-receipt.png)

## 15. Approval

**Approved 2026-11-22.** Phases 1–5 were executed in order. Phase 4 is split: 4A (form shells,
footers, small forms, field wrappers) shipped; 4B (grading internals, assign-to multi-select,
validation errors, residual `reqStar`/utilities) remains open and is listed in the Phase 4 log.
