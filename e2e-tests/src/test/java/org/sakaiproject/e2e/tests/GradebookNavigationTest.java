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
import java.util.List;
import org.junit.jupiter.api.Test;
import org.sakaiproject.e2e.support.SakaiUiTestBase;

/** Navigation contract for GradebookNG: one home, typed actions, no intra-tool tab row. */
class GradebookNavigationTest extends SakaiUiTestBase {

    @Test
    void homeUsesTypedHeaderActionsAndFlowsHaveOneExit() {
        sakai.login("instructor1");
        String siteUrl = sakai.createCourse("instructor1", List.of("sakai.gradebookng"));
        page.navigate(siteUrl);
        sakai.toolClick("Gradebook");

        assertThat(page.locator(".sakai-tool-header__title")).hasText("Gradebook");
        assertThat(page.locator(".navIntraTool")).hasCount(0);
        assertThat(page.locator("button.gb-add-gradebook-item-button")).isVisible();
        assertThat(page.locator("#quickEntryPageLink")).isVisible();

        page.locator("#gradebookMoreMenu summary").click();
        assertThat(page.locator("#importExportPageLink")).isVisible();
        assertThat(page.locator("#settingsPageLink")).isVisible();
        assertThat(page.locator("#permissionsPageLink")).isVisible();
        page.locator("#settingsPageLink").click();

        assertThat(page.locator(".sakai-tool-header__title")).hasText("Settings");
        assertThat(page.locator(".navIntraTool")).hasCount(0);
        assertThat(page.getByRole(com.microsoft.playwright.options.AriaRole.BUTTON,
            new Page.GetByRoleOptions().setName("Cancel"))).isVisible();

        // The portal tool crumb is the return path; the flow keeps its footer Cancel.
        page.locator(".portal-header-breadcrumb a").last().click();
        assertThat(page.locator(".sakai-tool-header__title")).hasText("Gradebook");
    }


    @Test
    void itemOrderAndViewColumnsUseSharedNiobeControls() {
        sakai.login("instructor1");
        String siteUrl = sakai.createCourse("instructor1", List.of("sakai.gradebookng"));
        page.navigate(siteUrl);
        sakai.toolClick("Gradebook");

        for (String title : List.of("E2E item A", "E2E item B")) {
            page.locator("button.gb-add-gradebook-item-button").first().click();
            Locator dialog = page.locator(".gb-modal-dialog:visible").first();
            assertThat(dialog).isVisible();
            dialog.locator("input[name$='title']").fill(title);
            dialog.locator("input[name$='points']").fill("10");
            dialog.locator(".gb-create-or-save").click();
            assertThat(dialog).isHidden();
        }

        page.locator("#toggleGradeItemsToolbarItem").click();
        Locator columnsPanel = page.locator(".gb-toggle-grade-items-panel");
        assertThat(columnsPanel).isVisible();
        assertThat(columnsPanel.locator(".si-three-dots")).hasCount(0);
        assertThat(columnsPanel.locator(".gb-item-filter-signal")).hasCount(0);
        assertThat(columnsPanel.locator("input[type='checkbox']")).not().hasCount(0);
        page.locator("#toggleGradeItemsToolbarItem").click();

        page.locator("#sortGradeItemsToolbarItem").click();
        Locator rows = page.locator("#gradebookSorter li.sakai-reorder-row[data-reorderable-id]");
        assertThat(rows).hasCount(2);
        assertThat(rows.first().locator(".sakai-reorder-drag-handle")).isVisible();
        assertThat(rows.first().locator("[data-action='move-up']")).isDisabled();
        assertThat(rows.first().locator("[data-action='move-down']")).isEnabled();

        rows.first().locator(".sakai-reorder-drag-handle").focus();
        page.keyboard().press("d");

        assertThat(rows.first().locator("[data-action='move-up']")).isEnabled();
        assertThat(rows.nth(1).locator("[data-action='move-down']")).isDisabled();
    }

    @Test
    void studentSeesGradeReportWithoutInstructorActions() {
        sakai.login("instructor1");
        String siteUrl = sakai.createCourse("instructor1", List.of("sakai.gradebookng"));
        sakai.addMember(siteUrl, "student0011", "Student");

        sakai.login("student0011");
        page.navigate(siteUrl);
        sakai.toolClick("Gradebook");

        assertThat(page.locator(".sakai-tool-header__title")).containsText("Grade report for");
        assertThat(page.locator(".navIntraTool")).hasCount(0);
        assertThat(page.locator("#addGradeItem")).hasCount(0);
        assertThat(page.locator("#quickEntryPageLink")).hasCount(0);
        assertThat(page.locator(".gb-summary-print")).isVisible();
    }
}
