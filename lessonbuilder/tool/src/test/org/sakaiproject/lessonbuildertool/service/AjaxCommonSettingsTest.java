/**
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
package org.sakaiproject.lessonbuildertool.service;

import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;

import org.junit.Before;
import org.junit.Test;
import org.sakaiproject.lessonbuildertool.SimplePage;
import org.sakaiproject.lessonbuildertool.SimplePageItem;
import org.sakaiproject.lessonbuildertool.model.SimplePageToolDao;

public class AjaxCommonSettingsTest {

	private SimplePageToolDao dao;
	private LessonsAccess lessonsAccess;
	private SimplePageItem item;
	private SimplePage page;

	@Before
	public void setUp() throws Exception {
		dao = mock(SimplePageToolDao.class);
		lessonsAccess = mock(LessonsAccess.class);
		item = mock(SimplePageItem.class);
		page = mock(SimplePage.class);

		setStatic("simplePageToolDao", dao);
		setStatic("lessonsAccess", lessonsAccess);

		when(dao.findItem(42L)).thenReturn(item);
		when(item.getPageId()).thenReturn(7L);
		when(dao.getPage(7L)).thenReturn(page);
		when(page.getSiteId()).thenReturn("site-1");
	}

	@Test
	public void updateCommonSettingsRejectsNullItemId() {
		assertNull(AjaxServer.updateCommonSettings(null, "true", "true", null, "token"));
		verify(dao, never()).quickUpdate(item);
	}

	@Test
	public void updateCommonSettingsRejectsWhenUserCannotEdit() {
		when(lessonsAccess.canEditPage(eq("site-1"), eq(page))).thenReturn(false);
		assertNull(AjaxServer.updateCommonSettings("42", "true", "false", new String[] {"g1"}, "token"));
		verify(dao, never()).quickUpdate(item);
	}

	@Test
	public void updateCommonSettingsRejectsInvalidItemId() {
		when(dao.findItem(99L)).thenThrow(new RuntimeException("missing"));
		assertNull(AjaxServer.updateCommonSettings("99", "true", "false", null, "token"));
	}

	private static void setStatic(String fieldName, Object value) throws Exception {
		Field field = AjaxServer.class.getDeclaredField(fieldName);
		field.setAccessible(true);
		field.set(null, value);
	}
}
