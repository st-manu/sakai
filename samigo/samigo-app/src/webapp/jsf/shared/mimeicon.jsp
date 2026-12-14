<%--
***********************************************************************************
*
* Copyright (c) 2019 Apereo Foundation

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
<%-- Application Extensions --%>
<h:panelGroup rendered="#{attach.mimeType == 'application/mac-binhex40'}" styleClass="si-file-earmark"></h:panelGroup>
<h:panelGroup rendered="#{attach.mimeType == 'application/mathematica'}" styleClass="si-file-earmark"></h:panelGroup>
<h:panelGroup rendered="#{attach.mimeType == 'application/postscript'}" styleClass="si-file-earmark"></h:panelGroup>
<h:panelGroup rendered="#{attach.mimeType == 'application/x-stuffit'}" styleClass="si-file-earmark"></h:panelGroup>
<h:panelGroup rendered="#{attach.mimeType == 'application/octet-stream'}" styleClass="si-file-earmark"></h:panelGroup>
<h:panelGroup rendered="#{attach.mimeType == 'application/pdf'}" styleClass="si-file-earmark-pdf"></h:panelGroup>
<h:panelGroup rendered="#{attach.mimeType == 'application/msword'}" styleClass="si-file-earmark-word"></h:panelGroup>
<h:panelGroup rendered="#{attach.mimeType == 'application/vnd.openxmlformats-officedocument.wordprocessingml.document'}" styleClass="si-file-earmark-word"></h:panelGroup>
<h:panelGroup rendered="#{attach.mimeType == 'application/vnd.ms-excel'}" styleClass="si-file-earmark-excel"></h:panelGroup>
<h:panelGroup rendered="#{attach.mimeType == 'application/vnd.ms-powerpoint'}" styleClass="si-file-earmark-ppt"></h:panelGroup>
<h:panelGroup rendered="#{attach.mimeType == 'application/xhtml+xml'}" styleClass="si-file-earmark-code"></h:panelGroup>
<h:panelGroup rendered="#{attach.mimeType == 'application/xml'}" styleClass="si-file-earmark-code"></h:panelGroup>
<h:panelGroup rendered="#{attach.mimeType == 'application/xml-dtd'}" styleClass="si-file-earmark-code"></h:panelGroup>
<h:panelGroup rendered="#{attach.mimeType == 'application/zip'}" styleClass="si-file-earmark-zip"></h:panelGroup>
<%-- Audio Extensions --%>
<h:panelGroup rendered="#{attach.mimeType == 'audio/basic'}" styleClass="si-file-earmark-audio"></h:panelGroup>
<h:panelGroup rendered="#{attach.mimeType == 'audio/mpeg'}" styleClass="si-file-earmark-audio"></h:panelGroup>
<h:panelGroup rendered="#{attach.mimeType == 'audio/x-wav'}" styleClass="si-file-earmark-audio"></h:panelGroup>
<h:panelGroup rendered="#{attach.mimeType == 'audio/x-mpegurl'}" styleClass="si-file-earmark-audio"></h:panelGroup>
<%-- Image Extensions --%>
<h:panelGroup rendered="#{attach.mimeType == 'image/vnd.djvu'}" styleClass="si-file-image"></h:panelGroup>
<h:panelGroup rendered="#{attach.mimeType == 'image/bmp'}" styleClass="si-file-image"></h:panelGroup>
<h:panelGroup rendered="#{attach.mimeType == 'image/gif'}" styleClass="si-file-image"></h:panelGroup>
<h:panelGroup rendered="#{attach.mimeType == 'image/jpeg'}" styleClass="si-file-image"></h:panelGroup>
<h:panelGroup rendered="#{attach.mimeType == 'image/tiff'}" styleClass="si-file-image"></h:panelGroup>
<h:panelGroup rendered="#{attach.mimeType == 'image/png'}" styleClass="si-file-image"></h:panelGroup>
<%-- Text Extensions --%>
<h:panelGroup rendered="#{attach.mimeType == 'text/html'}" styleClass="si-file-earmark-code"></h:panelGroup>
<h:panelGroup rendered="#{attach.mimeType == 'text/url'}" styleClass="si-file-earmark-code"></h:panelGroup>
<h:panelGroup rendered="#{attach.mimeType == 'text/plain'}" styleClass="si-file-text"></h:panelGroup>
<h:panelGroup rendered="#{attach.mimeType == 'text/xml'}" styleClass="si-file-text"></h:panelGroup>
<%-- Video Extensions --%>
<h:panelGroup rendered="#{attach.mimeType == 'video/mpeg'}" styleClass="si-file-earmark-video"></h:panelGroup>
<h:panelGroup rendered="#{attach.mimeType == 'video/quicktime'}" styleClass="si-file-earmark-video"></h:panelGroup>

