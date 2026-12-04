/*
 * Copyright (c) 2026 The Apereo Foundation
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
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sakaiproject.e2e.support.SakaiHelper.TestUser;
import org.sakaiproject.e2e.support.SakaiUiTestBase;

class LessonsEditShellTest extends SakaiUiTestBase {

    private static final String INSTRUCTOR = "instructor1";
    private static final List<String> TOOLS = List.of("sakai\\.lessonbuildertool", "sakai\\.resources");

    private static String siteUrl;

    private LessonsUi lessons;

    @BeforeEach
    void openCourse() {
        lessons = new LessonsUi(page, sakai);
        sakai.login(INSTRUCTOR);
        if (siteUrl == null) {
            siteUrl = sakai.createFreshCourse(INSTRUCTOR, TOOLS);
        }
        lessons.open(siteUrl);
    }

    @Test
    void textChecklistAndPageSettingsShareAccessAccordion() {
        String pageTitle = "Shell edit " + sakai.randomId();
        lessons.createTopLevelPage(pageTitle);
        lessons.addText("<p>Shared shell text</p>");

        Locator text = page.locator(".item").filter(new Locator.FilterOptions().setHasText("Shared shell text"));
        text.hover();
        text.locator(".edit-text").click();
        Locator dialog = page.locator("#edit-lesson-item-dialog");
        assertThat(dialog).isVisible();
        assertThat(dialog.locator(".lesson-access-accordion")).isVisible();
        lessons.checkCommonPrerequisite(dialog);
        dialog.locator("#text-save").click();
        assertThat(dialog).isHidden();

        lessons.addChecklist("Shell checklist", "Task one");
        Locator checklist = lessons.item("Shell checklist");
        checklist.hover();
        checklist.locator(".edit-checklist").click();
        assertThat(dialog).isVisible();
        assertThat(dialog.locator(".lesson-access-accordion")).isVisible();
        lessons.checkCommonPrerequisite(dialog);
        dialog.locator("#checklist-save").click();
        assertThat(dialog).isHidden();

        Locator settings = lessons.openPageSettings();
        assertThat(settings.locator(".lesson-access-accordion")).isVisible();
        assertThat(settings.locator(".lesson-visibility-accordion")).isVisible();
        assertThat(settings.locator("sakai-lessons-common-settings")).isVisible();
        settings.locator(".btn-close").first().click();
        assertThat(dialog).isHidden();
    }

    @Test
    void folderEditUsesShellWithGroups() {
        String pageTitle = "Folder shell " + sakai.randomId();
        String folder = "Folder " + sakai.randomId();
        try (TestUser student = lessons.newStudent(siteUrl, "lessons-folder-shell")) {
            String group = "Folder group " + sakai.randomId();
            sakai.addGroup(siteUrl, group, student.username());

            ResourcesUi resources = new ResourcesUi(page, sakai);
            sakai.toolClick("Resources");
            resources.openCreateFolders(resources.rootRow(), List.of(folder));
            resources.createFolders();

            lessons.open(siteUrl);
            lessons.createTopLevelPage(pageTitle);
            Locator item = lessons.addResourcesFolder(folder);
            item.hover();
            item.locator(".edit-resourceFolder").click();
            Locator dialog = page.locator("#edit-lesson-item-dialog");
            assertThat(dialog).isVisible();
            assertThat(dialog.locator(".lesson-access-accordion")).isVisible();
            assertThat(dialog.locator("#folder-workspace")).isVisible();
            lessons.checkCommonPrerequisite(dialog);
            lessons.selectCommonSettingsGroup(dialog, group);
            dialog.locator("#folder-submit").click();
            assertThat(dialog).isHidden();
            assertThat(item.locator(".item-group-titles")).containsText(group);
        }
    }
}
