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
package org.sakaiproject.lessonbuildertool.tool.beans;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.sakaiproject.lessonbuildertool.SimplePage;
import org.sakaiproject.lessonbuildertool.SimplePageItem;
import org.sakaiproject.lessonbuildertool.SimplePageItemImpl;

public class SimplePageBeanItemGroupsTest {

	private SimplePageBean bean;

	@Before
	public void setUp() {
		bean = new SimplePageBean() {
			@Override
			public SimplePage getCurrentPage() {
				return null;
			}

			@Override
			public boolean isStudentPage(SimplePage page) {
				return false;
			}
		};
	}

	@Test
	public void setItemGroupsPersistsGroupsForResourceFolder() {
		SimplePageItem item = new SimplePageItemImpl();
		item.setType(SimplePageItem.RESOURCE_FOLDER);
		item.setSakaiId("");

		List<String> previous = bean.setItemGroups(item, new String[] { "group-a", "group-b" });

		assertNull(previous);
		assertEquals("group-a,group-b", item.getGroups());
	}
}
