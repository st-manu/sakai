document.addEventListener("DOMContentLoaded", () => {
  if (!window.Wicket || window.Wicket.trapFocus) return;
  window.Wicket = window.Wicket || {};
  window.Wicket.trapFocus = function(elementId) {
    const root = document.getElementById(elementId);
    if (!root) return;

    const focusable = () => Array.from(root.querySelectorAll(
      'a[href], button:not([disabled]), input:not([disabled]), select:not([disabled]), textarea:not([disabled]), [tabindex]:not([tabindex="-1"])'
    )).filter(element => element.offsetParent !== null);

    root.addEventListener("keydown", event => {
      if (event.key !== "Tab") return;
      const items = focusable();
      if (!items.length) return;
      const first = items[0];
      const last = items[items.length - 1];
      if (event.shiftKey && document.activeElement === first) {
        event.preventDefault();
        last.focus();
      } else if (!event.shiftKey && document.activeElement === last) {
        event.preventDefault();
        first.focus();
      }
    });
  };
});

document.addEventListener("show.bs.modal", event => {
  if (event.defaultPrevented) return;
  const popup = event.target;
  const parentOverlay = popup.closest(".gb-modal-overlay");
  if (parentOverlay) {
    const existingBackdrops = new Set(document.querySelectorAll(".modal-backdrop"));
    // Bootstrap appends its backdrop after the show event. Keep a nested popup's
    // backdrop in the same stacking context instead of above the entire overlay.
    queueMicrotask(() => {
      if (event.defaultPrevented) return;
      const backdrop = [...document.querySelectorAll("body > .modal-backdrop")]
        .find(element => !existingBackdrops.has(element));
      if (backdrop) parentOverlay.append(backdrop);
    });
    return;
  }

  const previousFocus = document.activeElement;
  const overlay = previousFocus.closest(".gb-modal-overlay");
  if (!overlay) return;

  // Wicket must not pull focus back from a Bootstrap popup outside its overlay.
  overlay.inert = true;
  const restore = () => {
    overlay.inert = false;
    popup.removeEventListener("hidden.bs.modal", restore);
    if (previousFocus.isConnected) previousFocus.focus();
  };
  popup.addEventListener("hidden.bs.modal", restore, { once: true });

  // A later show listener may cancel opening the popup.
  queueMicrotask(() => {
    if (event.defaultPrevented) restore();
  });
});
