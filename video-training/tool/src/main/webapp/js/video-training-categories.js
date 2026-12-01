(function () {
    const rootBody = document.getElementById('vt-category-root-body');
    const modalElement = document.getElementById('vtCategoryModal');
    const modalForm = document.getElementById('vt-category-modal-form');
    const modalIdInput = document.getElementById('vt-category-modal-id');
    const modalNameInput = document.getElementById('vt-category-modal-name');
    const modalParentSelect = document.getElementById('vt-category-modal-parent');
    const modalTitle = document.getElementById('vtCategoryModalLabel');
    const editTriggers = document.querySelectorAll('.vt-category-edit-trigger');

    if (!rootBody || !modalElement || !modalForm || !modalIdInput || !modalNameInput || !modalParentSelect || !modalTitle) {
        return;
    }

    modalTitle.dataset.defaultLabel = modalTitle.textContent;

    function buildOrderPayload() {
        const payload = [];
        const rootList = rootBody.querySelector(':scope > sakai-reorderer > ul.sakai-reorder-list');
        if (!rootList) return payload;

        Array.from(rootList.children)
            .filter(node => node.matches('li[data-reorderable-id]'))
            .forEach(function (rootNode, rootIndex) {
                const rootId = rootNode.dataset.reorderableId;
                if (!rootId) return;

                payload.push({ id: rootId, parentCategoryId: null, sortOrder: rootIndex });

                const childList = rootNode.querySelector(':scope > .sakai-reorder-nested > sakai-reorderer > ul.sakai-reorder-list');
                if (!childList) return;

                Array.from(childList.children)
                    .filter(node => node.matches('li[data-reorderable-id]'))
                    .forEach(function (childNode, childIndex) {
                        const childId = childNode.dataset.reorderableId;
                        if (!childId) return;
                        payload.push({ id: childId, parentCategoryId: rootId, sortOrder: childIndex });
                    });
            });

        return payload;
    }

    let orderSaveQueue = Promise.resolve();

    function saveOrder() {
        const reorderUrl = rootBody.dataset.reorderUrl;
        if (!reorderUrl) return;

        const payload = buildOrderPayload();

        orderSaveQueue = orderSaveQueue
            .catch(() => undefined)
            .then(() => fetch(reorderUrl, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'X-Requested-With': 'XMLHttpRequest'
                },
                body: JSON.stringify(payload)
            }))
            .then(function (response) {
                if (!response.ok) throw new Error('Failed to save category order');
            });

        orderSaveQueue.catch(function () {
            window.location.reload();
        });
    }

    function resetModalParentOptions() {
        modalParentSelect.querySelectorAll('option').forEach(option => option.disabled = false);
    }

    function openEditModal(trigger) {
        const menu = trigger.closest('details.sakai-overflow-menu');
        if (menu) {
            menu.open = false;
        }

        const categoryId = trigger.dataset.categoryId || '';
        const categoryName = trigger.dataset.categoryName || '';
        const parentCategoryId = trigger.dataset.categoryParentId || '';

        modalTitle.textContent = modalTitle.dataset.defaultLabel || modalTitle.textContent;
        modalIdInput.value = categoryId;
        modalNameInput.value = categoryName;

        resetModalParentOptions();
        const currentOption = Array.from(modalParentSelect.options).find(option => option.value === categoryId);
        if (currentOption) currentOption.disabled = true;

        modalParentSelect.value = parentCategoryId;
    }

    editTriggers.forEach(trigger => {
        trigger.addEventListener('click', () => openEditModal(trigger));
    });

    modalElement.addEventListener('hidden.bs.modal', function () {
        modalForm.reset();
        modalIdInput.value = '';
        resetModalParentOptions();
        modalTitle.textContent = modalTitle.dataset.defaultLabel || modalTitle.textContent;
    });

    function updateMoveControls() {
        rootBody.querySelectorAll('ul.sakai-reorder-list').forEach(function (list) {
            const rows = Array.from(list.children).filter(row => row.matches('li[data-reorderable-id]'));
            rows.forEach(function (row, index) {
                row.querySelectorAll('.vt-btn-move-up').forEach(button => button.disabled = index === 0);
                row.querySelectorAll('.vt-btn-move-down').forEach(button => button.disabled = index === rows.length - 1);
            });
        });
    }

    function moveRow(button, direction) {
        const row = button.closest('li[data-reorderable-id]');
        if (!row) return;

        const list = row.parentElement;
        const sibling = direction === 'up' ? row.previousElementSibling : row.nextElementSibling;
        if (!sibling || !sibling.matches('li[data-reorderable-id]')) return;

        if (direction === 'up') {
            list.insertBefore(row, sibling);
        } else {
            list.insertBefore(sibling, row);
        }

        list.closest('sakai-reorderer')?.refresh?.();

        const menu = button.closest('details.sakai-overflow-menu');
        if (menu) menu.open = false;

        updateMoveControls();
        saveOrder();

        const handle = row.querySelector('.drag-handle');
        (handle || row).focus();
    }

    document.addEventListener('click', function (event) {
        const up = event.target.closest('.vt-btn-move-up');
        const down = event.target.closest('.vt-btn-move-down');

        if (up) {
            event.preventDefault();
            moveRow(up, 'up');
        } else if (down) {
            event.preventDefault();
            moveRow(down, 'down');
        }
    });

    updateMoveControls();

    customElements.whenDefined('sakai-reorderer').then(function () {
        rootBody.addEventListener('reordered', function () {
            updateMoveControls();
            saveOrder();
        });
    });
})();
