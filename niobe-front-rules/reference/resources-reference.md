# Resources (`sakai.resources`) — Niobe reference

Modules/engines: `content/content-tool` (Velocity/CHEF) · Status: **Phases 1–5 shipped**
Prompt: [`tool-navigation-refactor-prompt.md`](../tool-navigation-refactor-prompt.md) · Model: [`navigation-model.md`](../navigation-model.md)
Chrome: [`library/docs/sakai-ui-chrome.md`](../../library/docs/sakai-ui-chrome.md) · Roadmap: [`sakai-ui-tool-migration.md`](../sakai-ui-tool-migration.md)

This document covers the **Resources** tool only (`sakai.resources`, bundle prefix `content`/`types`).
The `sakai.filepicker` ("Choose File") tool and the `sakai.resource.type.helper` placement live in
the same webapp and share two templates; they are **adjacent surfaces**, listed in §1.1 and left
behaviourally untouched.

---

# Phase 0 — Discovery

## 1.1 Module / engine matrix

| Module | Engine | Entry point | Templates | JS | Tests |
|---|---|---|---|---|---|
| `content/content-tool/tool` | Velocity + CHEF (`VelocityPortlet`, `JetspeedRunData`) | `ResourcesAction.java` (modes, `doX`), `ResourcesHelperAction.java` (form posts: `doCreateFolders`, `doUpload`, `doContinue`, `doAddUrls`, `doReplace`) | `vm/content/*.vm`, `vm/resources/*.vm`, `vm/macros/content_macros.vm` | `js/content.js`, `js/resources-reorder.js` | `ResourcesQuotaTest`, `ResourcesReorderTest`, `ResourcesZipImportTest` |
| `content/content-types` | Java service (resource type registry) | `FolderType`, `FileUploadType` (incl. ZIP expand), `UrlResourceType`, `TextDocumentType`, `HtmlDocumentType`, `MakeSitePageAction` | — | — | content-types tests |
| `content/content-api` / `content/content-impl` | Kernel service | `ContentHostingService`, `ContentTypeImageService`, `ContentTypeRegistryService` | — | — | — |
| `content/content-bundles` | Resource bundles | `content.properties` (UI chrome), `types.properties` (action/type labels), `helper.properties` | — | — | — |
| `library` (default skin) | SCSS | `modules/tool/resources/_resources.scss`, `modules/tool/_menu.scss` (`navIntraTool` chips) | — | — | visual only |
| `webcomponents/.../sakai-permissions` | Lit | `<sakai-permissions tool="content">` | — | — | shared component |
| `webcomponents/.../sakai-reorderer` | Lit | `<sakai-reorderer id="resources-reorderer">` | — | `resources-reorder.js` | shared component |
| `e2e-tests` | Playwright Java | — | — | — | `ResourcesNavigationTest`, `ResourcesQuotaTest`, `ResourcesReorderTest`, `ResourcesZipImportTest`, `ResourcesWebdavTest` |

Tool registrations in the same webapp: `sakai.resources` (in scope), `sakai.resource.type.helper`
(the helper placement that renders create/edit forms — in scope for behaviour), `sakai.filepicker`
(out of scope).

**Engines:** one — Velocity. There is no JSF/Wicket/Thymeleaf surface to co-ordinate. The risk is
therefore not engine fragmentation but **template sprawl** (42 templates) and the shared
`#contentMenu` macro that 25 of them call.

## 1.2 Surface inventory

| Surface | Template(s) | Reached by | H1 today |
|---|---|---|---|
| List / home (site or drop box) | `sakai_resources_list.vm` | tool home | `list.site` ("Site Resources") |
| Trash / restore | `sakai_resources_restore.vm` | nav `doViewTrash` | `restore.title` ("Restoring items") |
| File detail ("View Details") | `chef_resources_more.vm` | row action `…:access` (VIEW_METADATA) | **none** (`h3` "Properties") |
| Reorder | `chef_resources_reorder.vm` | row action `folder:reorder` (only when folder has >1 member) | `sort.title` ("Reorder") |
| Permissions | `permissions.vm` + `<sakai-permissions>` | nav `doPermissions`, row action `folder:revise_permissions` | `permissionsLabel` |
| Options (resource types) | `sakai_resources_options.vm` | nav `doOptions` (only when `$showOptions`) | **none** (`h4`) |
| Quota | `resources/sakai_quota.vm` | nav `doShowQuota` | `quota.quota` ("Quota") |
| Transfer Files (WebDAV) | `chef_resources_webdav.vm` | nav `doShow_webdav` | `dav.webdav` ("Transfer Files") |
| Delete confirmation | `chef_resources_deleteConfirm.vm` → `sakai_resources_deleteFinish.vm` | row/bulk `…:delete` | **none** (`h3`) |
| Show / Hide confirmation | `sakai_resources_showFinish.vm`, `sakai_resources_hideFinish.vm` | bulk Show/Hide | **none** (`h3`) |
| ZIP download confirmation | `sakai_resources_zipDownloadFinish.vm` | bulk `zipdownload` | **none** |
| Make site page | `sakai_make_site_page.vm` | row action `…:make_site_page` | **none** (`h3`) |
| Create folders | `resources/sakai_create_folders.vm` | add action `folder:create` | **none** (`h3`) |
| Upload files | `resources/sakai_create_uploads.vm` (Dropzone) / `sakai_create_upload.vm` | add action `fileUpload:create` | **none** (`h3`) |
| Create text / HTML / URL | `sakai_create_text.vm`, `sakai_create_html.vm`, `sakai_create_url.vm`, `sakai_create_urls.vm` | add actions | **none** (`h3`) |
| Properties / name + access | `resources/sakai_properties.vm`, `content/sakai_resources_properties.vm` | step 2 of every create; `REVISE_METADATA` | **none** (`h3`) |
| Edit content (text/HTML/URL) | `sakai_revise_text.vm`, `sakai_revise_html.vm`, `sakai_revise_url.vm` | row action `…:revise` | **none** (`h3`) |
| Upload new version | `sakai_replace_file.vm` | row action `REPLACE_CONTENT` | **none** (`h3`) |
| Drop Box variants | `sakai_dropbox_options.vm`, `sakai_dropbox_multiple_folders_upload.vm` | drop-box nav | `$title` / `h1` |
| Error page | `sakai_error_page.vm` | failure paths | — |
| Hierarchy view (legacy) | `sakai_resources_columns.vm` | **unreachable** — `buildSelectContext()` has no caller | — |

`#contentMenu($current)` (`vm/macros/content_macros.vm`) is the single navigation source and is called
by **25 template files** under `vm/content` + `vm/resources`. `chef_resources_more.vm` and
`sakai_make_site_page.vm` are the exceptions: they render **no tool navigation at all**.

## 1.3 Navigation and action inventory

Roles are the **current** behaviour, classified by what the click does.

| Label (bundle key) | Source | Destination / action | Role now | Zone now | State | Permission |
|---|---|---|---|---|---|---|
| Site Resources (`list.site`) | `content_macros.vm` | `doCancel` (home) | home chip / current | top row | `current` span or link | everyone |
| List of Drop Boxes (`list.site.dropbox`) | idem | home | home chip | top row | current/link | drop-box mode |
| Transfer Files (`dav.webdav`) | idem | `doShow_webdav` | peer destination | top row | link, `d-none d-sm-inline-block` | `resources.show_webdav.link` |
| Options (`list.options`) | idem | `doOptions` | settings | top row | link | `$showOptions` (content statuses + maintain + not drop box) |
| Upload files to multiple Drop Box folders (`multiple.file.upload`) | idem | `doDropboxMultipleFoldersUpload` | flow | top row | link | drop-box maintainer |
| Options (`list.options`, drop box) | idem | `doDropboxOptions` | settings | top row | link | drop-box maintainer |
| Check Quota (`list.quota`) | idem | `doShowQuota` | info utility | top row | link | `$showQuota` (`!isSpecialSite && (dropboxMode || allowUpdateSite)`) |
| Trash (`trash`) | idem | `doViewTrash` | peer destination | top row | link | `canDeleteResource()` |
| Permissions (`list.sPerm`) | idem | `doPermissions&collectionId=<root>` | settings | top row | link | `$showPermissions` (`allowUpdateSite`) |
| Jump to Resource (`list.jumptoresource`) | idem | `doNavigate` POST form | search | **inside nav** | text field + submit | `$showJumpToResourceForm` (special site only) |
| Add: Upload Files / Create Folders / Create Text Document / Create HTML Page / Add Web Links (URLs) / New File Upload | `$item.addActions` (`ListItem`) | `doDispatchAction` + `<type>:create` | **P0-S** | **row menu of a table row** | menu items | per-folder `content.new` |
| Actions: Edit Details, Copy, Compress to ZIP Archive, Move, Remove, Edit Folder Permissions, Reorder, Make Site Page, View Details, Duplicate, Upload New Version, Edit Content, Expand ZIP Archive | `$item.otherActions` | `doDispatchAction` + `<type>:<action>` | **object actions** | row menu | menu items | per-item permissions |
| Paste (`paste.here`) | `$item.pasteActions` | `doDispatchAction` + paste | mode action | inline link in `actions1` cell | visible only in copy/move mode | destination permission |
| Move / Copy / Move to Trash / Show / Hide (bulk) | `$listActions`, `canShowHide` | `doMultiItemDispatch` | **P0-B** | button strip above table | always visible, `disabled` | per-item; enabled by `adjustCount` |
| Download Zip | `canZipDownload` | `doMultiItemDispatch` | **P0-B** | same strip | `disabled` | `content.zip.download.*` configured |
| Expand/collapse all | list template | `doExpandall` / `doUnexpandall` | D | table head | link | — |
| Select all | list template | `toggleSelectAll()` | D | table head | checkbox, disabled when 0 rows | — |
| Sort by Title/Created/Modified/Size | list template | `doSort` | D | table head | links | — |
| Browse folders (`list.nav.button.title` = "All site files") | list template | jstree `doNavigate` | folder navigation | breadcrumb dropdown | dropdown panel | read |
| Search inside the folder browser (`list.nav.search`) | list template | jstree search | D (scoped) | inside browser panel | text input | — |
| Display Columns (`list.cols.columns`) | list template | `content.js` + `direct/userPrefs` | D | above table, right | dropdown, `d-none d-sm-block` | — |
| Show other sites / copy from other sites | list template | `doShowOtherSites` | scope + copy | inside the table as a `<tr><th colspan>` heading | link | `canReviseAny` + config |
| Back / Cancel | flows | `doCancel`, `eventSubmit_doCancel` | mixed | `p.act` footer | primary or secondary depending on template | — |

## 1.4 Current tree

```text
Resources (L1, Velocity)
├─ Home: "Site Resources"  (H1 = constant tool name, every folder level)
│  ├─ A1-ish top row: Site Resources | Transfer Files | Options | Upload to Drop Boxes | Drop Box Options | Check Quota | Trash | Permissions
│  ├─ Jump to Resource            D  (inside the nav <ul>, special site only)
│  ├─ Add …                        P0-S  → hidden in each row's "Actions" menu
│  ├─ Reorder / Permissions        P3    → hidden in the folder row's "Actions" menu
│  ├─ Bulk Move/Copy/Remove/Show/Hide/Zip  P0-B → 5–6 disabled buttons above the table
│  ├─ Browse folders + breadcrumb  D     → jstree dropdown
│  ├─ Display Columns              D     → dropdown, hidden < 576px
│  ├─ Table: expand | select | Title | (paste) | Actions | Access | Created | Modified | Size
│  ├─ Root row always rendered (folder you are already in)
│  └─ Empty folder                   → table header only, no message, no action
├─ Trash (A1-ish)                 → Restore/Remove/Cancel inputs above the table, empty banner
├─ Transfer Files (top-row peer)  → H1, paragraph, primary "Back" button
├─ Check Quota (top-row peer)     → H1, instruction, primary "Back" button
├─ Options (top-row peer)         → h4, "Update"/"Cancel", no H1
├─ Permissions (top-row peer)     → H1 + <sakai-permissions> with its own Save/Cancel/Undo
├─ Reorder (folder row action)    → H1, instruction, undo links, list, Save/Cancel at the very bottom
├─ L2 File detail ("View Details")→ h3 "Properties", breadcrumb h3, itemSummary table, footer Cancel, NO nav
├─ Flows (create*/revise*/replace/properties/make-site-page)
│  └─ h3 task title + breadcrumb, heavy inline property block, p.act footer (Continue/Cancel)
├─ Confirmations (delete/show/hide/zip)
│  └─ h3, "sure?" banner, legacy table.listHier, p.act footer
├─ Copy/Move mode (M)
│  └─ no banner, no exit; only folder rows gain "paste here" + row class
└─ Drop Box mode (My Workspace)
   └─ same list with drop-box labels + two extra top-row entries
```

## 1.5 Browser findings

Verified with Playwright against `http://127.0.0.1:8080` (instructor + student, 1280×900 and 420×900).
Screenshots: [`../screenshots/resources/`](../screenshots/resources/).

- `01-home-empty.png` — nav is a row of chip buttons **above** the H1. H1 repeats the tool name;
  the current folder appears only in the breadcrumb. No primary action anywhere in the header.
- `02-root-actions-menu.png` — the only way to add anything is the row menu, which opens with
  `Add` (5 items) then `Actions` (7 items) in one 12-item list.
- `04-home-compact.png` — **`Transfereix múltiples fitxers` (Transfer Files) and `Display Columns`
  disappear** at 420px (`d-none d-sm-*`) with no overflow. Bulk buttons wrap onto three lines. The
  table drops to title + a 24px icon-only action button, and the root row is unlabelled.
- `03-home-with-folders.png` — five columns plus the expand column; each row carries a filled blue
  `Actions` button, which is the heaviest element on the page. The root folder row is listed as a
  normal row.
- `05-subfolder-actions-menu.png` — identical 12-item menu for a folder; `Reorder` only appears when
  the folder has more than one member (registry rule, not a UI rule).
- `06-reorder.png` — good bones (`sakai-reorderer`, drag + keyboard, undo) but no R, no item count,
  and Save/Cancel sit below the fold.
- `07-quota.png` — "Quota" H1 duplicates the active chip; `Back` is a **primary** button.
- `08-trash.png` — H1 is `Restoring items:` (with a trailing colon); Restore/Remove/Cancel float
  above an empty-state banner; no back link.
- `09-permissions.png` — the web component is already Niobe; the page text renders
  `...a la carpetaResources Discovery` (**missing space**), and the nav chip is still above the H1.
- `10-webdav.png` — 212 KB full-page screenshot for three sentences, `Back` as primary.
- `11-options.png` — no H1 at all (`h4`), content-type checkboxes in a flat list.
- `12-student-home.png` — student sees `Site Resources | Transfer Files` chips, a **working but
  empty `Actions` dropdown on the root row**, and a centred `Display Columns` control (the layout
  depends on the bulk strip that students do not get).
- Keyboard: `aria-current` is absent (current views are `<span class="current">`); the row menu is a
  real Bootstrap dropdown (good), but the `Actions` button repeats its own name: at ≥768 px it
  exposes both the `sr-only` "<item> Actions" span and the visible "Actions" span, so the accessible
  name is "Alpha 625092 Actions Actions". Below 768 px only the `sr-only` span is rendered and the
  name is correct.
- `prefers-reduced-motion`: no tool animation; the only motion is Bootstrap's dropdown fade.

**Primary task click count (instructor, create a folder):** open row menu (1) → click Create Folders
(2) → type name (3) → click Create Folders Now (4). On a 420px screen the row menu button is
icon-only and the menu is the only entry point.

## 1.6 Diagnosis

### Navigation (navigation-model §3)

| ID | Evidence in Resources |
|---|---|
| **F1 flat soup** | One `<ul>` holds home, a protocol-help page, settings, an info page, a recycle bin and folder permissions; all render as identical chips. |
| **F2 menu on flows** | `#contentMenu` is emitted by 25 templates, including every create/revise/replace form and every confirmation, so the full tool menu sits above a form. |
| **F3 current chip** | The current item is `<span class="current">`, not `aria-current`; it is styled identically to the actionable chips. |
| **F4 no L1/L2 split** | The folder you are in is a table row, and folder permissions/reorder are row actions, while the same permissions page is also a tool-level chip. |
| **F5 nested tool** | Not present today (permissions is a web component). No new nested tool is proposed. |
| **F6 flow as peer** | Reorder, Options, Quota, WebDAV and every create form are reachable from the same row as the list. |
| **F7 search in nav** | `Jump to Resource` (a `POST` search form) is a `<li>` inside `navIntraTool actionToolBar`. |
| **F8 bulk in header** | Bulk Move/Copy/Remove/Show/Hide/Zip are a button strip above the table, always rendered, only `disabled`. |
| **F9 label drift** | "Site Resources" vs "Resources" vs "All site files"; "Transfer Files" vs "multiple file transfer"; "Restoring items" for Trash; "Properties" for a details page. |
| **F13 title ownership** | H1 is the constant tool name; file detail, options, confirmations and every form have **no H1** (h3/h4 only). |
| **F14 permission states** | Items are *hidden* (Options, Permissions, Trash, Jump) while bulk buttons are *disabled*; no explanation of why. Students get an empty `Actions` menu. |
| **F15 return as action** | Quota/WebDAV use a **primary** `Back` button; Trash uses `Cancel` as a peer of Restore/Remove; flows repeat `Cancel` in the footer *and* the whole tool nav above. |
| **F12/F16 zones** | Primary create action is in the row menu; bulk actions are in the page header area; utilities are in the tool nav — the exact inverse of the model. |
| **M violation** | Copy/Move mode changes row classes and adds "paste here" links but has no banner, no mode name, and no exit control. |

### Tables

- `table.table-striped.table-hover.resourcesList` with a redundant `expansion` column (expand/collapse
  is in the folder icon), an empty `actions1` column used only for paste links, and a constant
  `actions2` column holding a **filled primary** `Actions` button per row.
- Two `<input type=hidden>` per row (`itemHidden`, `itemCanRevise`) drive Show/Hide enablement from
  `content.js` (`adjustShowHideCount` reads `input[1]`/`input[2]` by **index**).
- No `__primary` cell, no `data-label`, no `aria-sort` (sort state is an `.si-chevron` inside the link).
- Sort is a `POST` (`doSort`) triggered from `<a href="#">`, not a button, and has no `aria-sort`.
- There is **no pager and no empty state** for the folder list; paging exists only in the "Other
  sites" section.
- Column visibility persists per user through `direct/userPrefs` (`content.js`), keyed off
  `#userId` + `#columnTog` + `#<key>Col`.

### Forms

- Every form uses `h3`/`h4` (no H1), `p.instruction`, `p.act` with `<input type=button>` and an
  inline `onclick` that rewrites `form.action`.
- `sakai_properties.vm` is a 600+ line block with `form-group`, `reqStar`, `<fieldset>`, radio
  groups for Hidden/Release/Retract, and a date picker built from hidden fields
  (`release_year/day/month/hour/minute/ampm`).
- Access control is a table of roles with checkboxes (`access_roles_0`, `table#groupTable_0`), not
  `.sakai-form-choice-group`.
- Required/error state is `p.shorttext.validation`, `reqStar`, `#resourceAlert`, not
  `.sakai-form-error`.
- Footer weights: `Continue` and `Cancel` are both default `<input>` buttons; `Create Folders Now`
  is `class="active"` and disabled until the name is typed.
- Every form still renders the full `#contentMenu` at the top.

### Responsive

- Viewport media classes (`d-none d-sm-inline-block`, `d-none d-sm-block`, `d-none d-md-table-cell`,
  `col-lg-* / col-md-* / col-sm-* / col-xs-*`, `float-end`, `container-fluid`, `row`) inside the tool.
- Two controls are **removed** (not moved) below 576 px: Transfer Files and Display Columns.
- Bulk strip wraps to three lines; the column picker's position depends on the bulk strip's presence
  (student layout centres it).
- No container queries; no priority tiers; no `…`.

### Accessibility

- No `aria-current` on the current view; `<span class="current">` only.
- Icon-only expand/collapse anchors have `sr-only` text (good); the `Actions` button duplicates its
  accessible name at ≥768 px (`sr-only` "<item> Actions" + visible "Actions").
- Sort links are `<a href="#">` with title-only descriptions; no `aria-sort` on `<th>`.
- A table `summary` attribute is used (obsolete).
- `input type=button` controls carry `alt` attributes (invalid on input) in the restore view.
- Focus is visible (skin default) but the chip row gives no selected state to the keyboard user.

### i18n / content

- `list.nav.button.title` = "All site files" while the folder is a site folder; `restore.title` =
  "Restoring items" is a verb phrase used as a page title; `more.view` = "Properties" names the
  format, not the object.
- Missing space in `permissions.vm` (`$folderLabel` directly followed by `$folderName`).
- Labels are consistent enough to migrate without new keys; new strings are limited to: mode banner
  (copy/move), empty state, item count, "Folder permissions", "Back to …".

### Print

- Only `chef_resources_reorder.vm` uses a print class (`noPrint` on the undo row). The nav, bulk
  strip, row menus and the table toolbar print.

## 1.7 Risks and unknowns

| Risk / unknown | Impact | Plan |
|---|---|---|
| **Helper placement URL** — in this build `#toolLink("ResourcesAction" …)` yields `<toolUrl>/sakai.resource.type.helper.helper`; `#contentMenu`'s inline script strips that suffix. Any new nav macro must reproduce the URL construction. | Broken nav/actions if dropped. | Keep one shared macro that emits the same URL + the same suffix strip; verify every `sakai_action` link in Playwright. |
| **E2E selectors are locale- and label-based** (`button[title='Actions']`, `MENUITEM "Create Folders"`, `.page-header h1`, `.instruction`, `#resources-reorderer`, `#reorder-list`, `#save`, `input[name^='quota']`). | Refactor breaks 3 tests. | Add stable `data-*` hooks (`data-sakai-row-actions`, `data-sakai-add`) and update the tests in the same commit; keep every id/`name` used by `content.js`, `resources-reorder.js` and validation. |
| **Drop Box mode can't be verified here** — this instance has no Resources tool in My Workspace, and `dropboxMode` changes labels and nav. | Unverified surface. | Implement the same patterns and mark verification blocked; add a focused E2E only if a drop-box site can be configured. |
| **Copy/Move mode has no exit** — making it explicit adds UI (mode banner + cancel) that did not exist. | Behaviour-adjacent change. | Add only presentation + a `doCancel` exit that already exists; no state-machine change. Flag in PR. |
| **Column preferences** are persisted by `content.js` against `direct/userPrefs`. | Losing ids silently resets user prefs. | Keep `#userId`, `#columnTog`, `#<key>Col`, `#saveCols`; only restyle. |
| **Sort is a POST** and column header links submit `#showForm`. | Cannot convert to GET without a behaviour change. | Keep POST; render as `<button type=submit>` inside `.sakai-table__sort`. |
| **`sakai_permissions` component** renders its own action footer. | Double footer if the page adds `.sakai-actions`. | Page provides only H1 + context + R; component keeps Save/Cancel. |
| **Upload flow** is Dropzone (`#file-uploader`, `.dz-hidden-input`) plus a second form. | Easy to break drag-and-drop. | Keep the form ids and `#file-uploader`; restyle only. |
| **`sakai_resources_columns.vm`** is unreachable dead code (`buildSelectContext` has no caller). | Removing it is safe but is a cleanup, not a refactor. | Leave in phase 1–4; delete in the "rest" phase only after a grep confirms no caller, and note it in the PR. |
| **Locale of the dev instance is Catalan** (`Locale.getDefault()`), so screenshots are Catalan. | Visual evidence is not English. | Reference uses English bundle labels; screenshots kept as-is and labelled. |

---

# Phase 1 — Target design (proposal)

## 2.1 Target tree

```text
Resources
├─ A1  Resources (home — "current folder contents")
│      ├─ P0-S  Add  [split: Upload Files | Create Folders | Create Text Document |
│      │               Create HTML Page | Add Web Links (URLs) | New File Upload]
│      ├─ P2    Reorder              (current folder has > 1 member)
│      ├─ P3 …  Transfer Files (WebDAV)
│      │        Check Quota
│      │        Options               (when $showOptions)
│      │        Folder permissions     (current folder; when $showPermissions)
│      ├─ D     Folder path + browser · Display columns · Sort · Select all · Other sites
│      │        Jump to Resource        (special site only)
│      ├─ table  one row per item, one `…` row menu, `--stack` below medium
│      └─ empty  same P0-S + "Upload files"
├─ A1  Trash                          (only when canDeleteResource)
│      ├─ P0-B  Restore selected                       (selection bar)
│      └─ P4    Remove selected                        (selection bar, danger)
├─ L2  File detail ("View Details")
│      ├─ R     ← Back to <folder>
│      ├─ H1    <file name>
│      ├─ P0-O  Edit Details
│      ├─ P3 …  Upload new version · Make site page · Download
│      └─ P4 …  Remove
├─ L3  Flows (no A1, no P0-S)
│      ├─ Create folders / Upload files / Create text / HTML / URL
│      ├─ Edit details (properties)   · Edit content · Upload new version
│      ├─ Reorder
│      ├─ Delete / Show / Hide / ZIP download confirmations
│      ├─ Make site page
│      └─ Options (settings)
├─ L3  Info pages: Transfer Files, Check Quota
│      └─ H1 + quiet R "Back to Resources"  (no primary Back button)
└─ L3  Permissions (settings surface)
       └─ H1 + folder context + R; <sakai-permissions> owns Save/Cancel/Undo

M  Copy / Move mode  → banner "Copying 3 items — choose a destination folder" + "Cancel"; P0-B "Paste here" for the open folder
D  ("Other sites")   → a disclosure inside the list toolbar, same table
```

**Only two A1 peers** (Resources, Trash). That fits the `≤5` hypothesis and keeps every utility in
`…`.

## 2.2 Surface contracts

| Surface | Header | Navigation | Actions | Data | Exit |
|---|---|---|---|---|---|
| Resources (list) | H1 "Resources", folder path + browser below | `.sakai-tool-nav` (Resources current, Trash) | P0-S Add split; P2 Reorder; P3 in `…` | `.sakai-table-toolbar` (columns, other sites, jump), `.sakai-table`, row `…`, selection bar, empty state | Portal |
| Trash | H1 "Trash", subtitle "Items are removed automatically after N days" | same A1 | P0-B Restore / P4 Remove in selection bar; no action before selection | `.sakai-table` (name, removed by, removed on), empty state | A1 switch |
| File detail | R "Back to <folder>", H1 file name, meta line (type · size · modified) | none (A2 not needed: one view) | P0-O "Edit Details"; `…` Upload new version / Make site page / Download / Remove | `.sakai-form-section`-style description list + metadata | R |
| Flow | H1 task name, optional R for long flows | none | `.sakai-actions`: P0-F primary, alternatives secondary, Cancel ghost | `.sakai-form-section` / `.sakai-form-field` | footer Cancel |
| Info (WebDAV, Quota) | H1 name, quiet R "Back to Resources" | none | none (Quota has none; WebDAV has none) | prose + value display | R |
| Permissions | H1 "Permissions", folder context line, R | none | component-owned | `<sakai-permissions>` | R |

## 2.3 Mapping — current → target

| Current item | Now | Target | Change |
|---|---|---|---|
| Site Resources chip | top-row chip | A1 "Resources" home | moved |
| Trash chip | top-row chip | A1 "Trash" | moved, promoted to peer |
| Transfer Files | top-row chip | P3 `…` → L3 info page | demoted |
| Check Quota | top-row chip | P3 `…` → L3 info page | demoted |
| Options | top-row chip | P3 `…` → settings flow | demoted |
| Permissions | top-row chip | P3 `…` (current folder) | demoted, kept as folder row action too |
| Jump to Resource | form inside nav | D in the list toolbar (special site only) | moved to toolbar |
| Add actions (5–6) | row menu | P0-S split button + empty state | promoted |
| Edit Details / Copy / Move / Remove / Reorder / Folder permissions / Compress / Make site page / View Details / Duplicate / Upload new version / Edit content / Expand ZIP | row menu | row `…` menu (unchanged set), folder reorder → P2 | kept, regrouped |
| Bulk Move/Copy/Remove/Show/Hide/Zip | always-visible disabled strip | selection bar (P0-B), appears with selection | moved |
| Root folder row | table row | removed (you are in it) | removed |
| Expand column | separate column | chevron in `__primary` cell | merged |
| Paste link column | `actions1` | "Paste here" in selection/mode bar + row `…` | merged |
| Display Columns | above table, hidden < 576 | `…`/toolbar, available at every tier | kept, responsive |
| Sort | `<a href="#">` | `.sakai-table__sort` `<button>` + `aria-sort` | restyled |
| Empty folder | nothing | empty state with P0-S | added |
| Copy/Move mode | invisible | M banner + Cancel + P0-B Paste | made explicit |
| File detail | `h3` + no nav | L2 header + R + P0-O | promoted |
| Options view | `h4` | H1 + form sections | promoted |
| Confirmations | `h3` no H1 | flow H1 naming the count/objects | promoted |
| `#contentMenu` | 25 templates | removed; A1 macro only on the two list surfaces | removed |
| `.navIntraTool` | 2 emit sites (macro + restore) | none | removed |

## 2.4 Zones and priorities

| Zone | Contents |
|---|---|
| Page header | H1; folder path/browser; P0-S Add; P2 Reorder; `…` (P3) |
| List toolbar | Display columns, Other sites disclosure, Jump (special site), selection summary |
| Table head | select-all, sortable headers with `aria-sort` |
| Table row | data + one `…` menu (`Add` is **not** in the row menu) |
| Selection bar | "N selected" + Move/Copy/Remove/Show/Hide/Download Zip |
| Empty state | icon, one sentence, Add split + "Upload files" |
| Object header | R, H1, meta, P0-O, `…` |
| Action footer | P0-F + Cancel (ghost) |

Priority caps: P1 unused, **P2 max 1** (Reorder), the rest P3/P4. `…` is rendered whenever at least
one P3/P4 exists (always for instructors; hidden for students when empty).

## 2.5 Responsive plan

Container queries on `.sakai-tool-body` (`@container sakai-tool`), no viewport queries in the tool.

| Tier | Header | Table | Toolbar |
|---|---|---|---|
| Compact `< 36rem` | R + P0-S; `…` holds Reorder, Transfer Files, Quota, Options, Permissions | `--stack` with `data-label`; row `…` visible; name + meta + badges in `__primary` | columns control moves into `…`-equivalent toolbar overflow (never `display:none`) |
| Medium `36–48rem` | + P2 Reorder | `--stack` or 4 columns | columns + other sites inline |
| Wide `>= 48rem` | full header | full 7 columns | full toolbar |

No control may be removed at any tier. The add split button becomes an icon+label at compact and
keeps its chevron.

## 2.6 Tables

- `table.sakai-table.sakai-table--hover.sakai-table--stack`, `caption.visually-hidden`.
- Columns: `__select`, `__primary` (icon + name + description popover + badges: hidden, locked,
  secured, copyright), `__nowrap` Access, Created By, Modified, Size, `__actions`.
- `aria-sort="ascending|descending|none"` on sortable `<th>`; header control is a `<button>` that
  submits `doSort` (behaviour preserved).
- One `.sakai-overflow-menu` per row inside `td.sakai-table__actions`; keep `data-sakai-row-actions`
  and the localized `Actions` accessible name plus the object name.
- Selection: `.sakai-table__select` checkboxes keep `name="selectedMembers"`; the selection bar
  replaces the disabled strip and keeps `#move-button`, `#copy-button`, `#delete-button`,
  `#show-button`, `#hide-button`, `#zipdownload-button` ids for `content.js` + E2E.
- Keep the two hidden per-row inputs (`itemHidden`, `itemCanRevise`) **or** replace
  `adjustShowHideCount` with `data-*` attributes on the row and update `content.js` — same commit.
- Keep `#userId`, `#columnTog`, `#<key>Col`, `#saveCols` for column prefs.
- Root row removed; folder path rendered as `.sakai-resources__path` under the H1.
- Empty state: `.sakai-empty-state` with `si si-folder` + P0-S.

## 2.7 Forms

- `.sakai-form-section` + `__title`, `.sakai-form-field` (only wrapper), `.sakai-form-label`
  (+ `.required`), `.sakai-form-control`, `.sakai-form-help`, `.sakai-form-error`.
- Access/release/retract: `.sakai-form-choice-group` with `.sakai-form-choice`; keep the existing
  hidden field names and the date-picker scripts (no behaviour change).
- `.sakai-actions`: primary (`Create Folders Now`, `Continue`, `Update`, `Save`, `Upload`,
  `Add page`, `Delete`) + Cancel ghost. Never a second exit in the header.
- Keep every `id`/`name` used by validation and JS: `#saveChanges`, `#cancel_button`,
  `#finish_button`, `content_0`, `content$i`, `displayName*`, `pipe-init-id`, `requestStateId`,
  `sakai_csrf_token`, `#resourceAlert`, `#submitnotif*`.
- Replace `p.instruction` with `.sakai-form-help` / banner; replace `sak-banner-*` with
  `.sakai-banner` (keep `#resourceAlert` id).

## 2.8 States

- Banners: `.sakai-banner sakai-banner--error|--warn|--info|--success`.
- Empty: list, trash, "no results" for other sites.
- Loading: keep `#spinner` behavior for the folder browser; `.sakai-btn` loading state for the
  upload submit (`SPNR.disableElementAndSpin` stays).
- Mode: copy/move banner with exit.
- Read-only (student): no Add, no bulk, no row menu when it would be empty → render no `…` instead
  of an empty dropdown.

## 2.9 Phase plan

| Phase | Scope | Surfaces | Depends on | Verification | Docs |
|---|---|---|---|---|---|
| **1** | Target design + phase plan (this doc) | all | discovery | review | reference draft |
| **2** | **Navigation**: shared `resources-header` macro (H1 + R + A1 + P0-S + `…`), remove `#contentMenu` from all 25 templates, A1 on list/trash, R on detail/info/flows, mode banner, delete `navIntraTool` in list/restore | list, trash, detail, info, permissions shell | 1 | Playwright nav/a11y; all `sakai_action` links still work | reference nav |
| **3** | **Tables**: `.sakai-table`, toolbar, row `…`, selection bar, sort/`aria-sort`, empty state, remove root + expand columns, `--stack`, keep prefs/show-hide hooks | list, trash, other sites | 2 | Playwright list at 3 widths + permissions per role | reference tables |
| **4** | **Forms**: create/revise/replace/properties/make-site-page/confirmations/options; sections, fields, choices, errors, `.sakai-actions` | all flows | 2 | Playwright create → save → exit; validation; zip upload | reference forms |
| **5** | **Rest**: file detail, reorder polish (sticky footer, count, R), info pages, banners, states, icons, tokens, print, screenshot refresh; remove dead `sakai_resources_columns.vm` + dead CSS | detail, reorder, info | 2–4 | full matrix light/dark/print/long labels | reference complete |

Why this split: navigation is one commit because the macro is shared by every template and removing
it piecemeal would leave mixed nav; tables and forms are independent surfaces with independent
regression risk; detail/reorder/info are small and benefit from the tokens/print pass at the end.
Drop Box mode is implemented inside phases 2–4 with the same components; its browser verification is
marked blocked (see §1.7).

Every phase is shippable: phase 2 alone fixes IA without touching data or layout; phase 3 alone fixes
the table; phase 4 alone fixes forms.

## 2.10 Files expected to change

**Velocity templates** (`content/content-tool/tool/src/webapp/vm/`)
- new `macros/resources_ui.vm` (header, A1, add split, selection bar, empty state, banners)
- `macros/content_macros.vm` (delete or reduce to nothing)
- `content/sakai_resources_list.vm`, `content/sakai_resources_restore.vm`,
  `content/chef_resources_reorder.vm`, `content/chef_resources_more.vm`,
  `content/chef_resources_webdav.vm`, `content/permissions.vm`, `resources/sakai_quota.vm`,
  `content/sakai_resources_options.vm`, `content/sakai_dropbox_options.vm`,
  `content/chef_resources_deleteConfirm.vm`, `content/sakai_resources_deleteFinish.vm`,
  `content/sakai_resources_showFinish.vm`, `content/sakai_resources_hideFinish.vm`,
  `content/sakai_resources_zipDownloadFinish.vm`, `content/sakai_make_site_page.vm`,
  `resources/sakai_create_*.vm`, `resources/sakai_revise_*.vm`, `resources/sakai_replace_file.vm`,
  `resources/sakai_properties.vm`, `resources/sakai_dropbox_multiple_folders_upload.vm`
- `content/sakai_resources_columns.vm` (delete in phase 5)

**Java** (`content/content-tool/tool/src/java/org/sakaiproject/content/tool/`)
- `ResourcesAction.java` — context keys for the new macro (folder path label, item count, mode
  state, add-action collection for the current folder, priority flags). No permission or workflow
  change.
- `ResourcesHelperAction.java` — only if a form template needs a new context key.

**JS**
- `js/content.js` — repoint `adjustShowHideCount`/column toggle/`#navigate` to the new markup, keep
  ids.
- `js/resources-reorder.js` — footer/sticky only.

**SCSS**
- `library/src/skins/default/src/sass/modules/tool/resources/_resources.scss` — rewrite to
  `sakai-resources__*` + `@container sakai-tool`; delete `!important` legacy rules that belong to the
  old markup.
- Possibly a shared `.sakai-empty-state` primitive if the same block is needed by Trash + list; prefer
  a shared primitive over a tool-local copy.

**Bundles**
- `content/content-bundles/resources/content.properties` (+ `types.properties` if a new label is
  needed): mode banner, empty state, item count, "Back to …", "Folder permissions".

**Tests**
- `e2e-tests/.../ResourcesQuotaTest.java` (nav link + Back → R)
- `.../ResourcesReorderTest.java` (`data-sakai-row-actions`, Save/Cancel)
- `.../ResourcesZipImportTest.java` (Upload Files from P0-S, Edit Details, row menu)
- new `.../ResourcesNavigationTest.java` (A1 current, `…` contents, R, student permissions, empty
  state, compact/wide)

**Docs**
- this file, `niobe-front-rules/README.md`, `niobe-front-rules/sakai-ui-tool-migration.md`.

## 2.11 Riskiest decisions (need explicit approval)

1. **Only two A1 peers.** Transfer Files, Quota, Options and Permissions move from the top row into
   `…`. This is the biggest discoverability change for maintainers who use Permissions daily.
   *Alternative:* keep Permissions as a second A1 or as a visible secondary. Recommendation: `…`,
   because it is a settings page and the same action is available in the folder row menu.
2. **The Add split button becomes P0-S and leaves the row menu.** This changes the click path for
   every create action (one click fewer) and removes `Add` from the per-item menu. The row menu keeps
   only object actions. *Risk:* `$item.addActions` is per-folder; the split must be rendered from the
   **current folder's** list item, not from a hardcoded list.
3. **Root folder row removed.** The folder you are in is no longer a row and no longer carries the
   "paste here" affordance; paste moves to the mode bar. *Risk:* copy/move to the current folder needs
   a visible target.
4. **File detail is a real L2 surface** with H1 + R + P0-O, replacing the `h3` page with no nav.
5. **Copy/Move gets an explicit mode banner and exit.** Presentation only, but it changes what users
   see.
6. **`sakai_resources_columns.vm` is deleted** as dead code in phase 5.
7. **Index-based show/hide JS** will be replaced with `data-*` attributes (same commit as the table
   phase) — a small JS behaviour refactor, not a product behaviour change.

## 2.12 Playwright coverage (planned)

| Scenario | Test | Phase |
|---|---|---|
| A1: Resources current, Trash reachable; `…` contains Transfer Files / Quota / Options / Permissions | new `ResourcesNavigationTest` | 2 |
| Student: no Add, no bulk strip, no empty `…`, no Permissions entry | new `ResourcesNavigationTest` | 2 |
| P0-S Add → Create Folders → save → list updated | `ResourcesReorderTest` (existing create path) | 2–4 |
| List at compact/medium/wide: no clipped menu, `--stack`, no horizontal scroll | new `ResourcesNavigationTest` | 3 |
| Sort by title/modified with `aria-sort` | new `ResourcesNavigationTest` | 3 |
| Bulk select 2 folders → Remove → confirmation names the count | new `ResourcesNavigationTest` | 3 |
| Empty folder shows the empty state and the Add action | new `ResourcesNavigationTest` | 3 |
| Upload zip via P0-S "Upload Files" → "Expand ZIP Archive" | `ResourcesZipImportTest` (update selectors) | 3–4 |
| Edit Details → update name → save → list | `ResourcesZipImportTest` (update) | 4 |
| Reorder 3 folders → Save → order persisted | `ResourcesReorderTest` (update) | 4–5 |
| Quota: set 2 GB → Check Quota shows it → R back | `ResourcesQuotaTest` (update R) | 2–4 |
| Copy mode: banner visible, paste into a folder, cancel exits | new `ResourcesNavigationTest` | 3 |

Selector policy: add `data-sakai-*` hooks only where the current markup has no stable hook; keep all
`id`/`name` values used by `content.js`, `resources-reorder.js` and the bundle-driven
`getByRole(...)` labels.

## 2.13 Exceptions and follow-ups

- **Drop Box mode** — same design, verification blocked on this instance (no Resources tool in My
  Workspace). Follow-up: configure a drop-box site and run the list matrix.
- **Jump to Resource** — admin-only; keep as-is (D) but verify it still posts `doNavigate`.
- **`sakai.filepicker`** — shares `sakai_resources_list.vm`-style templates; confirm after phase 2–3
  that the picker still renders (it is used by Lessons/others).
- **Shared primitives proposed** — `.sakai-empty-state` and a selection bar may deserve to be shared
  primitives rather than tool-local; decide in phase 3 and, if shared, add them under
  `library/src/skins/default/src/sass/components/` with docs in `sakai-ui-chrome.md`.
- **Legacy SCSS** — `_menu.scss` `.navIntraTool` chip styling stays for un-migrated tools; do not
  delete it when Resources stops emitting the class.

## 2.14 Approval

Approved for implementation on 2026-11-21 (user: "yes").

| Date | Approved by | Notes |
|---|---|---|
| 2026-11-21 | repository owner | design + phase plan approved as written |

---

# Phase log

## Phase 2 — Navigation (shipped)

**What changed**

- New shared macro library `content/content-tool/tool/src/webapp/vm/macros/resources_ui.vm`
  (`resourcesListHeader`, `resourcesTrashHeader`, `resourcesFlowHeader`, `resourcesBackHeader`,
  `resourcesToolNav`, `resourcesAddAction`, `resourcesOverflow`), registered in
  `velocity.properties`; `content_macros.vm` (`#contentMenu`) deleted.
- **A1**: `.sakai-tool-nav` with two peers — Site Resources (or List of Drop Boxes) and Trash
  (only when `$canDeleteResource`). Current item is a `<span aria-current="page">`; the other is a
  link.
- **P0-S**: `Add` split button in the page header, driven by the current folder's `$currentFolder.addActions`
  (`context.put("currentFolder", item)` added to `buildListContext`). Primary half is
  `fileUpload:create` ("Upload Files") when present; the chevron lists every add action. The row
  menus are unchanged in this phase, so `Add` is temporarily available in both places.
- **P3 `…`**: `.sakai-overflow-menu` with `--persistent` (always visible) holding Transfer Files,
  Check Quota, Options and Permissions, using the existing permission flags and the same
  `sakai_action` URLs as before.
- **R**: `.sakai-back-link` on file detail, Quota, WebDAV and Permissions. Flows rely on the footer
  Cancel (no duplicated exit).
- **Jump to Resource** moved out of the navigation into a `.sakai-resources__jump` block under the
  header (special site only).
- All 25 `#contentMenu` call sites replaced: list + trash get the full header; every other template
  gets `resourcesFlowHeader` (H1 = the former `h3`/`h4` task title) or `resourcesBackHeader`.
- `navIntraTool` / `navIntraToolLink` removed from the list and restore markup; the restore action row
  is now `.sakai-actions` with `sakai-btn` weights (primary / secondary / ghost).
- `page-header` removed from every resources template; `<h1>` is emitted only by the macro.
- Permissions page: fixed the missing space (`… a la carpeta **Resources Discovery**`).
- `document.querySelectorAll` suffix fix keeps helper-placement URLs pointing at the main tool,
  as the old `#contentMenu` script did.

**Preserved**: every `sakai_action`, form id/name, CSRF field, `#showForm`, `restoreForm`, the
collection/nav state, the folder browser, column preferences and every permission flag.

**Deliberate deviations from the approved design**

1. **Reorder** stays in the folder row menu for phase 2. It becomes the header P2 in phase 3, when
   the root folder row is removed, so it is never rendered twice.
2. **R** is not added to flows; their footer Cancel is the single exit, per the model. R is on
   detail, info and permissions only.
3. **Back-link label** is the parent surface name ("← Site Resources") rather than "Back to Site
   Resources": it names the real parent and reuses existing bundle keys.
4. **Permissions** keeps `collectionId=$siteId` (current behaviour). Pointing it at the current
   folder would change behaviour; revisit in phase 3 with explicit approval.
5. **No new bundle keys.** The seven planned strings (`back.to`, `add.more`, `nav.tool`,
   `confirm.*.title`) were dropped because bundle jars under `lib/` require a server restart to
   deploy, and the same result is achievable with existing keys. Confirmation H1s reuse
   `del.del` / `show.show` / `hide.hide` / `zipdownload.show`; their copy ("…confirmation…") is
   scheduled for the phase 5 text pass.
6. **Drop Box mode** uses the same macros (`list.site.dropbox`, `$dropboxMode`); not verified in a
   browser because this instance has no Resources tool in My Workspace.

**Verification (browser, `http://127.0.0.1:8080`)**

Screenshots: [`../screenshots/resources/phase2/`](../screenshots/resources/phase2/).

| Surface | Result |
|---|---|
| List (instructor) | H1 + Add split + `…`; A1 Resources current + Trash; no `.page-header`, no `.navIntraTool` |
| Add menu | 5 add actions from `$currentFolder.addActions`; primary = "Upload Files" |
| Create folders flow | H1 "Create folders", no A1, no nav; footer unchanged |
| Trash | H1 "Trash"; A1 Trash current; actions as `.sakai-actions` |
| Quota | H1 + quiet back link; old primary "Back" button gone |
| Transfer Files | H1 + quiet back link; old primary "Back" gone |
| Permissions | H1 + back link + folder context with correct spacing; component untouched |
| Reorder | H1 + `sakai-reorderer`; no A1 |
| Edit Details | H1 "Edit Details", no A1 |
| Options | H1 = page title (was `h4`) |
| Student | A1 = home only; no Add; `…` = Transfer Files; no bulk strip |

Console: no JS errors. All changed `sakai_action` links resolved.

**Blocked verification**

- `ResourcesQuotaTest`, `ResourcesReorderTest`, `ResourcesZipImportTest` compile but cannot run on
  this instance: the harness creates its site through the UI and clicks the English
  `Worksite Setup`, while the JVM default locale makes the portal Catalan. The same flows were
  exercised with a purpose-built Playwright walkthrough instead. Quota and Reorder assertions were
  updated in the two tests (`…` → Check Quota, `.sakai-back-link` instead of the Back button,
  `.sakai-tool-header__title` instead of `.page-header h1`).
- Drop Box mode, as above.

**Next**: phase 3 (tables) — `.sakai-table`, list toolbar, one `…` row menu, selection bar, empty
state, root/expand column removal, `aria-sort`, `--stack`, and Reorder promoted to header P2.

## Phase 3 — Tables (shipped)

**What changed**

- `sakai_resources_list.vm`: the legacy `table.table-striped.table-hover.resourcesList` is now
  `table.sakai-table.sakai-table--hover.sakai-table--stack` with `caption.visually-hidden`, a real
  `<thead>`. Initial column set: select, primary, access, created, modified, size, actions; the review
  below folds access/size into the primary meta line, leaving select, primary, created, modified,
  actions.
- **Root folder row removed**; the current folder is the surface, not a row. The expand/collapse
  chevron stays on the folder icon and the depth indent uses `--sakai-resources-depth` (a CSS custom
  property set inline, presentation in SCSS).
- **Expansion column removed**; the `actions1` paste column removed. Paste actions are menu items in
  the row `…`; the destination-folder paste is also available from the "paste here" entry of the
  current folder's menu.
- **One `…` row menu** (`.sakai-resources__row-actions` + Bootstrap dropdown) in
  `td.sakai-table__actions`. It keeps `title="Actions"` for the existing tests, adds
  `aria-label="<item> Actions"`, and renders **object actions only** (`Add` left the row menu).
- **Sort** headers are `<button class="sakai-table__sort is-sorted-asc|is-sorted-desc">` with
  `aria-sort` on the `<th>`. The shared primitive draws the ↕/↑/↓ indicator; the template does not
  add a second chevron.
- **List toolbar** (`.sakai-table-toolbar`): expand/collapse all, "Show/Hide other sites", and the
  columns control. The columns control is no longer `display:none` below 576 px.
- **Selection bar** (`#resources-selection-bar`, `.sakai-actions`) replaces the always-visible
  disabled button strip. It is `hidden` until at least one row is selected and keeps the ids
  `#move-button`, `#copy-button`, `#delete-button`, `#show-button`, `#hide-button`,
  `#zipdownload-button` and the `#<key>-count` inputs.
- **Empty state**: a full-width `.sakai-empty-state` with the folder icon, "Empty folder" and
  the same P0-S split button.
- **Reorder promoted to header P2**: `.sakai-tool-header__secondary` at wide and the same action in
  `…` with `data-priority="2"` below wide. Removed from every row menu (`revise_order`).
- **Current folder actions** (Edit Details, Copy, Compress, Move, Remove, Edit Folder Permissions,
  Make Web Content Link) moved into the header `…` under a separator, because the root row no longer
  exists and those actions must stay reachable.
- **Other sites** is now its own `.sakai-table` + toolbar + pager inside `.sakai-resources__other-sites`
  instead of malformed rows inside the main table (it is off by default,
  `content.show_all_collections.helper=false`).
- Trash table converted to `.sakai-table --hover --stack` with `data-label` columns.
- `content.js`: column visibility toggles `sakai-resources__col--hidden` (no Bootstrap display
  utilities, no width massage); the row's `itemHidden`/`itemCanRevise` hidden inputs were replaced by
  `data-hidden`/`data-can-revise` on the `<tr>`; `adjustShowHideCount` reads those attributes;
  `toggleSelectAll` and a delegated `change` handler keep the selection bar in sync.
- `_resources.scss`: the new rules live in a `.sakai-resources` scope, because the legacy
  `.#{$namespace}sakai-resources` block compiles to `Mrphs-sakai-resources__*`, which does not match
  the `sakai-resources__*` classes in the markup. Removed the legacy `table.resourcesList
  tr:first-child` rule that forced `text-align:center` on the new `<thead>`.
- Deleted the inline `<style>` block from the template (`.whiteSpacePreLine`, `.selectPageSize` moved
  to SCSS).

**Deviations from the approved design**

1. **Site-level `doPermissions` utility removed.** `doPermissions()` ignores its `collectionId`
   parameter and always opens the site-root permissions, so it duplicated the current folder's
   `revise_permissions` action. The folder action is now the single entry (still in `…`).
2. **Current folder object actions live in `…`**, not in a dedicated "folder" menu: the root row was
   removed, so they had to move somewhere.
3. **No selection count** in the bar. A correct "N selected" string needs a new bundle key, and
   `lib/*.jar` bundles need a server restart to deploy. Follow-up for the phase 5 text pass.
4. **Copy/move mode banner still deferred**: there is no action that clears
   `STATE_ITEMS_TO_BE_COPIED`/`MOVED`, so a banner would have no exit without a new action handler
   (behaviour change). Deferred to phase 5 with this note.
5. **Row actions are always visible** (`sakai-resources__row-actions`) instead of the shared
   hover-only reveal. See the shared-primitive finding below.

**Verification (browser, `http://127.0.0.1:8080`)**

Screenshots: [`../screenshots/resources/phase3/`](../screenshots/resources/phase3/).

| Check | Result |
|---|---|
| Table class / columns | `sakai-table sakai-table--hover sakai-table--stack resourcesList`; no `th#expansion` |
| Root row | not rendered (6 data rows = 6 folder children) |
| Sort | `th#title aria-sort="ascending"`, `is-sorted-asc`, shared ↑ indicator |
| Row menu | object actions only; no Add, no Reorder |
| Selection bar | hidden → visible on check, `#delete-button` enabled; hidden again after deselect |
| Column toggle | `th.creator` gets `sakai-resources__col--hidden`, computed `display:none` |
| Reorder | `.sakai-tool-header__secondary` link + `…` panel item with `data-priority="2"` |
| Compact (420 px) | table `display:block`, 5 `data-label` cells, row actions visible |
| Empty folder | `.sakai-empty-state` with the shared P0-S |
| Student | no Add, no bulk buttons, no row actions, empty state without an action |
| Trash/Quota | render with no missing keys and no console errors |

**Shared-primitive findings (follow-ups for `library/docs/sakai-ui-chrome.md`)**

- `.sakai-table__actions .sakai-row-actions` is `visibility:hidden` until `:hover`. Because
  `visibility:hidden` also removes descendants from the tab order, keyboard users cannot reach the
  row menu in any tool that uses the shared class. Resources uses its own wrapper to stay
  keyboard-reachable; the shared rule should switch to opacity-only or `:focus-within` without
  `visibility:hidden`.
- `.sakai-table__sort` already renders the sort indicator (`::after`), so tools must not add their
  own chevron — documented here because the first implementation did.

**Tests**

- `ResourcesQuotaTest`: opens the header `…` for "Edit Details", uses `.sakai-back-link`.
- `ResourcesReorderTest`: creates folders from the header Add split, opens Reorder from the header
  secondary (falling back to `…`), asserts `.sakai-tool-header__title`.
- `ResourcesZipImportTest`: uploads through the header Add split.
- New `ResourcesNavigationTest`: A1 `aria-current`, no `navIntraTool`/`page-header`, add-from-header,
  root row absent, object-only row menu, selection bar visibility, Reorder secondary, stacked layout,
  student permissions.

**Blocked**: the same JVM-locale limitation as phase 2 (harness `toolClick("Worksite Setup")` in
Catalan). The four classes compile; they were not executed on this instance.

## Phase 3 — review corrections (after layout audit)

A layout audit at 1280/1024/768/480/390 px with a four-level folder tree and files found defects that
the first pass missed. Fixed in the same phase:

| Reported | Root cause | Fix |
|---|---|---|
| Table runs out of the view at intermediate widths | No `.sakai-table-wrap`; at 1024 px the tool body is 702 px but the 7-column table needed 806 px. | Wrapped both tables in `.sakai-table-wrap`; folded **Access** and **Size** into the primary cell as a muted meta line, leaving select · primary · created · modified · actions; `--sakai-table-primary-min: 10rem`. Body `scrollWidth == clientWidth` at 390/480/768/1024/1280. |
| File name looks struck through | The row name sits inside an `<a>`; the skin underlines links and the new markup had no override. | `.sakai-resources__item-main a { text-decoration:none }` with underline only on hover/focus. |
| Icon not aligned with the name | Legacy `.specialLink .resource-name { position:relative; top:5px }` shifted the name 5 px. | Rule removed; icon and name now share the flex centre line (measured 1 px delta). |
| Icons over-indented / wrong per-level padding | Indent was `depth * 16px`, so the first level was already indented; legacy `a.nil.si-folder::after` added `+`/`-` badges inside the icon. | Indent is `(depth - 1) * 24px` (0/24/48/72/96 px measured); the `a.nil` badge rules and the `.si { color: var(--button-text-color) }` override were removed. |
| Folder breadcrumb | The browser control was a crumb, the root crumb showed the server folder name ("Resources Discovery recursos"), and the single root crumb repeated the H1. | `<nav class="sakai-resources__crumbs">` with a separate "All site files" browse button and an `<ol class="sakai-resources__path">`; root crumb labelled with the view name, hidden when it is the only crumb; `aria-current="page"` on the last crumb. |
| Display columns | Worked, but two of its four options controlled columns that no longer existed. | Access and Size now toggle the meta badges with the same `.contentAccess`/`.size` classes, so all four options keep working and persist through `direct/userPrefs`. |
| Expand | Expand-all worked (16 → 48/63 rows); nested rows were not visually distinct. | See the indentation fix; the per-folder icon still toggles `doExpand_collection`. |
| Other sites | Functional; it was a malformed `colspan` block inside the main table. | Separate `.sakai-table` inside `.sakai-resources__other-sites` with its own toolbar/pager and wrapper. |

Verification used a purpose-built Playwright audit (deep tree `L1>L2>L3>L4` + files) that measured
`scrollWidth/clientWidth`, icon vs name offsets, computed text decoration, per-row indentation, column
toggles, expand counts and the other-sites section at five widths. The audit class was removed after
the run; the measurements are recorded above and the screenshots are in
[`../screenshots/resources/audit/`](../screenshots/resources/audit/).

**Lesson recorded**: phase 3 was planned from the template structure, not from a deep, resized
render. A deep tree with files and a width sweep must be part of the table phase itself, not a
post-hoc review.

## Phase 4 — Forms (shipped)

**What changed**

- All create/revise/upload/replace flows now use `.sakai-form-field` + `.sakai-form-label`
  (+ `.required`) + `.sakai-form-control`, a `.sakai-form-help` intro, and a `.sakai-actions`
  footer (primary + ghost Cancel). `p.instruction`, `p.act`, `.form-group`, `reqStar` and
  `sak-banner-*` are gone from these templates.
- Required fields carry `aria-required="true"` and `aria-invalid="true"` when the server reports the
  missing value; the red asterisk comes from `.sakai-form-label.required::after`.
- **Properties / Edit Details**: display name, description and copyright sections converted to
  fields; the quota control is a `.sakai-form-choice` with a bounded `.sakai-form-control`; the
  accordion is now `section.sakai-form-section` + `sakai-form-section__title` (the access panel
  opens by default, restoring the original `collapse in` intent under Bootstrap 5).
  `sakai_resources_properties.vm` (the "Update"/"Cancel" page) uses the same footer as the flows.
- **Create folders / web links** use card-like `.sakai-resources__item-form` blocks with a field per
  input, preserve every `contentDiv.i` / `propertiesDiv.i` / `propsTrigger.i` / `removeTrigger.i` id
  and the `addFileInput()` cloning contract.
- **Upload files** (`sakai_create_uploads.vm`): Dropzone untouched, copyright select/textarea and
  the versioning/availability radios converted to fields and `.sakai-form-choice-group`.
- **Options / Drop box options**: the type table and the notification radios are
  `.sakai-form-choice-group` lists with `.sakai-actions` footers.
- **Confirmations** (delete/show/hide/ZIP) use `.sakai-table sakai-table--stack` with
  `data-label`, `.sakai-banner--error/warn` and `.sakai-actions`.
- `$required` (Java) now passes a plain `*` instead of `<span class="reqStarInline">`.
- Fixed a malformed `<#else` in `sakai_replace_file.vm` that rendered literal text in the dropbox
  notification branch.

**Deviations / exceptions**

1. **Email notification control stays in the action footer** (`create_urls`, `revise_*`,
   `replace_file`, `properties`). It is wrapped/constrained (`.sakai-resources__actions
   .sakai-form-control { max-width: 20rem }`) and will move into the form body when the mail
   notification UX is revisited. Moving it requires restructuring nested `#if` blocks; not worth
   the risk in this phase.
2. **The access/copyright internals of `sakai_properties.vm`** keep their legacy Bootstrap grid
   (`row`/`col-*`, `form-check`) because they are coupled to the date pickers and multiselect. They
   are contained: `.sakai-resources__sections .row { margin-inline: 0 }` and column padding reset,
   so no overflow at 390 px. Phase 5 replaces the internals.
3. **`sakai_dropbox_multiple_folders_upload.vm`** not restyled (Drop Box mode is unreachable on
   this instance); listed as a follow-up.
4. `sakai_create_url.vm` / `sakai_create_upload.vm` (singular) were converted too, although the
   active add actions render the plural templates.

**Verification (browser, `http://127.0.0.1:8080`)**

Screenshots: [`../screenshots/resources/forms/`](../screenshots/resources/forms/).

| Surface | Result |
|---|---|
| Create folders | field + required label + card, secondary "Add another folder", actions footer |
| Create text / HTML | help + required label + editor + primary Continue/ghost Cancel |
| Create web links | one card per link, required name/URL, help text, add-another, footer |
| Upload files | dropzone + copyright field + versioning/availability choice groups |
| Edit Details | 3 fields, 2 sections (availability open), footer; `scrollWidth == clientWidth` at 390 px (321/321) |
| Options | choice list, footer |
| Confirmations | `.sakai-table --stack` with data labels, banner, footer |
| Legacy markup | `p.act=0`, `p.instruction=0`, `.form-group=0`, `sak-banner-*` only the hidden `#resourceAlert` |

**Blocked**: same JVM-locale limitation for the E2E suite; forms were walked with a dedicated
Playwright script (removed after the run).

## Phase 5 — second review corrections

Review of the first phase-5 result found eleven issues. Fixed as follows:

1. **Root row restored** (`depth 0` is listed again, with its `…` menu) and **folders are bold**
   (`--sakai-resources-row--collection .resource-name` → semibold). The current folder's actions
   stay in the header `…`, so no duplicate action set.
2. **Copy/move redesigned.** A mode bar appears above the list ("Copied — choose a paste location")
   with a primary **Paste** button for the current folder (when it is an eligible destination) and a
   **Cancel** that calls the new `doCancelPaste` action. Eligible folders show a visible
   **"Paste here"** button next to their name; paste is no longer buried in the row menu.
3. **"All site files"** is the folder-tree browser (jstree). It is no longer a crumb: it moved to the
   list toolbar as a picker button with a folder-tree icon and a styled search field inside the
   panel. The breadcrumb is now a plain path on its own line.
4. **Per-folder expander**: a chevron button before the folder icon toggles
   `doExpand_collection`/`doCollapse_collection` with `aria-expanded`; the folder icon itself now
   navigates. Expand-all remains in the toolbar.
5. **Hierarchy**: chevron + 24 px per level (`depth − 1`), bold collections, `aria-expanded`, works in
   stacked mode (verified in the trash at 390 px).
6. **Breadcrumb and columns**: the path sits alone under the A1 nav; the browse picker moved to the
   toolbar. The columns menu is a checkbox list with a divider and a real primary **Save** button —
   the legacy `#content-display-columns-dropdown .btn` rule that greyed it out was removed.
7. **Other sites** is only offered when `$atHome` is true, matching the section it controls.
8. **Row menu clipping**: the row actions now use the shared `sakai-overflow-menu`
   (`<details>/<summary>`) instead of a Bootstrap dropdown, so the panel is positioned fixed and is
   never clipped by the table scroller. This is the pattern tables should use globally.
9. **Trash**: folder groups render as a single full-width `td[colspan]` row; the item rows stack with
   labels. Verified at 1280 and 390 px.
10. **Empty folders** render the empty state instead of the table — no header without rows.
11. **Collapsible sections** are `<button>` toggles with a chevron and `aria-expanded` (rotating on
    collapse) instead of a link with a title. The same pattern is a candidate to promote to the
    shared design system (Discussions suffers from the same affordance gap).

Supporting changes: `ResourcesAction.doCancelPaste`, `pasteCopyCount`/`pasteMoveCount` in the list
context, and E2E selectors updated from `button[title='Actions']` to `.sakai-resources__row-menu summary`.

## Phase 5 — third review corrections

| # | Issue | Fix |
|---|---|---|
| 1 | Row actions no longer hover-only | Restored the Niobe convention: `.sakai-table` rows hide `.sakai-row-actions` until `tr:hover` / `tr:focus-within` / menu open. The shared rule now uses **opacity only** (no `visibility:hidden`), so the control stays keyboard reachable — a global fix in `_sakai-table.scss`. |
| 2 | Copy banner was bespoke | Now `.sakai-banner sakai-banner--info` with the text and the action cluster inside (`__mode-text` / `__mode-actions`). |
| 3 | Expander always reserved space | The chevron lives inside the title line with `width:0; opacity:0` and expands on row hover/focus (and stays visible while the folder is expanded). On touch devices (no hover) it is always visible. Titles shift right only while the chevron is shown. |
| 4 | Paste button too large | Compact ghost button: clipboard icon + "Paste", `space-1/space-2` padding, small text. |
| 5 | Hierarchy dispersed at 900 px / 5 levels | Tree guide rails per level (repeating gradient limited to the indent width), indent 24 px (16 px in narrow containers), metadata columns hidden below 48rem container width, bold folders. Verified with `L1 > L2 > L3 > L4 > Inner` at 900 px. |
| 6 | Form spacing/alignment | `.sakai-form-help` gets a consistent bottom margin, section toggles align chevron + title (title margin reset) and section headers get bottom spacing. Properties/create forms re-checked. |
| 7 | WebDAV platform images | Removed the Windows screenshots from `library/src/webapp/content/webdav_instructions*.html` (text-only for every OS) and rewrote the template: no IE scripts/styles, labelled URL field, iframe styled by the skin. |
| 8 | "Copy from my other sites" navigated instead of expanding | Other-site folders now **expand/collapse in place** (`doExpand_collection`) with the same chevron and indent; the name is no longer a link, so the tool context never changes and only the copy checkbox is offered. Verified: 2 → 6 rows with the URL unchanged. |

Note: hover-revealed controls are intentionally clickable after hover and reachable by keyboard; Playwright must hover the row first (as a user would).

## Phase 5 — fourth review corrections

| # | Issue | Fix |
|---|---|---|
| 1 | Folders looked indented even when collapsed | The zero-width expander still consumed the row's `gap` (8 px), so folders with a chevron sat 8 px right of plain files. The collapsed state now cancels the gap with `margin-inline-end: calc(-1 * space-2)`: measured title x is identical for both kinds of row (358 px). On hover the chevron grows to 24 px and the title moves to 387 px, as intended. |
| 2 | Access/size metadata ignored the hierarchy | A `.sakai-resources__item-body` wrapper now owns the indent variable and the tree rails, and both `.sakai-resources__item-main` and `.sakai-resources__meta` use the same `depth × indent` padding. The rails span the full cell height including the metadata line (measured: depth 4 → name 454 px, metadata 432 px). |
| 3 | Expand/collapse jumped to the top | The expanders store the collection id in `sessionStorage` before submitting; after the reload a small script scrolls the same `tr[data-resource-id]` back into view when it would be off-screen. The legacy `action+='#id'` hack was removed. |
| 4 | WebDAV still showed images, clipped long text and had a foreign tab strip | The page is now native Velocity markup: no iframe, no images, and the OS selector is a `.sakai-tool-nav` tablist (roving tabindex, arrow/Home/End keys). Content moved to bundle keys `dav.tab.*`, `dav.win.*`, `dav.mac.*`, `dav.linux.*`, `dav.other.*`, translated for **en/es/ca/ja/sv/zh_CN/mn** (the languages that had instruction pages); the remaining locales fall back to the canonical English. The old `webdav_instructions*.html` locale pages and the `webdav.instructions.url` resolution are no longer used (the Windows screenshots were also removed from those files). |
| 5 | Remaining legacy form markup | Folder wizard finish form, dropbox multi-upload, quota, restore and the properties access panel moved to `.sakai-form-field` / `.sakai-form-label` / `.sakai-form-control` / `.sakai-form-choice` / `.sakai-actions`; the stray literal `+` in the dropbox upload was removed; role checkboxes use `.sakai-form-choice-group`; `aria-expanded` on folder toggles no longer renders as `" false"` (`#{else}`). |

Verification: temporary Playwright audit (deleted afterwards) — 0 images/iframes in the WebDAV
surface, 0 missing keys, expander widths 0 → 21 px on hover, identical title x for collapsed folders
and files, metadata indent 0/24/48/72/96 px at depths 0–4, deep folder kept in view after collapse,
tabs switch with mouse and keyboard; smoke on list, trash, quota, permissions, options and WebDAV.

New Playwright coverage: `ResourcesWebdavTest` (native page, four tabs, panel switching, keyboard).

## Phase 5 — fifth review corrections

**List toolbar.** The four view utilities — **All site files**, **Expand all**, **Show other
sites**, **Display columns** — now form a single left-aligned group inside
`.sakai-table-toolbar__filters` and use the same `sakai-btn-secondary` weight as the selection-bar
actions (Move / Copy / Trash / Show / Hide). The right-aligned `sakai-resources__toolbar-end` wrapper
and the `sakai-btn-ghost` weight for these controls were removed, and the columns menu is now
start-aligned so it opens inside the viewport at narrow widths.

Verified at 1280 and 390 px: the four buttons sit contiguously from the left content edge, the
toolbar has exactly one child group (4 secondary / 0 ghost buttons), the columns menu stays inside
the viewport, and there is no horizontal overflow.

The browse toggle still looked different because of the legacy `#navigate` rule (10 px right margin
and a 3 px radius, both `!important`). Removed: all four toggles now compute the same radius (7 px),
margin (0), height (34 px), background, border, padding and font.

Icon spacing: the toolbar buttons were `inline-block` and relied on collapsed whitespace, so the
expand glyph sat only 3.8 px from its label. They are now `inline-flex` with an 8 px gap. The icon
was also dropped from **Show/Hide other sites** so it reads as a plain secondary button.

Edit-details choices: the two "hide" radios (and the start/end-date, short-URL and allow-HTML checkboxes) had the
input as a **sibling** of a `.sakai-form-choice` label. Because that class is a flex container, the
label was pushed below the control. The input now lives inside the label in all of them, so the text
sits 8 px to the right on the same line.

## Phase 5 — Rest (shipped)

**What changed**

- **File detail** (`chef_resources_more.vm`): real L2 surface — header with R + H1 = item name +
  optional P0-O "Edit Details" + persistent `…` fed by the registry actions; a property definition
  list (`.sakai-resources__detail`) replaces the legacy `itemSummary` table; the footer Cancel is
  gone (R is the single exit); metadata display kept. `buildMoreContext` now exposes `moreActions`
  and `labeler`.
- **Reorder** (`chef_resources_reorder.vm`): instruction converted to `.sakai-form-help`, item count
  added, undo buttons on `sakai-btn` weights, footer on `.sakai-actions` with primary Save / ghost
  Cancel.
- **Print**: `sakai-no-print` added to the selection bar and to each row-actions cell; header
  actions, A1 nav, crumbs and list toolbar were already marked. Print now hides all chrome.
- **Dead CSS**: removed `td.actions2*`, `.tableActions` and `a.highlightlink` (their markup no
  longer exists). `td.attach` and the filepicker blocks are kept because the file picker templates
  still use them.
- `table.sakai-table` keeps its own scope; no shared component was modified except the resources
  partial.

**Caveat recorded**

- The detail page's action cluster depends on `getActions(entity, permissions, registry)`. In this
  build the resolved list is empty (the `ListItem` created by `buildMoreContext` does not carry the
  list-time permission set), so the page renders as a read-only metadata view with R. The markup is
  in place for when the action list is populated; follow-up: compute the permissions exactly like
  `buildSelectContext` does or pass the list item's actions through session state.
- `sakai_resources_columns.vm` (the legacy hierarchy view, `doColumns`) and
  `sakai_dropbox_multiple_folders_upload.vm` remain untouched; the first is reachable only through a
  stale session preference, the second only in Drop Box mode. Both are listed as follow-ups rather
  than deleted, to preserve URLs.

**Verification (browser, `http://127.0.0.1:8080`)**

Screenshots: [`../screenshots/resources/rest/`](../screenshots/resources/rest/).

| Check | Result |
|---|---|
| File detail (read-only user) | H1 = `sample.txt`, R visible, 11 property rows, body 958/958 and 321/321 at 390 px |
| Print emulation | header actions and list toolbar `display:none`; 19 row-action cells and the selection bar carry `sakai-no-print` |
| Reorder | H1 "Reorder", count "19 items", Save primary / Cancel ghost |
| Regression smoke | list, trash, quota, permissions, options all 200, no missing keys, no legacy `p.act` |

**Blocked**: E2E suite execution (JVM locale); the checks above were run with a dedicated Playwright
script, removed after the run.

