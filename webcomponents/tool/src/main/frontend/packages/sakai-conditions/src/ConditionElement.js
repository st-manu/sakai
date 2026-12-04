import { SakaiShadowElement } from "@sakai-ui/sakai-element";
import { css, html, nothing } from "lit";

/** Shared context and translation lifecycle for the Lessons condition controls. */
export class ConditionElement extends SakaiShadowElement {

  static properties = {
    siteId: { attribute: "site-id", type: String },
    toolId: { attribute: "tool-id", type: String },
    itemId: { attribute: "item-id", type: String },
    _loading: { state: true },
    _saving: { state: true },
    _error: { state: true },
  };

  constructor() {
    super();
    this._loading = true;
    this._saving = false;
    this._error = false;
    this.loadTranslations("condition");
  }

  get _context() {
    return JSON.stringify([ this.siteId, this.toolId, this.itemId, this.lessonItems ]);
  }

  updated(changed) {
    if ([ "siteId", "toolId", "itemId", "lessonItems" ].some(name => changed.has(name))) {
      this._load();
    }
  }

  async _load() {
    if (!this.siteId || !this.toolId || !this.itemId) { return; }
    const context = this._context;
    this._loading = true;
    this._error = false;
    try {
      await this._loadData(context);
    } catch (error) {
      if (this._context === context) {
        this._error = true;
        console.error("Unable to load item conditions", error);
      }
    } finally {
      if (this._context === context) { this._loading = false; }
    }
  }

  _status() {
    return html`
      ${this._loading ? html`<span role="status">${this._i18n.loading}</span>` : nothing}
      ${this._error ? html`<p role="alert">${this._i18n.operation_failed}
        <button type="button" @click=${this._load}>${this._i18n.retry}</button></p>` : nothing}`;
  }

  static styles = [ ...SakaiShadowElement.styles, css`
    :host {
      display: block;
      font-size: inherit;
      line-height: 1.4;
    }
    .condition-heading {
      display: block;
      font-weight: 600;
      margin: 0 0 .5rem;
      font-size: inherit;
    }
    .condition-form--score {
      display: flex;
      flex-wrap: wrap;
      align-items: center;
      gap: .35rem .5rem;
    }
    .condition-form--score .condition-form__prompt {
      flex: 0 1 auto;
    }
    .condition-form--score .condition-form__operator {
      width: auto;
      flex: 0 0 auto;
      min-width: 0;
    }
    .condition-form--score .condition-form__points,
    .condition-form--score .argument {
      width: 4.5rem;
      flex: 0 0 auto;
      max-width: 100%;
    }
    .condition-form--pick {
      display: grid;
      gap: .75rem;
      align-items: end;
      grid-template-columns: minmax(0, 1fr);
    }
    @media (min-width: 576px) {
      .condition-form--pick {
        grid-template-columns: minmax(0, 2fr) minmax(0, 1fr) auto;
      }
    }
    .condition-form--pick label {
      display: flex;
      flex-direction: column;
      align-items: stretch;
      gap: .25rem;
      margin: 0;
      min-width: 0;
    }
    .condition-form--pick select {
      width: 100%;
      min-width: 0;
    }
    .condition-form-actions {
      display: flex;
      flex-wrap: wrap;
      gap: .5rem;
    }
    .conditions { margin-top: .75rem; }
    .condition-row {
      display: flex;
      flex-wrap: wrap;
      align-items: center;
      gap: .5rem;
      padding: .5rem .75rem;
      border: 1px solid var(--sakai-border-color);
      border-radius: var(--bs-border-radius, .25rem);
      min-height: 2.75rem;
    }
    .condition-row sakai-condition-text {
      flex: 1 1 12rem;
      min-width: 0;
      line-height: 1.4;
    }
    .condition-row .badge {
      flex: 0 0 auto;
      align-self: center;
      line-height: 1.2;
    }
    .condition-row button {
      flex: 0 0 auto;
      margin-inline-start: auto;
      align-self: center;
    }
    button { font: inherit; }
    input, select {
      font: inherit;
      box-sizing: border-box;
    }
  ` ];
}
