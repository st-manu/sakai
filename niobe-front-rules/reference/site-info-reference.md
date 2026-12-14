# Site Info — Niobe reference

Modules/engines: `site-manage-tool` (Velocity hub), `site-group-manager`, `pageorder`, `datemanager`, `site-manage-participant-helper` (Thymeleaf), `site-manage-link-helper` (Velocity); External Tools / User Audit are L4 helpers outside site-manage · Status: **verified** · Prompt: [`tool-navigation-refactor-prompt.md`](../tool-navigation-refactor-prompt.md) · Model: [`navigation-model.md`](../navigation-model.md) · Chrome: [`library/docs/sakai-ui-chrome.md`](../../library/docs/sakai-ui-chrome.md)

**Approval:** 2026-12-05 — user requested full Site Info refactor without stopping for Phase 1 approval after discovery.

Worksite Setup (`sakai.sitesetup`, soft delete, create-site wizard) shares `SiteAction` but is a sibling tool; this refactor covers **Site Info** (`sakai.siteinfo`) and its nested helpers only.

## Current tree (before)

```
Site Info (sakai.siteinfo)
├─ #toolbar($menu) → .navIntraTool flat chips on almost every VM (F2 on confirms)
├─ A1 Site Information ……………… list.vm (metadata table)
├─ A1 Edit Site Information ……… editInfo → editInfoConfirm
├─ A1 Manage Tools ………………… editToolGroupFeatures → confirm / modifyENW
├─ A1→L4 Tool Order ……………… pageorder Thymeleaf
├─ A1→L4 Date Manager …………… datemanager (active-tab bug: TOOL_ORDER)
├─ A1→L4 Add Participants ……… participant-helper wizard
├─ A1 Manage Participants ……… roster table + Update/Cancel in toolbar
├─ A1 Edit Class Roster(s) …… course only
├─ A1→L4 Manage Groups ………… site-group-manager (.navIntraTool A1)
├─ A1→L4 Link to Parent ……… link-helper
├─ A1→L4 External Tools ……… sakai.lti.admin.helper
├─ A1 Manage Access
├─ A1 Duplicate Site
├─ A1 Import from Site / Archive (multi-step)
├─ A1→L4 User Audit Log ……… sakai.useraudit
└─ A1 Manage Overview ………… no SiteInfoActiveTab / no isCurrent
```

## Target tree and surfaces

```
Site Info (hub)
├─ Group “Site”     → Site Information · Edit Site Information · Manage Overview
├─ Group “Tools”    → Manage Tools · Tool Order · Date Manager · External Tools
├─ Group “People”   → Manage Participants · Add Participants · Edit Class Rosters · Manage Groups
└─ Group “Access”   → Manage Access · Link to Parent · Duplicate · Import from Site · Import Archive · User Audit

L1 A1 section pages
├─ H1 = current section title
├─ grouped .sakai-tool-nav (aria-current on current)
└─ no P0-S on hub home (places, not actions)

L3 confirm / multi-step within a section
├─ H1 task title
├─ R ← parent section (or Site Information)
└─ no A1 strip (fixes F2)

L4 nested tools (Groups, Tool Order, Date Manager, Add Participants, Link, External Tools, User Audit)
├─ nested H1 + own A1 / actions
├─ R ← “Back to Site Info” (when return URL available)
└─ Groups: Create New Group = P0-S on list; other creates stay A1 peers of the helper
```

| Surface | Header | Navigation | Actions | Data/forms | Exit |
|---|---|---|---|---|---|
| Hub / A1 section | H1 section | grouped `.sakai-tool-nav` | none (places are A1) | section body | Portal crumb |
| Flow / confirm | H1 task | R only | P0-F + Cancel in `.sakai-actions` | form | Footer Cancel / R |
| Nested Groups list | H1 + R | helper A1 | P0-S Create group | table + bulk remove | R |
| Nested Date Manager | H1 + R | A2 tabs Items/Bulk | P2 Export/Import | forms | R |
| Nested Tool Order | H1 + R | — | P3 Reset | reorder list | R |
| Nested Add Participants | H1 + R | wizard steps | P0-F | wizard forms | R / Cancel |

## Mapping

| Current | Target | Change |
|---|---|---|
| Flat `.navIntraTool` | Grouped A1 `.sakai-tool-nav` | **replace** |
| `#toolbar` + `.page-header` | `.sakai-tool-header` + macros | **replace** |
| Menu on confirms | R only | **remove** A1 on flow |
| Date Manager `TOOL_ORDER` current | `DATE_MANAGER` | **fix** |
| Manage Overview no current | `MANAGE_OVERVIEW` | **fix** |
| Group manager `.navIntraTool` | A1 + P0-S Create + R | **replace** |
| Date Manager export/import chips | header secondary / `…` | **move** |
| `sak-banner-*` | `.sakai-banner--*` | **convert** touched |
| Participants `sakai-table-toolBar` | `.sakai-table-toolbar` | **rename** |
| Bootstrap layout utilities | tool SCSS | **remove** from touched markup |
| `container-fluid` / `page-header` | `.sakai-tool-body` | **replace** |

## Zones and priorities

- Hub A1: all destinations are **places** → grouped nav, not header actions.
- Nested Groups list: **P0-S** Create New Group; Joinable / Auto / Bulk → A1 peers of the helper (or P2 if they crowd the strip — keep as A1 peers; 4 peers is within 2–5).
- Date Manager: Export/Import = **P2**; Items/Bulk = **A2** segmented/tabs.
- Form Save/Update/Continue = **P0-F** in `.sakai-actions`; Cancel ghost.
- No general FAB; no count-based collapse.

## Responsive plan

| Tier | Container | Header | Nav |
|---|---|---|---|
| Compact | `< 36rem` | H1 (+ R on flow/nested) | groups stack; wrap |
| Medium | `36–47.999rem` | same | wrap |
| Wide | `≥ 48rem` | same | groups in a row |

Nested Date Manager: Export/Import visible at wide; in `…` below wide.

## Phase plan

| Phase | Scope | Verification |
|---|---|---|
| 1 Nav | MenuBuilder groups + DATE_MANAGER/MANAGE_OVERVIEW; `siteinfo_macros.vm`; all Site Info VMs headers; nested tool headers/R/A1 | E2E SiteInfoTest selectors |
| 2 Tables | Participants toolbar/table; Groups list; Site Information metadata table | Playwright list |
| 3 Forms | Edit Info, Access, Duplicate, Import shells; Groups/Participant wizard forms | Playwright forms |
| 4 Rest | Banners, Date Manager A2, Tool Order chrome, SCSS tokens, icons, print | full matrix |

## Phase log

- **2026-12-05** Discovery complete; design auto-approved (user unavailable for Phase 1 gate).
- **2026-12-05 Phase 1 (nav)** shipped: `MenuBuilder` grouped A1 + `DATE_MANAGER` / `MANAGE_OVERVIEW`; `siteinfo_macros.vm`; Site Info VMs off `#toolbar`/`.navIntraTool`; Groups/Tool Order/Date Manager/Add Participants/Link headers; E2E selectors updated.
- **2026-12-05 Phase 2–3 (tables/forms)** partial: participants toolbar/table/footer; Groups list table + empty state; Site Information metadata table; edit-info footer; banners converted on touched pages.
- **2026-12-05 live verification + P0 polish**: real A1 `href`s (no `#`+onclick); Manage Tools layout off Bootstrap (`sakai-manage-tools` + `.sakai-form-choice`); import matrices → `.sakai-table`; Edit Access publish/additional-access choices; Tool Order banner JS uses `sakai-banner--*`; Date Manager tables → `.sakai-table`; Manage Overview null home guard; E2E `toolClick` resolves Worksite Setup via `data-tool-id` (locale-safe).
- **2026-12-05 verification complete**: live CDP audit of Site Info hub + Edit Info + Manage Tools + Manage Access + Manage Participants + Manage Groups (H1, `.sakai-tool-nav`, zero `navIntraTool` / Bootstrap cols / legacy `form-control` on those surfaces). `SiteInfoTest` full suite green (locale-safe labels, SakaiScript fixtures via `addNewSite`, Worksite Setup Continue/`creat` flash). Hidden `.sakai-modal` gets `pointer-events: none` so fade modals cannot intercept clicks.
- **Still trailing (accepted / lower priority)**: Edit Access asmSelect shopping multi-select; Date Manager Bootstrap tabs/`form-control`/`d-none` toggles; Tool Order `btn btn-icon` rows; Groups auto/bulk wizard residual Bootstrap; External Tools / User Audit out of module; Worksite Setup sibling tool.

## Primitives and shared code

- `#siteInfoHeader` / `#siteInfoFlowHeader` / `#siteInfoNav` in `vm/sitesetup/siteinfo_macros.vm`
- Shared `#sakaiToolHeader` for simple back+title cases where menu is empty
- Grouped nav styles: `.sakai-tool-nav--grouped` in `_sakai-segmented-control.scss`
- Skin: `_siteinfo.scss`, `_sitemanage.scss`

## Gotchas

- `MenuBuilder` remains source of truth; VM must not re-derive permissions.
- Velocity macro args cannot contain commas in method calls — pre-`#set` titles.
- E2E uses `.navIntraTool a` heavily — update to `.sakai-tool-nav a` / role headings.
- Manage Overview context lacked `buildMenuForSiteInfo` — add it.
- Nested helpers may not have a portal return URL; R uses `done`/`return` when the helper provides it, else omit rather than invent a broken link.
- External Tools and User Audit are out-of-module; only Site Info menu entry + launch stay in scope.

## Key files

- `site-manage/.../MenuBuilder.java`, `SiteAction.java`
- `vm/sitesetup/siteinfo_macros.vm`, `chef_site-siteInfo-*.vm`, manage tools / import VMs
- Nested: `site-group-manager/.../fragments/`, `pageorder/.../index.html`, `datemanager/.../index.html`, `participant-helper/...`, `sakai_link.vm`
- SCSS: `library/.../modules/tool/siteinfo/_siteinfo.scss`
- Bundles: `sitesetupgeneric.properties`, helper `Messages.properties`
- E2E: `SiteInfoTest.java`, `ToolOrderTest.java`, `GroupRoleMembershipTest.java`

## Playwright coverage

- Open Site Info → every A1 group destination (or Home + Manage Groups + Manage Participants + Edit Site Info)
- Nested Groups: list → Create → cancel/R
- Add Participants wizard cancel returns
- Compact/medium/wide: nav wraps, no empty `…`
- Instructor vs student (student sees reduced A1)

## Exceptions and follow-ups

- Worksite Setup / soft delete: separate refactor.
- External Tools / User Audit internal UI: out of module.
- Import multi-step forms: shell + footer in phase 3; deep field parity may trail.
- Native multi-selects in legacy edit forms: convert when those fields are touched.
