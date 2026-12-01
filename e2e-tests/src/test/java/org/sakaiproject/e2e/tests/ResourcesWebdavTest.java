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
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.sakaiproject.e2e.support.SakaiUiTestBase;

class ResourcesWebdavTest extends SakaiUiTestBase {

    @Test
    void webdavGuidanceUsesToolNavTabs() {
        sakai.login("instructor1");
        String siteUrl = sakai.createFreshCourse("instructor1", List.of("sakai\\.resources"));
        page.navigate(siteUrl);
        sakai.toolClick("Resources");
        page.waitForLoadState(LoadState.NETWORKIDLE);

        page.locator(".sakai-tool-header__more > summary").click();
        page.locator(".sakai-overflow-menu__panel").getByRole(AriaRole.LINK,
                new Locator.GetByRoleOptions().setName("Transfer Files").setExact(true)).click();
        page.waitForLoadState(LoadState.NETWORKIDLE);

        assertThat(page.locator(".sakai-resources__dav")).isVisible();
        assertThat(page.locator(".sakai-resources__dav iframe")).hasCount(0);
        assertThat(page.locator(".sakai-resources__dav img")).hasCount(0);
        assertThat(page.locator("#resources-dav-tabs [role='tab']")).hasCount(4);

        Locator macTab = page.locator("#dav-tab-mac");
        macTab.click();
        assertThat(macTab).hasAttribute("aria-selected", "true");
        assertThat(page.locator("#dav-panel-mac")).isVisible();
        assertThat(page.locator("#dav-panel-windows")).isHidden();

        macTab.press("ArrowRight");
        assertThat(page.locator("#resources-dav-tabs [aria-selected='true']")).hasText("Linux");
    }
}
