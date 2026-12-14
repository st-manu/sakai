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
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.sakaiproject.e2e.support.SakaiUiTestBase;

class SiteInfoTest extends SakaiUiTestBase {

    private static final Pattern SITE_INFO = Pattern.compile(
        "Site Information|Site Info|Informaci[oó] de l['’]?espai|Informaci[oó]n del sitio",
        Pattern.CASE_INSENSITIVE);
    private static final Pattern MANAGE_GROUPS = Pattern.compile(
        "^Manage Groups$|^Gestiona els grups$|^Gestionar grupos$", Pattern.CASE_INSENSITIVE);
    private static final Pattern CREATE_NEW_GROUP = Pattern.compile(
        "^Create New Group$|^Crea un grup nou$|^Crear nuevo grupo$", Pattern.CASE_INSENSITIVE);
    private static final Pattern GROUP_LIST = Pattern.compile(
        "Group List|No groups|Llista de grups|no hi ha grups|Lista de grupos|no hay grupos",
        Pattern.CASE_INSENSITIVE);
    private static final Pattern ADD_PARTICIPANTS = Pattern.compile(
        "^Add Participants$|^Afegeix participants$|^Añadir participantes$", Pattern.CASE_INSENSITIVE);
    private static final Pattern MANAGE_PARTICIPANTS = Pattern.compile(
        "Manage Participants|Gestiona els participants|Gestionar participantes", Pattern.CASE_INSENSITIVE);
    private static final Pattern CANCEL = Pattern.compile("^Cancel$|^Cancel·la$|^Cancelar$", Pattern.CASE_INSENSITIVE);
    private static final Pattern BACK = Pattern.compile("^Back$|^Enrere$|^Atrás$", Pattern.CASE_INSENSITIVE);
    private static final Pattern FINISH = Pattern.compile("^Finish$|^Finalitza$|^Finalizar$|^Acaba$", Pattern.CASE_INSENSITIVE);
    private static final Pattern SET_TITLE_REQUIRED = Pattern.compile(
        "You must provide a set title\\.|Cal que poseu un títol al conjunt\\.|Debe proporcionar un título",
        Pattern.CASE_INSENSITIVE);
    private static final Pattern SET_TITLE_DUPLICATE = Pattern.compile(
        "The set name has been used already\\.|Aquest nom de conjunt ja s['’]ha usat\\.|El nombre del conjunto ya se ha usado",
        Pattern.CASE_INSENSITIVE);

    private static String sakaiUrl;

    @Test
    void canCreateProjectThroughWorksiteSetup() {
        sakai.login("instructor1");
        String siteUrl = sakai.createSiteThroughUi("instructor1", List.of("sakai.announcements"), "project");
        sakai.gotoPath(siteUrl);
        sakai.toolClick("Announcements");
        assertThat(page.locator("body")).containsText(Pattern.compile("Announcements|Anuncis|Anuncios", Pattern.CASE_INSENSITIVE));
    }

    @Test
    void canOpenManageGroupsHelper() {
        sakai.login("instructor1");
        page.navigate(ensureCourseUrl());
        sakai.toolClick("Site Info");

        assertNoTemplateRenderingError();
        assertThat(page.locator("body")).containsText(SITE_INFO);

        Locator manageGroups = page.locator(".sakai-tool-nav a, .sakai-tool-header__actions a, .navIntraTool a")
            .filter(new Locator.FilterOptions().setHasText(MANAGE_GROUPS))
            .first();
        assertThat(manageGroups).isVisible();
        manageGroups.click(new Locator.ClickOptions().setForce(true));
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);

        assertNoTemplateRenderingError();
        assertThat(page.locator("body")).containsText(GROUP_LIST);

        Locator createGroup = page.locator(
            ".sakai-tool-header__actions a.sakai-btn-primary[href*='/group'], "
                + ".sakai-empty-state a.sakai-btn-primary[href*='/group'], "
                + ".sakai-tool-nav a[href$='/group'], .navIntraTool a[href$='/group']")
            .first();
        assertThat(createGroup).isVisible();
        createGroup.click(new Locator.ClickOptions().setForce(true));
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);

        assertNoTemplateRenderingError();
        assertThat(page.locator("#creategroup-form")).isVisible();
        assertThat(page.locator("#groupTitle")).isVisible();
        assertThat(page.locator("sakai-user-picker").getByRole(AriaRole.COMBOBOX)).isVisible();
    }

    @Test
    void canCleanJoinableSetTitles() {
        sakai.login("instructor1");
        page.navigate(ensureCourseUrl());
        sakai.toolClick("Site Info");
        page.locator(".sakai-tool-nav a, .sakai-tool-header__actions a, .navIntraTool a")
            .filter(new Locator.FilterOptions().setHasText(MANAGE_GROUPS))
            .first().click(new Locator.ClickOptions().setForce(true));
        page.locator(".sakai-tool-nav a[href$='/joinableset'], .sakai-tool-header__actions a[href$='/joinableset'], .navIntraTool a[href$='/joinableset']").first().click();

        sakai.waitForPortalFocus();
        page.locator("#groupTitle").fill("<em></em>");
        page.locator("#groupNumber").fill("1");
        page.locator("#groupMaxMembers").fill("5");
        page.locator("#groupTitle").press("End");
        page.locator("#createnewjoinableset-form").evaluate("form => { form.noValidate = true; form.requestSubmit(); }");
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
        assertThat(page.locator(".sakai-tool-body .sakai-banner--error, .portletBody .sakai-banner--error").first())
            .hasText(SET_TITLE_REQUIRED);

        String setTitle = "Planning & Review " + sakai.randomId();
        sakai.waitForPortalFocus();
        page.locator("#groupTitle").fill("<em>" + setTitle + "</em>");
        page.locator("#groupNumber").fill("1");
        page.locator("#groupMaxMembers").fill("5");
        page.locator("#groupTitle").press("End");
        page.locator("#createnewjoinableset-form").evaluate("form => { form.noValidate = true; form.requestSubmit(); }");
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
        assertThat(page.locator("#group-manager-form")).isVisible();
        assertThat(page.locator("#group-manager-form")).containsText(setTitle + " 1");
        assertThat(page.locator("#group-manager-form")).not().containsText("<em>" + setTitle + "</em>");

        page.locator(".sakai-tool-nav a[href$='/joinableset'], .sakai-tool-header__actions a[href$='/joinableset'], .navIntraTool a[href$='/joinableset']").first().click();
        sakai.waitForPortalFocus();
        page.locator("#groupTitle").fill("<strong>" + setTitle + "</strong>");
        page.locator("#groupNumber").fill("1");
        page.locator("#groupMaxMembers").fill("5");
        page.locator("#groupTitle").press("End");
        page.locator("#createnewjoinableset-form").evaluate("form => { form.noValidate = true; form.requestSubmit(); }");
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
        assertThat(page.locator(".sakai-tool-body .sakai-banner--error, .portletBody .sakai-banner--error").first())
            .hasText(SET_TITLE_DUPLICATE);
    }

    @Test
    void canCleanSingleGroupTitles() {
        sakai.login("instructor1");
        page.navigate(ensureCourseUrl());
        sakai.toolClick("Site Info");
        page.locator(".sakai-tool-nav a, .sakai-tool-header__actions a, .navIntraTool a")
            .filter(new Locator.FilterOptions().setHasText(MANAGE_GROUPS))
            .first().click(new Locator.ClickOptions().setForce(true));
        page.locator(".sakai-tool-header__actions a.sakai-btn-primary[href*='/group'], .sakai-empty-state a.sakai-btn-primary[href*='/group'], .sakai-tool-nav a[href$='/group'], .navIntraTool a[href$='/group']").first().click();
        assertThat(page.locator("sakai-user-picker").getByRole(AriaRole.COMBOBOX)).isVisible();
        sakai.waitForPortalFocus();
        page.locator("#groupTitle").pressSequentially("<em>Workshop</em>");
        Locator picker = page.locator("sakai-user-picker");
        picker.getByRole(AriaRole.COMBOBOX).click();
        picker.getByRole(AriaRole.OPTION).first().click();
        picker.getByRole(AriaRole.COMBOBOX).press("Escape");
        page.locator("#create-group-submit-button").click();

        assertThat(page.locator("#group-manager-form a")
            .filter(new Locator.FilterOptions().setHasText(Pattern.compile("^Workshop$")))).isVisible();
        assertThat(page.locator("#group-manager-form")).not().containsText("<em>Workshop</em>");
    }

    @Test
    void canAddParticipantWithThymeleafWizard() {
        sakai.login("instructor1");
        page.navigate(ensureCourseUrl());
        sakai.toolClick("Site Info");

        Locator addParticipants = page.locator(".sakai-tool-nav a, .sakai-tool-header__actions a, .navIntraTool a")
            .filter(new Locator.FilterOptions().setHasText(ADD_PARTICIPANTS))
            .first();
        assertThat(addParticipants).isVisible();
        addParticipants.click(new Locator.ClickOptions().setForce(true));
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);

        assertNoTemplateRenderingError();
        assertThat(page.locator("#participant-helper")).isVisible();
        assertThat(page.locator("nav[aria-label=\"Add participants progress\"] .breadcrumb-item, "
            + "nav[aria-label*=\"participants\"] .breadcrumb-item, "
            + "#participant-helper .breadcrumb-item").last()).hasText(FINISH);
        page.locator("#officialAccountParticipant").fill("instructor1");
        page.locator("#participant-helper form").first().locator("button[type=\"submit\"]").first().click();
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
        Locator existingParticipantMessage = page.locator("#participant-helper .sakai-banner--warn, .sak-banner-warn")
                .filter(new Locator.FilterOptions().setHasText("instructor1"));
        assertThat(existingParticipantMessage).containsText("instructor1");
        assertThat(existingParticipantMessage).not().containsText("[Ljava.lang.Object;");
        page.locator("#officialAccountParticipant").fill("instructor1\nstudent0011\nstudent0011");
        page.locator("#participant-helper form").first().locator("button[type=\"submit\"]").first().click();
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);

        assertThat(existingParticipantMessage).isVisible();
        assertThat(existingParticipantMessage).containsText("instructor1");
        assertThat(page.locator("#participant-helper")).not()
                .containsText("You may continue adding the other participants by following the directions below.");

        page.locator("#different-role").check(new Locator.CheckOptions().setForce(true));
        page.locator("#participant-helper form").first().locator("button[type=\"submit\"]").first().click();
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
        assertThat(page.locator("#participant-helper .sakai-banner--error, .sak-banner-error")).isVisible();
        assertThat(page.locator("#participant-role-0")).hasValue("");

        page.locator("#same-role").check(new Locator.CheckOptions().setForce(true));
        Locator sameRole = page.locator("input[name=\"sameRoleChoice\"][value=\"maintain\"]");
        assertThat(sameRole).isVisible();
        sameRole.check(new Locator.CheckOptions().setForce(true));
        assertThat(page.locator("#same-role-participants")).not().isVisible();
        page.locator("#participant-helper form").first().locator("button[type=\"submit\"]").first().click();
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);

        Locator sendEmail = page.locator("#send-email");
        assertThat(sendEmail).isVisible();
        sendEmail.check(new Locator.CheckOptions().setForce(true));
        page.locator("#participant-helper form button")
            .filter(new Locator.FilterOptions().setHasText(BACK))
            .click();
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);

        page.locator("#participant-helper form").first().locator("button[type=\"submit\"]").first().click();
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
        assertThat(page.locator("#send-email")).isChecked();

        Locator dontSend = page.locator("#dont-send-email");
        dontSend.check(new Locator.CheckOptions().setForce(true));
        assertThat(page.locator("#participant-helper")).containsText("student0011");
        page.locator("#participant-helper form").first().locator("button[type=\"submit\"]").first().click();
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);

        assertNoTemplateRenderingError();
        assertThat(page.locator("body")).containsText(MANAGE_PARTICIPANTS);
        assertThat(page.locator("body")).containsText("student0011");
    }

    @Test
    void canCancelParticipantWizard() {
        sakai.login("instructor1");
        page.navigate(ensureCourseUrl());
        sakai.toolClick("Site Info");

        Locator addParticipants = page.locator(".sakai-tool-nav a, .sakai-tool-header__actions a, .navIntraTool a")
            .filter(new Locator.FilterOptions().setHasText(ADD_PARTICIPANTS))
            .first();
        addParticipants.click(new Locator.ClickOptions().setForce(true));
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);

        page.locator("#participant-helper button")
            .filter(new Locator.FilterOptions().setHasText(CANCEL))
            .click();
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);

        assertThat(page.locator("body")).containsText(SITE_INFO);
    }

    private String ensureCourseUrl() {
        if (sakaiUrl == null || sakaiUrl.isBlank()) {
            sakaiUrl = sakai.createProject("instructor1", List.of("sakai\\.announcements"));
        }
        return sakaiUrl;
    }

    private void assertNoTemplateRenderingError() {
        String bodyText = page.locator("body").textContent();
        Pattern templateError = Pattern.compile(
            "TemplateProcessingException|TemplateOutputException|An error happened during template rendering",
            Pattern.CASE_INSENSITIVE
        );
        assertFalse(templateError.matcher(bodyText == null ? "" : bodyText).find(), "Manage Groups rendered a Thymeleaf error");
    }
}
