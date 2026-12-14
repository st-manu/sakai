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
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.sakaiproject.e2e.support.SakaiUiTestBase;

class ResourcesNavigationTest extends SakaiUiTestBase {

    @Test
    void instructorSeesToolHeaderToolNavAndTable() {
        sakai.login("instructor1");
        String siteUrl = sakai.createCourse("instructor1", List.of("sakai\\.resources"));
        sakai.addMember(siteUrl, "student0011", "Student");
        page.navigate(siteUrl);
        sakai.toolClick("Resources");
        page.waitForLoadState(LoadState.NETWORKIDLE);

        assertThat(page.locator(".sakai-tool-header__title")).isVisible();
        assertThat(page.locator(".sakai-tool-nav [aria-current='page']")).hasCount(1);
        assertThat(page.locator(".sakai-tool-nav a")).hasCount(1);
        assertThat(page.locator(".navIntraTool")).hasCount(0);
        assertThat(page.locator(".page-header")).hasCount(0);

        createFolder("Nav A");
        createFolder("Nav B");
        page.reload();
        page.waitForLoadState(LoadState.NETWORKIDLE);

        assertThat(page.locator("table.sakai-table--stack tbody tr[data-resource-id]")).hasCount(2);
        assertThat(page.locator("th#expansion")).hasCount(0);
        assertThat(page.locator("thead th[aria-sort]")).not().hasCount(0);

        // The row menu holds object actions only.
        page.locator("tr[data-resource-id]").first().locator(".sakai-resources__row-menu summary").click();
        Locator menu = page.locator(".sakai-overflow-menu[open] .sakai-overflow-menu__panel");
        assertThat(menu.getByRole(AriaRole.LINK, new Locator.GetByRoleOptions().setName("Edit Details").setExact(true))).isVisible();
        assertThat(menu.getByRole(AriaRole.LINK, new Locator.GetByRoleOptions().setName("Create Folders").setExact(true))).hasCount(0);
        page.keyboard().press("Escape");

        // Selection bar appears only with a selection.
        assertThat(page.locator("#resources-selection-bar")).isHidden();
        page.locator("tr[data-resource-id]").first().locator("input[name='selectedMembers']").check();
        assertThat(page.locator("#resources-selection-bar")).isVisible();
        assertThat(page.locator("#delete-button")).isEnabled();
        page.locator("input[name='selectall']").check();
        page.locator("input[name='selectall']").uncheck();
        assertThat(page.locator("#resources-selection-bar")).isHidden();

        // Reorder is a header secondary, not a row action.
        assertThat(page.locator(".sakai-tool-header__secondary").getByRole(AriaRole.LINK,
                new Locator.GetByRoleOptions().setName("Reorder").setExact(true))).isVisible();

        // Stacked layout at a narrow container.
        page.setViewportSize(420, 900);
        page.waitForTimeout(300);
        assertEquals("block", page.locator("table.resourcesList").evaluate("el => getComputedStyle(el).display"));
        assertThat(page.locator("tr[data-resource-id]").first().locator("td[data-label]")).not().hasCount(0);
    }

    @Test
    void studentHasNoSurfaceActions() {
        sakai.login("instructor1");
        String siteUrl = sakai.createCourse("instructor1", List.of("sakai\\.resources"));
        sakai.addMember(siteUrl, "student0011", "Student");
        page.navigate(siteUrl);
        sakai.toolClick("Resources");
        page.waitForLoadState(LoadState.NETWORKIDLE);

        sakai.login("student0011");
        page.navigate(siteUrl);
        sakai.toolClick("Resources");
        page.waitForLoadState(LoadState.NETWORKIDLE);

        assertThat(page.locator(".sakai-resources__add")).hasCount(0);
        assertThat(page.locator("#resources-selection-bar button")).hasCount(0);
        assertThat(page.locator(".sakai-tool-nav a")).hasCount(0);
        assertThat(page.locator(".sakai-resources__empty")).isVisible();
    }

    private void createFolder(String name) {
        page.locator(".sakai-resources__add [data-bs-toggle='dropdown']").click();
        page.locator(".sakai-resources__add")
                .getByRole(AriaRole.MENUITEM, new Locator.GetByRoleOptions().setName("Create Folders").setExact(true)).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Folder Name").setExact(true)).fill(name);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Create Folders Now").setExact(true)).click();
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
    }
}
