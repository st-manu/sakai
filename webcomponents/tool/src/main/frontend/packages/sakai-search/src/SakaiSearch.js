import { SakaiElement } from "@sakai-ui/sakai-element";
import { html, nothing } from "lit";
import { unsafeHTML } from "lit/directives/unsafe-html.js";

const SEARCH_MIN_LENGTH = 3;

export class SakaiSearch extends SakaiElement {

  static properties = {

    siteId: { attribute: "site-id", type: String },
    tool: { type: String },

    _results: { state: true },
    _noResults: { state: true },
    _sites: { state: true },
  };

  constructor() {

    super();

    this._searchTerms = "";
    this._sites = [];

    this.iconMapping = {
      "announcement": "si si-sakai-announcements",
      "assignments": "si si-sakai-assignment-grades",
      "calendar": "si si-sakai-schedule",
      "chat": "si si-sakai-chat",
      "sakai.conversations": "si si-sakai-conversations",
      "forums": "si si-sakai-forums",
      "lessons": "si si-sakai-lessonbuildertool",
      "commons": "si si-sakai-commons",
      "content": "si si-sakai-resources",
      "polls": "si si-sakai-poll",
      "rubrics": "si si-sakai-rubrics",
      "syllabus": "si si-sakai-syllabus",
      "wiki": "si si-sakai-rwiki"
    };

    this.loadTranslations("search").then(t => {

      this._i18n = t;
      this.toolNameMapping = {
        "announcement": this._i18n.toolname_announcement,
        "assignments": this._i18n.toolname_assignment,
        "calendar": this._i18n.toolname_calendar,
        "chat": this._i18n.toolname_chat,
        "sakai.conversations": this._i18n.toolname_conversations,
        "forums": this._i18n.toolname_forum,
        "lessons": this._i18n.toolname_lesson,
        "commons": this._i18n.toolname_commons,
        "content": this._i18n.toolname_resources,
        "polls": this._i18n.toolname_polls,
        "rubrics": this._i18n.toolname_rubrics,
        "syllabus": this._i18n.toolname_syllabus,
        "wiki": this._i18n.toolname_wiki
      };
      this._tools = Object.keys(this.toolNameMapping)
        .sort((a, b) => this.toolNameMapping[a].localeCompare(this.toolNameMapping[b]));
    });
  }

  connectedCallback() {

    super.connectedCallback();

    // The portal renders this in a hidden panel on every page, so wait until it is used
    this.addEventListener("focusin", () => this._sitesRequest ??= this._loadSites());
  }

  _loadSites() {

    const sitesUrl = "/api/users/current/sites";
    return fetch(sitesUrl, { credentials: "same-origin" })
      .then(r => {

        if (r.ok) {
          return r.json();
        }
        throw new Error(`Network error while retrieving sites from ${sitesUrl}`);
      })
      .then(data => this._sites = data.sites)
      .catch(error => {

        console.error(error);
        this._sitesRequest = undefined; // the next focus tries again
      });
  }

  _siteSelected(e) {

    this.siteId = e.target.value || undefined;
    this._filterChanged();
  }

  _toolSelected(e) {

    this.tool = e.target.value || undefined;
    this._filterChanged();
  }

  _filterChanged() {

    // results, finished or pending, belong to the old filters
    this._searchController?.abort();
    this._results = [];
    this._noResults = false;
  }

  get _siteOptions() {

    const sites = this._sites.filter(s => s.pinned || s.siteId === this.siteId);
    // the portal scopes a search to the current site, which may not be one of the user's sites
    if (this.siteId && !sites.some(s => s.siteId === this.siteId)) {
      sites.push({ siteId: this.siteId, title: this._i18n.this_site });
    }
    return sites;
  }

  handleKeydownOnResult(e, index) {

    if (e.code === "Escape") {
      e.preventDefault();
      this.closeResults();
      return;
    }

    const links = [ ...this.renderRoot.querySelectorAll(".sakai-search__result-link") ];

    if (e.code === "ArrowDown") {
      links[index + 1]?.focus();
      e.preventDefault();
    } else if (e.code === "ArrowUp") {
      links[index - 1]?.focus();
      e.preventDefault();
    }
  }

  closeResults() {

    this._results = [];
    this._noResults = false;
    this.dispatchEvent(new CustomEvent("hiding-search-results"));
    this.renderRoot.querySelector("input")?.focus();
  }

  shouldUpdate() {
    return this._i18n;
  }

  search(e) {

    e.preventDefault();

    const terms = this.renderRoot.querySelector("#sakai-search-input")?.value || "";

    this.closeResults();

    if (terms.length > SEARCH_MIN_LENGTH - 1) {

      const url = `/api/search?terms=${encodeURIComponent(terms)}${this.siteId ? `&site=${encodeURIComponent(this.siteId)}` : "&pinned=true"}${this.tool ? `&tool=${encodeURIComponent(this.tool)}` : ""}`;
      this._searchController?.abort();
      this._searchController = new AbortController();
      fetch(url, {
        cache: "no-cache",
        credentials: "same-origin",
        signal: this._searchController.signal,
      })
      .then(r => {

        if (r.ok) {
          return r.json();
        }

        throw new Error(`Failed to get search results from ${url}.`);
      })
      .then(data => {

        this.dispatchEvent(new CustomEvent("showing-search-results"));
        this._results = data;

        this._noResults = this._results.length === 0;
        this._results.forEach(r => { if (r.title.length === 0) r.title = r.tool; });

        this.updateComplete.then(() => {
          if (!this._noResults) {
            this.renderRoot.querySelector(".sakai-search__result-link")?.focus();
          }
        });
      })
      .catch (error => error.name !== "AbortError" && console.error(error));
    }
  }

  render() {

    return html`
      <div class="sakai-search">
        <div class="sakai-search__filters">
          <select class="sakai-form-control sakai-search__filter"
              aria-label="${this._i18n.site_filter_label}"
              @change=${this._siteSelected}>
            <option value="" .selected=${!this.siteId}>${this._i18n.all_pinned_sites}</option>
            ${this._siteOptions.map(s => html`
              <option value="${s.siteId}" .selected=${this.siteId === s.siteId}>${s.title}</option>
            `)}
          </select>
          <select class="sakai-form-control sakai-search__filter"
              aria-label="${this._i18n.tool_filter_label}"
              @change=${this._toolSelected}>
            <option value="" .selected=${!this.tool}>${this._i18n.all_tools}</option>
            ${this._tools.map(t => html`
              <option value="${t}" .selected=${this.tool === t}>${this.toolNameMapping[t]}</option>
            `)}
          </select>
        </div>
        <form class="sakai-search__form" @submit=${this.search}>
          <input type="search"
            class="sakai-search__input sakai-form-control"
            autocomplete="off"
            id="sakai-search-input"
            pattern=".{${SEARCH_MIN_LENGTH},}"
            title="${this._i18n.search_min_length.replace("{}", SEARCH_MIN_LENGTH)}"
            placeholder="${this._i18n.search_placeholder}"
            value=${this._searchTerms}
            aria-label="${this._i18n.search_placeholder}"
          />
          <button class="sakai-search__submit sakai-btn sakai-btn-primary" type="submit" id="sakai-search-button">
            ${this._i18n.search}
          </button>
        </form>
        <div role="status" aria-atomic="true" class="visually-hidden">
          ${this._results?.length > 0 && this._results.every(r => r.censored)
            ? this._i18n.results_unavailable : nothing}
        </div>
        ${this._noResults ? html`
          <p class="sakai-search__empty">${this._i18n.no_results}</p>
        ` : nothing}
        ${this._results?.length > 0 ? html`
          <div class="sakai-search__results-header">
            <button type="button"
                class="sakai-btn-icon sakai-search__close"
                title="${this._i18n.close_results_tooltip}"
                aria-label="${this._i18n.close_results_tooltip}"
                @click=${this.closeResults}>
              <span class="si si-close" aria-hidden="true"></span>
            </button>
          </div>
          <ul class="sakai-search__results">
            ${this._results.map((r, index) => r.censored ? html`
              <li class="sakai-search__result-unavailable">
                <div class="sakai-search__result-meta">
                  <span>${this._i18n.from_site}</span>
                  <span class="sakai-search__result-site">${r.siteTitle}</span>
                </div>
                <div>${this._i18n.result_unavailable}</div>
              </li>
            ` : html`
              <li>
                <a class="sakai-search__result-link" href="${r.url}" @keydown=${e => this.handleKeydownOnResult(e, index)}>
                  <div class="sakai-search__result-meta">
                    <i class="sakai-search__result-icon ${this.iconMapping[r.tool]}" aria-hidden="true"></i>
                    <span class="sakai-search__result-tool">${this.toolNameMapping[r.tool]}</span>
                    <span>${this._i18n.from_site}</span>
                    <span class="sakai-search__result-site">${r.siteTitle}</span>
                  </div>
                  <div class="sakai-search__result-title-row">
                    <span class="sakai-search__result-label">${this._i18n.search_result_title}</span>
                    <span class="sakai-search__result-title">${unsafeHTML(r.title)}</span>
                  </div>
                  <div class="sakai-search__result-text">${unsafeHTML(r.searchResult)}</div>
                </a>
              </li>
            `)}
          </ul>
        ` : nothing}
      </div>
    `;
  }
}
