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
package org.sakaiproject.lessonbuildertool.util;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.sakaiproject.lessonbuildertool.tool.beans.SimplePageBean;
import org.sakaiproject.lessonbuildertool.tool.beans.SimplePageBean.GroupEntry;
import org.sakaiproject.serialization.MapperFactory;

import uk.org.ponder.messageutil.MessageLocator;
import uk.org.ponder.rsf.components.UIComponent;
import uk.org.ponder.rsf.components.UIContainer;
import uk.org.ponder.rsf.components.UIOutput;
import uk.org.ponder.rsf.components.decorators.UIFreeAttributeDecorator;

public class LessonCommonSettingsUtil {

	private static final ObjectMapper JSON_MAPPER = MapperFactory.createDefaultJsonMapper();

	private LessonCommonSettingsUtil() {
	}

	public static UIComponent makeCommonSettings(SimplePageBean simplePageBean, MessageLocator messageLocator,
			UIContainer parent, String rsfId, boolean showRequired, boolean showGroups) {

		UIOutput component = UIOutput.make(parent, rsfId);

		component.decorate(new UIFreeAttributeDecorator("prerequisite-label",
				messageLocator.getMessage("simplepage.prerequisites_label")));
		component.decorate(new UIFreeAttributeDecorator("select-groups-label",
				messageLocator.getMessage("simplepage.select-group")));
		component.decorate(new UIFreeAttributeDecorator("show-groups-label",
				messageLocator.getMessage("simplepage.edit-group")));
		component.decorate(new UIFreeAttributeDecorator("hide-groups-label",
				messageLocator.getMessage("simplepage.hide-groups")));
		if (showRequired) {
			component.decorate(new UIFreeAttributeDecorator("show-required", "show-required"));
			component.decorate(new UIFreeAttributeDecorator("required-label",
					messageLocator.getMessage("simplepage.require")));
		}

		List<GroupEntry> groups = showGroups ? simplePageBean.getCurrentGroups() : null;
		boolean hasGroups = groups != null && !groups.isEmpty();
		if (hasGroups) {
			component.decorate(new UIFreeAttributeDecorator("show-groups", "show-groups"));
			List<Map<String, String>> payload = groups.stream()
					.map(entry -> Map.of("id", entry.id, "name", entry.name))
					.toList();
			try {
				component.decorate(new UIFreeAttributeDecorator("groups", JSON_MAPPER.writeValueAsString(payload)));
			} catch (JsonProcessingException e) {
				throw new IllegalStateException("Unable to serialize lesson groups for common settings", e);
			}
		}
		return component;
	}
}
