/*
 * Copyright (c) 2003-2026 The Apereo Foundation
 *
 * Licensed under the Educational Community License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *             http://opensource.org/licenses/ecl2
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.sakaiproject.e2e.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.FilePayload;
import com.microsoft.playwright.options.LoadState;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Pattern;
import org.sakaiproject.e2e.support.SakaiHelper;

/** Shared steps for the Resources list and its create, upload and item action pages. */
final class ResourcesUi {

    private static final DateTimeFormatter DATE_TIME_LOCAL = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private final Page page;
    private final SakaiHelper sakai;
    private List<String> pendingFolders = List.of();

    ResourcesUi(Page page, SakaiHelper sakai) {
        this.page = page;
        this.sakai = sakai;
    }

    /**
     * The current folder is not a row of its list: its breadcrumb identifies it and the header owns
     * its add actions.
     */
    Locator rootRow() {
        return page.locator(".sakai-resources__path");
    }

    Locator itemLink(String name) {
        return page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(name).setExact(true));
    }

    Locator row(String name) {
        return page.locator("tr").filter(new Locator.FilterOptions().setHas(itemLink(name)));
    }

    /** Opens an item's overflow menu and picks one of its entries. */
    void itemAction(Locator itemRow, String action) {

        Locator toggle = itemRow.locator("summary.sakai-overflow-menu__toggle");
        if (toggle.count() == 0) {
            // Add actions belong to the current folder, in the tool header menu.
            addAction(action);
            return;
        }

        toggle.first().click();
        Locator entry = itemRow.locator(".sakai-overflow-menu__panel a")
            .filter(new Locator.FilterOptions().setHasText(Pattern.compile("^" + Pattern.quote(action) + "$")));
        if (entry.count() == 0) {
            page.keyboard().press("Escape");
            addAction(action);
            return;
        }
        entry.first().click();
    }

    /** Picks one of the current folder's add actions from the tool header menu. */
    void addAction(String action) {

        Locator add = page.locator(".sakai-resources__add");
        Locator toggle = add.locator(".dropdown-toggle");
        toggle.first().click();
        add.locator(".dropdown-menu a")
            .filter(new Locator.FilterOptions().setHasText(Pattern.compile("^" + Pattern.quote(action) + "$")))
            .first()
            .click();
    }

    /** Opens Create Folders in the given folder with one row per name and every row's access options shown. */
    void openCreateFolders(Locator parentRow, List<String> names) {
        pendingFolders = List.copyOf(names);
        itemAction(parentRow, "Create Folders");
        assertThat(page.locator("#content_0")).isVisible();
        // The name inputs render before the script that enables the submit button when they are filled.
        page.waitForFunction("typeof validateFolderNames === 'function'");
        for (int i = 1; i < names.size(); i++) {
            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Add Another Folder").setExact(true)).click();
            assertThat(page.locator("#content_" + i)).isVisible();
        }
        for (int i = 0; i < names.size(); i++) {
            page.locator("#content_" + i).fill(names.get(i));
            page.locator("#propsTrigger_" + i).click();
            assertThat(page.locator("#hidden_true_" + i)).isVisible();
        }
    }

    void createFolders() {
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Create Folders Now").setExact(true)).click();
        assertThat(page.locator("#content_0")).hasCount(0);
        for (String name : pendingFolders) {
            assertThat(itemLink(name).first()).isVisible();
        }
    }

    void restrictToGroup(int row, String groupId) {
        page.locator("#access_mode_groups_" + row).check();
        page.locator("#access_groups_" + row).selectOption(groupId);
    }

    void setStartDate(int row, LocalDateTime value) {
        page.locator("#use_start_date_" + row).check();
        sakai.selectDate("#releaseDatePicker_" + row, value.format(DATE_TIME_LOCAL));
    }

    void setEndDate(int row, LocalDateTime value) {
        page.locator("#use_end_date_" + row).check();
        sakai.selectDate("#retractDatePicker_" + row, value.format(DATE_TIME_LOCAL));
    }

    void upload(Locator folderRow, String fileName, String contentType, byte[] content, boolean hidden) {
        openFolderRow(folderRow);
        addAction("Upload Files");
        page.locator("input[type=file]").setInputFiles(new FilePayload(fileName, contentType, content));
        if (hidden) {
            page.locator("#hidden_true").check();
        }
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Continue").setExact(true)).click();
        assertThat(rootRow()).isVisible();
    }

    /** Uploads several files at once into the folder shown in the given row. */
    void uploadFiles(Locator folderRow, List<FilePayload> files, boolean overwrite) {
        openFolderRow(folderRow);
        addAction("Upload Files");
        page.locator("input[type=file]").setInputFiles(files.toArray(new FilePayload[0]));
        if (overwrite) {
            page.locator("#overwrite_2").check();
        }
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Continue").setExact(true)).click();
        assertThat(rootRow()).isVisible();
    }

    /** Opens a folder so that its members are listed below it. */
    void openFolder(String name) {
        itemLink(name).first().click();
        assertThat(rootRow()).containsText(name);
    }

    /** Opens the folder shown in the given row so that its own add actions become available. */
    private void openFolderRow(Locator folderRow) {

        Locator name = folderRow.locator("a .resource-name");
        if (name.count() == 0) {
            return;
        }
        name.first().click();
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
    }

    /** The access URL of the only listed item with this name. */
    String accessUrl(String name) {
        assertThat(row(name)).hasCount(1);
        return row(name).locator("a[href*='/access/content/']").first().getAttribute("href");
    }

    void uploadText(String folder, String fileName, String content) {
        upload(row(folder), fileName, "text/plain", content.getBytes(StandardCharsets.UTF_8), false);
    }

    /** Path under /access for a resource in the site collection, with each segment percent-encoded. */
    static String accessPath(String siteId, String relativePath) {
        try {
            return new URI(null, null, "/access/content/group/" + siteId + "/" + relativePath, null).toASCIIString();
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Invalid resource path " + relativePath, e);
        }
    }
}
