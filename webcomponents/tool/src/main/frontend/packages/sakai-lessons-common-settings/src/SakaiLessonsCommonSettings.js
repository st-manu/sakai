import { SakaiElement } from "@sakai-ui/sakai-element";
import { html, nothing } from "lit";

export class SakaiLessonsCommonSettings extends SakaiElement {

  static properties = {
    itemId: { attribute: "item-id", type: String },
    showRequired: { attribute: "show-required", type: Boolean },
    showGroups: { attribute: "show-groups", type: Boolean },
    groupsExpanded: { attribute: "groups-expanded", type: Boolean },
    groups: { type: Array },
    prerequisite: { type: Boolean },
    required: { type: Boolean },
    selectedGroups: { attribute: "selected-groups", type: Array },
    requiredLabel: { attribute: "required-label", type: String },
    prerequisiteLabel: { attribute: "prerequisite-label", type: String },
    selectGroupsLabel: { attribute: "select-groups-label", type: String },
    showGroupsLabel: { attribute: "show-groups-label", type: String },
  };

  constructor() {

    super();
    this.showRequired = false;
    this.showGroups = false;
    this.groupsExpanded = false;
    this.groups = [];
    this.selectedGroups = [];
    this.prerequisite = false;
    this.required = false;
    this.loadTranslations("lessons-common-settings");
  }

  getSettings() {

    return {
      prerequisite: !!this.prerequisite,
      required: !!this.required,
      selectedGroups: [ ...(this.selectedGroups || []) ],
    };
  }

  setSettings({ prerequisite, required, selectedGroups } = {}) {

    if (prerequisite !== undefined) {
      this.prerequisite = !!prerequisite;
    }
    if (required !== undefined) {
      this.required = !!required;
    }
    if (selectedGroups !== undefined) {
      this.selectedGroups = [ ...selectedGroups ];
    }
    this._emitChange();
  }

  _emitChange() {

    this.dispatchEvent(new CustomEvent("settings-changed", {
      detail: this.getSettings(),
      bubbles: true,
      composed: true,
    }));
  }

  _onPrerequisiteChange(e) {

    this.prerequisite = e.target.checked;
    this._emitChange();
  }

  _onRequiredChange(e) {

    this.required = e.target.checked;
    this._emitChange();
  }

  _onGroupChange(e) {

    const id = e.target.value;
    const selected = new Set(this.selectedGroups || []);
    if (e.target.checked) {
      selected.add(id);
    } else {
      selected.delete(id);
    }
    this.selectedGroups = [ ...selected ];
    this._emitChange();
  }

  _onGroupsToggle(e) {
    this.groupsExpanded = e.target.open;
  }

  shouldUpdate() {
    return this._i18n;
  }

  render() {

    const hasGroups = this.showGroups && Array.isArray(this.groups) && this.groups.length > 0;
    const uid = this.itemId || this.id || "common";
    const prerequisiteLabel = this.prerequisiteLabel || this._i18n.prerequisites_label;
    const requiredLabel = this.requiredLabel || this._i18n.require_label;
    const selectGroupsLabel = this.selectGroupsLabel || this._i18n.select_groups;
    const showGroupsLabel = this.showGroupsLabel || this._i18n.show_groups;
    const selectedCount = (this.selectedGroups || []).length;
    const groupsSummary = selectedCount > 0
      ? `${showGroupsLabel} (${selectedCount})`
      : showGroupsLabel;

    return html`
      <div class="lessons-common-settings">
        <div class="form-check mb-2">
          <input type="checkbox"
              class="form-check-input"
              id="lcs-prereq-${uid}"
              .checked=${this.prerequisite}
              @change=${this._onPrerequisiteChange}>
          <label class="form-check-label" for="lcs-prereq-${uid}">${prerequisiteLabel}</label>
        </div>
        ${this.showRequired ? html`
          <div class="form-check mb-2">
            <input type="checkbox"
                class="form-check-input"
                id="lcs-required-${uid}"
                .checked=${this.required}
                @change=${this._onRequiredChange}>
            <label class="form-check-label" for="lcs-required-${uid}">${requiredLabel}</label>
          </div>
        ` : nothing}
        ${hasGroups ? html`
          <details class="lessons-common-settings__groups"
              ?open=${this.groupsExpanded}
              @toggle=${this._onGroupsToggle}>
            <summary>${groupsSummary}</summary>
            <div class="lessons-common-settings__group-list">
              <p class="lessons-common-settings__group-hint">${selectGroupsLabel}</p>
              ${this.groups.map(group => html`
                <div class="form-check">
                  <input type="checkbox"
                      class="form-check-input"
                      id="lcs-group-${uid}-${group.id}"
                      value="${group.id}"
                      .checked=${(this.selectedGroups || []).includes(group.id)}
                      @change=${this._onGroupChange}>
                  <label class="form-check-label" for="lcs-group-${uid}-${group.id}">${group.name}</label>
                </div>
              `)}
            </div>
          </details>
        ` : nothing}
      </div>
    `;
  }
}
