function GradebookSorter($container) {
  this.container = $container[0];
  this.container.addEventListener("reordered", () => this.updateOrders());
  this.container.addEventListener("click", event => this.moveWithButton(event));
  this.updateOrders();
}

GradebookSorter.prototype.moveWithButton = function(event) {
  const button = event.target.closest("[data-action]");
  const row = button?.closest("li[data-reorderable-id]");
  const parent = row?.parentElement;
  if (!button || !row || !parent || button.disabled) return;

  if (button.dataset.action === "move-up" && row.previousElementSibling) {
    parent.insertBefore(row, row.previousElementSibling);
  } else if (button.dataset.action === "move-down" && row.nextElementSibling) {
    parent.insertBefore(row.nextElementSibling, row);
  }

  this.container.querySelectorAll("sakai-reorderer").forEach(reorderer => reorderer.refresh?.());
  this.updateOrders();
};

GradebookSorter.prototype.updateOrders = function() {
  const list = this.container.querySelector(":scope > sakai-reorderer > ul.sakai-reorder-list");
  if (!list) return;

  const updateList = parent => {
    const rows = [...parent.children].filter(child => child.matches("li[data-reorderable-id]"));
    rows.forEach((row, index) => {
      const order = row.querySelector(":scope > input[name$='[order]']");
      if (order) order.value = index;

      const up = row.querySelector(":scope > .sakai-reorder-row-main [data-action='move-up']");
      const down = row.querySelector(":scope > .sakai-reorder-row-main [data-action='move-down']");
      if (up) up.disabled = index === 0;
      if (down) down.disabled = index === rows.length - 1;
    });
  };

  updateList(list);

  if (this.container.classList.contains("by-category")) {
    [...list.children].filter(child => child.matches("li[data-reorderable-id]")).forEach(category => {
      const items = category.querySelector(":scope > .sakai-reorder-nested > sakai-reorderer > ul.sakai-reorder-list");
      if (items) updateList(items);
    });
  }
};
