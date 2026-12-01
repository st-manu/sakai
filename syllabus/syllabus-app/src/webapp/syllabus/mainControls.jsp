<%--
***********************************************************************************
*
* Copyright (c) 2020 Apereo Foundation
* Licensed under the Educational Community License, Version 2.0 (the "License");
* you may not use this file except in compliance with the License.
* You may obtain a copy of the License at
*             http://opensource.org/licenses/ecl2
* Unless required by applicable law or agreed to in writing, software
* distributed under the License is distributed on an "AS IS" BASIS,
* WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
* See the License for the specific language governing permissions and
* limitations under the License.
*
**********************************************************************************/
--%>
<h:panelGroup>
  <button class="button" id="expandLink" onclick="return false;">
    <span class="si si-expand" aria-hidden="true"></span>
    <h:outputText value="#{msgs.expandAll}"/>
  </button>
  <button class="button" id="collapseLink" onclick="return false;" style="display:none;">
    <span class="si si-compress" aria-hidden="true"></span>
    <h:outputText value="#{msgs.collapseAll}"/>
  </button>
  <h:outputLink styleClass="button" id="print" value="javascript:printFriendly('#{SyllabusTool.printFriendlyUrl}');">
    <span class="si si-print" aria-hidden="true"></span>
    <h:outputText value="#{msgs.printView}"/>
  </h:outputLink>
</h:panelGroup>
