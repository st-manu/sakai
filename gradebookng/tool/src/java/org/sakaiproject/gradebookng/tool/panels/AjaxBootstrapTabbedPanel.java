/**
 * Copyright (c) 2003-2016 The Apereo Foundation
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
package org.sakaiproject.gradebookng.tool.panels;

import java.util.List;

import org.apache.wicket.AttributeModifier;
import org.apache.wicket.extensions.ajax.markup.html.tabs.AjaxTabbedPanel;
import org.apache.wicket.extensions.markup.html.tabs.ITab;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.model.IModel;

public class AjaxBootstrapTabbedPanel<T extends ITab> extends AjaxTabbedPanel<T> {

	private static final long serialVersionUID = 1L;

	public AjaxBootstrapTabbedPanel(final String id, final List<T> tabs) {
		super(id, tabs);
	}

	public AjaxBootstrapTabbedPanel(final String id, final List<T> tabs, final IModel<Integer> model) {
		super(id, tabs, model);
	}

	@Override
	protected void onInitialize() {
		super.onInitialize();

		add(new WebMarkupContainer("previewNotice") {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isVisible() {
				return getSelectedTab() > 0;
			}
		});
	}

	@Override
	protected String getTabContainerCssClass() {
		return "sakai-segmented-control";
	}

	@Override
	protected WebMarkupContainer newLink(final String linkId, final int index) {
		final WebMarkupContainer link = super.newLink(linkId, index);
		final boolean selected = index == getSelectedTab();
		link.add(new AttributeModifier("aria-selected", selected));
		link.add(new AttributeModifier("tabindex", selected ? "0" : "-1"));
		return link;
	}
}