(function () {

  const SHELL_ID = "edit-lesson-item-dialog";
  const HOST_ID = "edit-lesson-item-slot-host";
  const PARK_ID = "lesson-item-common-settings-park";
  const WC_ID = "lesson-item-common-settings";
  const GROUPLIST_ID = "grouplist";

  const SLOT_CONFIG = {
    text: {
      dialogId: "text-dialog",
      prerequisite: "text-prerequisite",
      showRequired: false,
    },
    checklist: {
      dialogId: "checklist-dialog",
      prerequisite: "checklist-prerequisite",
      showRequired: false,
    },
    item: {
      dialogId: "edit-item-dialog",
      prerequisite: "item-prerequisites",
      required: "item-required",
      showRequired: true,
    },
    multimedia: {
      dialogId: "edit-multimedia-dialog",
      prerequisite: "multi-prerequisite",
      showRequired: false,
    },
    movie: {
      dialogId: "movie-dialog",
      prerequisite: "movie-prerequisite",
      showRequired: false,
    },
    youtube: {
      dialogId: "youtube-dialog",
      prerequisite: "youtube-prerequisite",
      showRequired: false,
    },
    comments: {
      dialogId: "comments-dialog",
      prerequisite: "comments-prerequisite",
      required: "comments-required",
      showRequired: true,
    },
    student: {
      dialogId: "student-dialog",
      prerequisite: "student-prerequisite",
      required: "student-required",
      showRequired: true,
    },
    question: {
      dialogId: "question-dialog",
      prerequisite: "question-prerequisite",
      required: "question-required",
      showRequired: true,
    },
    // Required needs isItemComplete support; without it, dependents stay blocked.
    twitter: {
      dialogId: "add-twitter-dialog",
      prerequisite: "twitter-prerequisite",
      showRequired: false,
    },
    announcements: {
      dialogId: "add-announcements-dialog",
      prerequisite: "announcements-prerequisite",
      showRequired: false,
    },
    forumSummary: {
      dialogId: "add-forum-summary-dialog",
      prerequisite: "forum-summary-prerequisite",
      showRequired: false,
    },
    subpage: {
      dialogId: "subpage-dialog",
      prerequisite: "subpage-prerequisite",
      showRequired: false,
    },
    folder: {
      dialogId: "folder-dialog",
      prerequisite: "folder-prerequisite",
      showRequired: false,
    },
    pageSettings: {
      dialogId: "edit-title-dialog",
      prerequisite: "page-prerequisites",
      required: "page-required",
      showRequired: true,
    },
  };

  let activeSlot = null;
  let activeDialog = null;

  function syncCheckbox(id, checked) {

    if (!id) {
      return;
    }
    const input = document.getElementById(id);
    if (input) {
      input.checked = !!checked;
    }
  }

  function syncGroupCheckboxes(containerId, selectedGroups) {

    if (!containerId) {
      return;
    }
    const container = document.getElementById(containerId);
    if (!container) {
      return;
    }
    const selected = new Set(selectedGroups || []);
    container.querySelectorAll("input[type='checkbox']").forEach(input => {
      input.checked = selected.has(input.value);
    });
  }

  function syncToActiveForm(settings) {

    if (!activeSlot || !settings) {
      return;
    }
    const config = SLOT_CONFIG[activeSlot];
    if (!config) {
      return;
    }
    syncCheckbox(config.prerequisite, settings.prerequisite);
    syncCheckbox(config.required, settings.required);
    syncGroupCheckboxes(GROUPLIST_ID, settings.selectedGroups);
  }

  function parseGroupIds(groupsText) {

    if (!groupsText || groupsText === "--inherited--") {
      return [];
    }
    return groupsText.split(",").map(value => value.trim()).filter(Boolean);
  }

  function getAjaxUrl() {
    return `${location.protocol}//${location.host}/lessonbuilder-tool/ajax`;
  }

  function getCsrfToken() {

    const input = document.querySelector("#edit-item-dialog input[name='csrf8'], #edit-lesson-item-slot-host input[name='csrf8']");
    return input ? input.value : (document.querySelector("input[name='csrf8']") || {}).value || "";
  }

  function parkCommonSettings() {

    const park = document.getElementById(PARK_ID);
    const wc = document.getElementById(WC_ID);
    if (park && wc && wc.parentElement !== park) {
      park.appendChild(wc);
    }
    const grouplist = document.getElementById(GROUPLIST_ID);
    const editItemDialog = document.getElementById("edit-item-dialog");
    const editForm = editItemDialog ? editItemDialog.querySelector("form") : null;
    if (grouplist && editForm && !editForm.contains(grouplist)) {
      editForm.appendChild(grouplist);
    }
  }

  function mountCommonSettings(host, config) {

    const wc = document.getElementById(WC_ID);
    const grouplist = document.getElementById(GROUPLIST_ID);
    if (!wc || !host) {
      return;
    }
    const target = host.querySelector(".lesson-common-settings-slot")
      || host.querySelector(".modal-body")
      || host;
    if (target.firstChild !== wc) {
      target.insertBefore(wc, target.firstChild);
    }
    wc.showRequired = !!config.showRequired;

    const activeForm = host.querySelector("form") || host;
    if (grouplist && activeForm) {
      activeForm.appendChild(grouplist);
      grouplist.classList.add("d-none");
      grouplist.setAttribute("aria-hidden", "true");
    }
  }

  function restoreSlot() {

    const shell = document.getElementById(SHELL_ID);
    parkCommonSettings();
    if (shell && activeDialog) {
      while (shell.firstChild) {
        activeDialog.appendChild(shell.firstChild);
      }
      activeDialog.classList.add("d-none");
    }
    activeSlot = null;
    activeDialog = null;
  }

  function prepareLessonItemEditor({ type, commonSettings = {}, showGroups, itemId, requiredLabel, prerequisiteLabel } = {}) {

    const config = SLOT_CONFIG[type];
    if (!config) {
      return false;
    }
    const shell = document.getElementById(SHELL_ID);
    const slotEl = document.getElementById(config.dialogId);
    if (!shell || !slotEl) {
      return false;
    }

    if (activeDialog && activeDialog !== slotEl) {
      restoreSlot();
    }

    activeSlot = type;
    activeDialog = slotEl;
    slotEl.classList.remove("d-none");

    if (!shell.contains(slotEl.querySelector(".modal-dialog"))) {
      while (slotEl.firstChild) {
        shell.appendChild(slotEl.firstChild);
      }
    }

    mountCommonSettings(shell, config);

    const sourceTitle = shell.querySelector(".modal-title");
    if (sourceTitle?.id) {
      shell.setAttribute("aria-labelledby", sourceTitle.id);
    }

    const incoming = arguments[0] || {};
    const wc = document.getElementById(WC_ID);
    const siteHasGroups = !!(wc && Array.isArray(wc.groups) && wc.groups.length > 0);
    const options = {
      prerequisite: !!commonSettings.prerequisite,
      required: !!commonSettings.required,
      selectedGroups: commonSettings.selectedGroups || [],
      showRequired: config.showRequired,
      itemId: itemId || "",
      showGroups: showGroups === false ? false : siteHasGroups,
      groupsExpanded: Object.prototype.hasOwnProperty.call(incoming, "groupsExpanded")
        ? !!incoming.groupsExpanded
        : !!(commonSettings.selectedGroups && commonSettings.selectedGroups.length),
    };
    if (requiredLabel) {
      options.requiredLabel = requiredLabel;
    }
    if (prerequisiteLabel) {
      options.prerequisiteLabel = prerequisiteLabel;
    }
    populateCommonSettings(WC_ID, options);
    expandAccessAccordion(shell, options);
    return true;
  }

  function expandAccessAccordion(host, options = {}) {

    const shouldExpand = !!options.prerequisite
      || !!options.required
      || !!(options.selectedGroups && options.selectedGroups.length);
    if (!shouldExpand || !host) {
      return;
    }
    host.querySelectorAll(".lesson-access-accordion .collapse").forEach(body => {
      body.classList.add("show");
      const btn = body.closest(".lesson-access-accordion")?.querySelector("button.accordionBtn");
      if (btn) {
        btn.classList.remove("collapsed");
        btn.setAttribute("aria-expanded", "true");
      }
    });
  }

  function openLessonItemEditor(options = {}) {

    if (!prepareLessonItemEditor(options)) {
      return;
    }
    const shell = document.getElementById(SHELL_ID);
    if (!shell || typeof bootstrap === "undefined") {
      return;
    }
    bootstrap.Modal.getOrCreateInstance(shell).show();
  }

  function populateCommonSettings(elementId, options = {}) {

    const el = document.getElementById(WC_ID);
    if (!el || typeof el.setSettings !== "function") {
      return;
    }
    if (options.requiredLabel) {
      el.requiredLabel = options.requiredLabel;
    }
    if (options.prerequisiteLabel) {
      el.prerequisiteLabel = options.prerequisiteLabel;
    }
    if (Object.prototype.hasOwnProperty.call(options, "groupsExpanded")) {
      el.groupsExpanded = !!options.groupsExpanded;
    }
    if (Object.prototype.hasOwnProperty.call(options, "itemId")) {
      el.itemId = options.itemId || "";
    }
    if (Object.prototype.hasOwnProperty.call(options, "showGroups")) {
      el.showGroups = !!options.showGroups;
    } else if (Array.isArray(el.groups) && el.groups.length > 0) {
      el.showGroups = true;
    }
    if (Object.prototype.hasOwnProperty.call(options, "showRequired")) {
      el.showRequired = !!options.showRequired;
    }

    el.setSettings({
      prerequisite: !!options.prerequisite,
      required: !!options.required,
      selectedGroups: options.selectedGroups || [],
    });
    syncToActiveForm(el.getSettings());
  }

  function onSettingsChanged(event) {

    const el = event.target;
    if (!el || el.tagName !== "SAKAI-LESSONS-COMMON-SETTINGS") {
      return;
    }
    syncToActiveForm(event.detail);
  }

  function updateCommonSettingsAjax(itemId, settings) {

    if (!itemId || itemId === "-1") {
      return Promise.resolve("skip");
    }
    const params = new URLSearchParams();
    params.set("op", "updatecommonsettings");
    params.set("itemid", String(itemId));
    params.set("prerequisite", settings.prerequisite ? "true" : "false");
    params.set("required", settings.required ? "true" : "false");
    params.set("csrf", getCsrfToken());
    (settings.selectedGroups || []).forEach(groupId => params.append("groups", groupId));

    return fetch(getAjaxUrl(), {
      method: "POST",
      headers: { "Content-Type": "application/x-www-form-urlencoded; charset=UTF-8" },
      body: params.toString(),
      credentials: "same-origin",
    }).then(response => response.text());
  }

  function slotTypeFromDialogId(dialogId) {

    return Object.keys(SLOT_CONFIG).find(key => SLOT_CONFIG[key].dialogId === dialogId) || null;
  }

  document.addEventListener("settings-changed", onSettingsChanged);

  document.addEventListener("DOMContentLoaded", () => {
    const shell = document.getElementById(SHELL_ID);
    if (!shell) {
      return;
    }
    shell.addEventListener("hidden.bs.modal", () => {
      restoreSlot();
    });
  });

  window.LessonsCommonSettings = {
    parseGroupIds,
    populateCommonSettings,
    syncToForm: (_elementId, settings) => syncToActiveForm(settings),
    prepareLessonItemEditor,
    openLessonItemEditor,
    updateCommonSettingsAjax,
    slotTypeFromDialogId,
    SLOT_CONFIG,
  };
})();
