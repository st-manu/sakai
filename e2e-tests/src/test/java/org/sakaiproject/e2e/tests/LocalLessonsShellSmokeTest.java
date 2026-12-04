package org.sakaiproject.e2e.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.FormData;
import com.microsoft.playwright.options.RequestOptions;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.sakaiproject.e2e.support.SakaiUiTestBase;

class LocalLessonsShellSmokeTest extends SakaiUiTestBase {
    private String session;

    private void fixture(String action, Map<String, String> fields) {
        RequestOptions opts = RequestOptions.create().setQueryParam("sessionid", session);
        fields.forEach(opts::setQueryParam);
        APIResponse response = page.request().get("/sakai-ws/rest/sakai/" + action, opts);
        assertTrue(response.ok(), "fixture " + action + ": HTTP " + response.status());
        assertEquals("success", response.text().trim());
    }

    @Test
    void roundTrip() {
        APIResponse login = page.request().post("/direct/session/new", RequestOptions.create().setForm(FormData.create()
            .set("_username", "admin").set("_password", sakai.passwordFor("admin"))));
        assertTrue(login.ok(), "fixture login: HTTP " + login.status());
        session = login.text().trim();
        String site = UUID.randomUUID().toString();
        fixture("addNewSite", Map.of("siteid", site, "type", "course", "published", "true", "title", "Lessons shell smoke"));
        try {
            fixture("addToolAndPageToSite", Map.of("siteid", site, "toolid", "sakai.lessonbuildertool", "position", "0"));
            fixture("addMemberToSiteWithRole", Map.of("siteid", site, "eid", "instructor1", "roleid", "Instructor"));
            sakai.login("instructor1");
            String groupId = sakai.addGroup("/portal/site/" + site, "Shell group");
            page.onPageError(error -> System.out.println("Page error: " + error));
            page.navigate("/portal/site/" + site);
            assertThat(page.locator("#addcontent")).isVisible();
            LessonsUi lessons = new LessonsUi(page, sakai);
            lessons.addText("<p>First <strong>text</strong></p>");
            Locator text = lessons.item("First text");
            text.hover();
            text.locator(".edit-text").click();
            Locator shell = page.locator("#edit-lesson-item-dialog");
            assertThat(shell.locator("textarea[name='text-contents']")).hasValue(java.util.regex.Pattern.compile("First <strong>text</strong>"));
            lessons.selectCommonSettingsGroup(shell, "Shell group");
            String editorId = shell.locator("textarea[name='text-contents']").getAttribute("id");
            page.waitForFunction("id => CKEDITOR.instances[id]?.status === 'ready'", editorId);
            page.evaluate("id => { CKEDITOR.instances[id].execCommand('link'); }", editorId);
            Locator linkInput = page.locator(".cke_dialog input[type='text']:visible").first();
            linkInput.click();
            assertThat(linkInput).isFocused();
            page.evaluate("() => CKEDITOR.dialog.getCurrent().hide()");
            lessons.saveText("<p>Changed <em>text</em></p>");
            assertThat(lessons.item("Changed text").locator("em")).hasText("text");
            assertThat(lessons.item("Changed text").locator(".edit-text")).hasAttribute("data-groups", groupId);
            lessons.addChecklist("Checklist", "A", "B", "C");
            Locator checklist = lessons.item("Checklist");
            assertThat(checklist.locator("input.checklist-checkbox + label")).hasText(new String[]{"A","B","C"});
            checklist.hover();
            checklist.locator(".edit-checklist").click();
            assertThat(shell.locator("#checklist-entries .checklist-entry-name").first()).hasValue("A");
            shell.locator("#checklist-entries [data-action='up']").nth(1).click();
            shell.locator("#checklist-entries [data-action='delete']").last().click();
            lessons.checkCommonPrerequisite(shell);
            shell.locator("#checklist-save").click();
            assertThat(checklist.locator("input.checklist-checkbox + label")).hasText(new String[]{"B","A"});
            checklist.hover();
            checklist.locator(".edit-checklist").click();
            assertThat(shell.locator("sakai-lessons-common-settings input").first()).isChecked();
            shell.locator(".btn-close").click();
            assertThat(shell).isHidden();
            lessons.addTextFrom(lessons.addAboveButton(checklist), "<p>Inserted</p>");
            assertThat(lessons.items().nth(1).locator(".textbox")).hasText("Inserted");
            lessonTextDelete(lessons.item("Inserted"), shell);
        } finally {
            fixture("removeSite", Map.of("siteid", site));
        }
    }

    private void lessonTextDelete(Locator item, Locator shell) {
        item.hover();
        item.locator(".edit-text").click();
        page.onceDialog(d -> d.accept());
        shell.locator("#text-delete").click();
        assertThat(item).hasCount(0);
    }
}
