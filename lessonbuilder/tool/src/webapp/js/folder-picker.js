(function () {

  function updatePathInput(data) {
    const active = document.getElementById("folder-active-folder") || document.getElementById("active-folder");
    const pathInput = document.getElementById("folder-path");
    if (active) {
      active.value = unescape(data);
    }
    if (pathInput) {
      pathInput.value = data;
    }
  }

  function pathDisplayFromCollection(collectionId, siteCollection, topFolder) {
    if (!collectionId || !siteCollection) {
      return "/" + encodeURIComponent(topFolder || "") + "/";
    }
    let relative = collectionId;
    if (collectionId.indexOf(siteCollection) === 0) {
      relative = collectionId.substring(siteCollection.length);
    }
    relative = relative.replace(/^\/+/, "").replace(/\/+$/, "");
    if (!relative) {
      return "/" + encodeURIComponent(topFolder || "") + "/";
    }
    return "/" + encodeURIComponent(topFolder || "") + "/" + relative.split("/").map(encodeURIComponent).join("/") + "/";
  }

  function initFolderListing(options = {}) {
    const pathInput = document.getElementById("folder-path");
    const listing = document.getElementById("folder-workspace");
    const topFolderEl = document.getElementById("folder-top-folder");
    const siteCollectionEl = document.getElementById("folder-site-collection");
    if (!pathInput || !listing || typeof jQuery === "undefined" || !jQuery.fn.folderListing) {
      return;
    }

    const topFolder = (topFolderEl && topFolderEl.textContent) || "";
    const siteCollection = (siteCollectionEl && siteCollectionEl.textContent) || "";
    const selectedCollection = options.dataDirectory || "";

    const $listing = jQuery(listing);
    $listing.empty();
    $listing.attr("data-directory", siteCollection || pathInput.value).folderListing({
      onFolderEvent: function (folderCollectionId) {
        const folder = folderCollectionId.attr("rel");
        let directory = getDirectoryFromPath(folder);
        if (directory === "//") {
          directory = "/" + folderCollectionId.text() + "/";
        } else {
          directory = "/" + encodeURIComponent(topFolder) + directory;
        }
        updatePathInput(directory);
      },
      onFileEvent: function (file) {
        window.open(file);
      },
      displayRootDirectory: true,
      openToFolder: selectedCollection || false,
    });

    const displayPath = selectedCollection
      ? pathDisplayFromCollection(selectedCollection, siteCollection, topFolder)
      : "/" + encodeURIComponent(topFolder) + "/";
    updatePathInput(displayPath);

    const itemId = options.itemId || document.getElementById("folder-item-id")?.value;
    const conditionPicker = document.getElementById("folder-condition-picker");
    if (conditionPicker) {
      if (itemId && itemId !== "-1") {
        conditionPicker.setAttribute("item-id", itemId);
        conditionPicker.classList.remove("hidden");
      } else {
        conditionPicker.removeAttribute("item-id");
        conditionPicker.classList.add("hidden");
      }
    }
  }

  jQuery(function () {
    if (!document.getElementById("folder-picker")) {
      return;
    }
    const relativePath = jQuery("#folder-path").val();
    if (relativePath !== undefined) {
      jQuery("#active-div").show();
      jQuery(".listing").attr("data-directory", relativePath).folderListing({
        onFolderEvent: function (folderCollectionId) {
          const folder = folderCollectionId.attr("rel");
          let directory = getDirectoryFromPath(folder);
          if (directory === "//") {
            directory = "/" + folderCollectionId.text() + "/";
          } else {
            const topFolder = encodeURIComponent(jQuery("#top-folder").text());
            directory = "/" + topFolder + directory;
          }
          jQuery("#active-folder").val(unescape(directory));
          jQuery("#folder-path").val(directory);
        },
        onFileEvent: function (file) {
          window.open(file);
        },
        displayRootDirectory: true,
      });
      jQuery("#active-folder").val(unescape("/" + encodeURIComponent(jQuery("#top-folder").text()) + "/"));
      jQuery("#folder-path").val("/" + encodeURIComponent(jQuery("#top-folder").text()) + "/");
    }

    const itemId = document.querySelector("#folder-picker input[name='itemId']")?.value;
    const folderConditionPicker = document.getElementById("folder-condition-picker");
    if (folderConditionPicker && itemId && itemId != -1) {
      folderConditionPicker.setAttribute("item-id", itemId);
      folderConditionPicker.classList.remove("hidden");
    }
  });

  window.LessonFolderPicker = {
    initFolderListing,
    pathDisplayFromCollection,
  };
})();
