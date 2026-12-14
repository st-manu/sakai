const overflowMenus = () => Array.from(document.querySelectorAll("details.sakai-overflow-menu"));

const readPx = (element, name, fallback) => {
  const value = parseFloat(getComputedStyle(element).getPropertyValue(name));
  return Number.isFinite(value) ? value : fallback;
};

const reset = menu => {
  const panel = menu.querySelector(":scope > .sakai-overflow-menu__panel");
  if (!panel) {
    return;
  }
  panel.classList.remove("is-positioned");
  panel.style.removeProperty("--sakai-overflow-panel-top");
  panel.style.removeProperty("--sakai-overflow-panel-left");
};

const position = menu => {
  const summary = menu.querySelector(":scope > summary");
  const panel = menu.querySelector(":scope > .sakai-overflow-menu__panel");
  if (!summary || !panel) {
    return;
  }

  const summaryRect = summary.getBoundingClientRect();
  const panelWidth = panel.offsetWidth;
  const panelHeight = panel.offsetHeight;
  const margin = readPx(menu, "--sakai-overflow-panel-margin", 8);
  const gap = readPx(menu, "--sakai-overflow-panel-gap", 4);

  let left = Math.min(summaryRect.right - panelWidth, window.innerWidth - panelWidth - margin);
  left = Math.max(margin, left);

  let top = summaryRect.bottom + gap;
  if (top + panelHeight > window.innerHeight - margin) {
    top = summaryRect.top - panelHeight - gap;
  }
  top = Math.max(margin, top);

  panel.style.setProperty("--sakai-overflow-panel-left", `${left}px`);
  panel.style.setProperty("--sakai-overflow-panel-top", `${top}px`);
  panel.classList.add("is-positioned");
};

const repositionOpenMenus = () => {
  overflowMenus().forEach(menu => {
    if (menu.open) {
      position(menu);
    }
  });
};

const initOverflowMenus = () => {
  overflowMenus().forEach(menu => {
    menu.addEventListener("toggle", () => {
      if (menu.open) {
        // Only one menu is open at a time.
        overflowMenus().forEach(other => {
          if (other !== menu && other.open) {
            other.open = false;
          }
        });
        position(menu);
      } else {
        reset(menu);
      }
    });
  });

  document.addEventListener("click", event => {
    overflowMenus().forEach(menu => {
      if (menu.open && !menu.contains(event.target)) {
        menu.open = false;
      }
    });
  });

  document.addEventListener("scroll", repositionOpenMenus, true);
  window.addEventListener("resize", repositionOpenMenus);
};

if (document.readyState === "loading") {
  document.addEventListener("DOMContentLoaded", initOverflowMenus, { once: true });
} else {
  initOverflowMenus();
}
