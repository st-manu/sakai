# Icons: Sakai icon map (`si`) over Bootstrap Icons

## The rule

Front-end markup consumes **`si si-*`**, never `bi bi-*`.

```html
<span class="si si-sakai-announcements" aria-hidden="true"></span>
<span class="si si-trash" aria-hidden="true"></span>
<button type="button" class="sakai-btn sakai-btn-ghost">
  <span class="si si-edit" aria-hidden="true"></span>
  Edit
</button>
```

`bi-*` appears **only inside** [`base/_icons.scss`](../src/skins/default/src/sass/base/_icons.scss),
where each `si-*` name is mapped to a Bootstrap Icons glyph. That file is the single source of truth:
changing an icon means changing one map value, not touching every template.

## How the map works

`base/_icons.scss` defines `$defaultIcons` and runs `@include sakai-icons($customIcons)`:

- `.si` extends `.bi` (the Bootstrap Icons base).
- Each `si-<name>` extends the mapped `bi-<glyph>`.
- Institutions can extend/override the map with `$customIcons`.
- The compiled CSS still contains `.bi-*` because Bootstrap Icons is the underlying font; that is an
  implementation detail. Front-end code must not depend on it.

The map has two kinds of names:

- **Semantic tool names**: `si-sakai-announcements`, `si-sakai-assignment-grades`, `si-sakai-resources`, …
  Use these for tool identity and navigation.
- **Generic UI names**: `si-add`, `si-edit`, `si-close`, `si-remove`, `si-trash`, `si-print`,
  `si-share-fill`, `si-settings`, `si-attachment`, `si-filter`, `si-all-sites`, `si-arrow-*`,
  `si-chevron-*`, … Use these for generic UI actions. The generic block is **alphabetical** and
  keeps every name master published, so existing markup, institution skins and unmigrated tools
  keep resolving.

For new markup, prefer one canonical name per purpose. Do not rename an existing `si-*` name that
already resolves, and do not merge two names just because they look related: outline and filled
(`si-check` / `si-check-lg`), directional aliases (`si-down` / `si-arrow-down`) and shape variants
(`si-close` / `si-square-x`) are separate names with separate call sites and meanings. If an icon
needs a different glyph, change the map value, not the name used in markup.

Do not add a new `bi-*` class in markup. If an icon is missing, add a map entry and use `si-*`.

## Sizes

Use the icon size tokens, not Bootstrap font-size utilities:

| Class | Token | Size |
|---|---|---|
| `si-sm` | `--sakai-icon-sm` | 16px |
| `si-md` | `--sakai-icon-md` | 20px |
| `si-lg` | `--sakai-icon-lg` | 24px |

```html
<span class="si si-attachment si-sm" aria-hidden="true"></span>
```

Inside a button, the icon inherits the button text size unless a size class is needed. Do not use
`fs-*`, `fs-5`, `me-*` or other Bootstrap utilities to size/space icons; use the icon size class and
the button/action gap.

## Accessibility

- Decorative icons: `aria-hidden="true"` and no text alternative.
- Icon-only controls: `aria-label` (or a visually hidden label) that names the action.
- Status icons: pair with visible text; do not rely on the glyph alone.
- Do not use `title` as the only accessible name.
- Focus ring comes from the button/control, not from the icon.

## Legacy

| System | Location | Status |
|---|---|---|
| Font Awesome 4 webfont | `sass/font-awesome/` | Retained in the library for institution and custom tool markup; Sakai front-end code no longer uses it |
| Lit FA SVG (`@sakai-ui/fa-icon`) | `webcomponents/tool/src/main/frontend/packages/fa-icon/` | Retained as a library component for institutions; Sakai tools use `si si-*` |
| Institution tool icons (`imsti.fa_icon`, LTI `fa_icon`) | Portal tool config, LTI config | Supported compatibility path; the value is an institution-supplied Font Awesome class |
| Direct `bi bi-*` in front-end | templates/JS/Java | Not allowed; use `si si-*` |
| CSS `content: "\F…"` glyphs | tool SCSS | Use Bootstrap Icons codepoints with `font-family: "bootstrap-icons"`; prefer an `si si-*` element when the tool is touched |

Sakai removed its own Font Awesome usage while keeping the font available in the library, so
institutions can continue to render FA icons in their own tools.

Track removals in [`niobe-front-rules/sakai-ui-tool-migration.md`](../../niobe-front-rules/sakai-ui-tool-migration.md)
and the legacy ledger in the audit prompt.

## Adding or changing an icon

1. Find the Bootstrap Icons glyph name (e.g. `bi-paperclip`).
2. Add or change one entry in `$defaultIcons` in `base/_icons.scss`:
   `attachment: bi-paperclip,`
3. Use `si si-attachment` in markup.
4. If the icon is tool-specific, prefer a semantic name (`sakai-<tool>`) and map it.
5. Do not edit Bootstrap Icons CSS or add a one-off `background-image`.
