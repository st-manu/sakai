/**
 * Copyright (c) 2003-2018 The Apereo Foundation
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
package org.sakaiproject.site.tool;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.sakaiproject.cheftool.Context;
import org.sakaiproject.cheftool.RunData;
import org.sakaiproject.cheftool.VelocityPortlet;
import org.sakaiproject.cheftool.api.Menu;
import org.sakaiproject.cheftool.menu.MenuEntry;
import org.sakaiproject.cheftool.menu.MenuImpl;
import org.sakaiproject.component.cover.ComponentManager;
import org.sakaiproject.component.cover.ServerConfigurationService;
import org.sakaiproject.entity.api.ResourceProperties;
import org.sakaiproject.event.api.SessionState;
import org.sakaiproject.site.api.Site;
import org.sakaiproject.site.api.SitePage;
import org.sakaiproject.site.api.SiteService;
import org.sakaiproject.site.api.SiteService.SelectionType;
import org.sakaiproject.site.api.SiteService.SortType;
import org.sakaiproject.site.util.SiteConstants;
import org.sakaiproject.site.util.SiteTypeUtil;
import org.sakaiproject.sitemanage.api.SiteTypeProvider;
import org.sakaiproject.tool.api.ToolManager;
import org.sakaiproject.util.ResourceLoader;

/**
 * Contains all necessary information to build the menu bar for Site Info pages.
 * Also now implements current tab highlighting.
 * 
 * @author bjones86
 */
public class MenuBuilder
{
    private static final SiteService SS = (SiteService) ComponentManager.get( SiteService.class );
    private static final ToolManager TM = (ToolManager) ComponentManager.get( ToolManager.class );

    public static final String CONTEXT_SITE_INFO_NAV_GROUPS = "siteInfoNavGroups";
    public static final String CONTEXT_SITE_INFO_NAV_LABEL = "siteInfoNavLabel";

    /**
     * Enumerate the possible choices in the Site Info menu bar.
     */
    public enum SiteInfoActiveTab
    {
        SITE_INFO,
        EDIT_SITE_INFO,
        MANAGE_TOOLS,
        TOOL_ORDER,
        DATE_MANAGER,
        ADD_PARTICIPANTS,
        EDIT_CLASS_ROSTERS,
        MANAGE_PARTICIPANTS,
        MANAGE_GROUPS,
        LINK_TO_PARENT_SITE,
        EXTERNAL_TOOLS,
        MANAGE_ACCESS,
        DUPLICATE_SITE,
        IMPORT_FROM_SITE,
        IMPORT_FROM_ARCHIVE,
        USER_AUDIT_LOG,
        MANAGE_OVERVIEW
    }

    /**
     * Enumerate the possible choices in the Membership menu bar
     */
    public enum MembershipActiveTab
    {
        CURRENT_SITES,
        OFFICIAL_ENROLMENTS,
        JOINABLE_SITES
    }

    /**
     * Build the menu items for Membership.
     * If the menu contains entries at the end of the routine, it will be added to the context under the parameter named "menu".
     * 
     * @param portlet
     * @param data
     * @param state
     * @param context
     * @param rl
     * @param activeTab
     */
    public static void buildMenuForMembership( VelocityPortlet portlet, RunData data, SessionState state, Context context, ResourceLoader rl, MembershipActiveTab activeTab )
    {
        Menu menu = new MenuImpl( portlet, data, (String) state.getAttribute( SiteAction.STATE_ACTION ) );

        // Current sites
        menu.add( buildMenuEntry( rl.getString( "mb.cursit" ), "doGoto_unjoinable", activeTab.equals( MembershipActiveTab.CURRENT_SITES ) ) );

        // Official course enrolments
        boolean courseManagementEnabled = ServerConfigurationService.getBoolean( SiteConstants.SAK_PROP_CM_IMPLEMENTED, SiteConstants.SAK_PROP_CM_IMPLEMENTED_DEFAULT );
        if (courseManagementEnabled)
        {
            menu.add( buildMenuEntry( rl.getString( "mb.enrolments"), "doGoto_enrolments", activeTab.equals( MembershipActiveTab.OFFICIAL_ENROLMENTS ) ) );
        }

        // Joinable sites
        menu.add( buildMenuEntry( rl.getString( "mb.joisit" ), "doGoto_joinable", activeTab.equals( MembershipActiveTab.JOINABLE_SITES ) ) );

        // Add the menu to the context if it's not empty
        addMenuToContext( menu, context );
    }

    /**
     * Build the menu items for Site Browser.
     * No active tab support here, as there is only ever one tab which is never active ("Search").
     * 
     * @param portlet
     * @param data
     * @param state
     * @param context
     * @param rl
     * @return
     */
    public static Menu buildMenuForSiteBrowser( VelocityPortlet portlet, RunData data, SessionState state, Context context, ResourceLoader rl )
    {
        Menu menu = new MenuImpl( portlet, data, (String) state.getAttribute( SiteAction.STATE_ACTION ) );

        // Search
        menu.add( buildMenuEntry( rl.getString( "list.search" ), "doShow_simple_search", false) );

        return menu;
    }

    /**
     * Build the menu items for Worksite Setup, taking into account permissions.
     * No active tab support here, as there is only ever one tab which is never active ("New").
     * If the menu contains entries at the end of the routine, it will be added to the context under the parameter named "menu".
     * 
     * @param portlet
     * @param data
     * @param state
     * @param context
     * @param rl
     */
    public static void buildMenuForWorksiteSetup( VelocityPortlet portlet, RunData data, SessionState state, Context context, ResourceLoader rl )
    {
        Menu menu = new MenuImpl( portlet, data, (String) state.getAttribute( SiteAction.STATE_ACTION ) );

        // Site List
        menu.add( buildMenuEntry( rl.getString( "java.siteList" ), "", true ) );

        // SAK-22438 if user can add one of these site types then they can see the link to add a new site
        if( SS.allowAddCourseSite() || SS.allowAddProjectSite() )
        {
            menu.add( buildMenuEntry( rl.getString( "java.new" ), "doNew_site", false ) );
        }

        // Add the menu to the context if it's not empty
        addMenuToContext( menu, context );
    }

    /**
     * Build the menu items for the given SiteInfoActiveTab, taking into account sakai.properties and permissions.
     * If the menu contains entries at the end of the routine, it will be added to the context under the parameter named "menu".
     * Also puts grouped A1 destinations into {@link #CONTEXT_SITE_INFO_NAV_GROUPS}.
     * 
     * @param portlet
     * @param data
     * @param state
     * @param context
     * @param site
     * @param rl
     * @param siteTypeProvider
     * @param activeTab
     */
    public static void buildMenuForSiteInfo( VelocityPortlet portlet, RunData data, SessionState state, Context context, Site site, ResourceLoader rl,
                                                        SiteTypeProvider siteTypeProvider, SiteInfoActiveTab activeTab )
    {
        ResourceProperties siteProperties = site.getProperties();
        String siteType = site.getType();
        String siteID = site.getId();

        boolean isMyWorkspace = SiteAction.isSiteMyWorkspace( site );
        boolean allowUpdateSite = SS.allowUpdateSite( siteID );
        boolean allowViewRoster = SS.allowViewRoster( siteID );
        boolean allowUpdateSiteMembership = SS.allowUpdateSiteMembership( siteID );
        boolean allowUpdateGroupMembership = SS.allowUpdateGroupMembership( siteID );

        Menu menu = new MenuImpl( portlet, data, (String) state.getAttribute( SiteAction.STATE_ACTION ) );

        List<MenuEntry> siteGroup = new ArrayList<>();
        List<MenuEntry> toolsGroup = new ArrayList<>();
        List<MenuEntry> peopleGroup = new ArrayList<>();
        List<MenuEntry> accessGroup = new ArrayList<>();

        if( !isMyWorkspace )
        {
            siteGroup.add( addEntry( menu, rl.getString( "sinfo.other" ), "doMenu_siteInfo", activeTab.equals( SiteInfoActiveTab.SITE_INFO ) ) );
        }

        if( allowUpdateSite )
        {
            if( !isMyWorkspace )
            {
                siteGroup.add( addEntry( menu, rl.getString( "java.editsite" ), "doMenu_edit_site_info", activeTab.equals( SiteInfoActiveTab.EDIT_SITE_INFO ) ) );
            }

            toolsGroup.add( addEntry( menu, rl.getString( "java.edittools" ), "doMenu_edit_site_tools", activeTab.equals( SiteInfoActiveTab.MANAGE_TOOLS ) ) );

            if( !TM.isStealthed("sakai-site-pageorder-helper" ) )
            {
                if( SiteAction.isPageOrderAllowed( siteType, siteProperties.getProperty( SiteConstants.SITE_PROPERTY_OVERRIDE_HIDE_PAGEORDER_SITE_TYPES ) ) )
                {
                    toolsGroup.add( addEntry( menu, rl.getString( "java.orderpages" ), "doPageOrderHelper", activeTab.equals( SiteInfoActiveTab.TOOL_ORDER ) ) );
                }
            }

            toolsGroup.add( addEntry( menu, rl.getString( "java.datemanager" ), "doDateManagerHelper", activeTab.equals( SiteInfoActiveTab.DATE_MANAGER ) ) );
        }

        if( allowUpdateSiteMembership && !isMyWorkspace && !TM.isStealthed( SiteAction.getAddUserHelper( site ) ) )
        {
            peopleGroup.add( addEntry( menu, rl.getString( "java.addp" ), "doParticipantHelper", activeTab.equals( SiteInfoActiveTab.ADD_PARTICIPANTS ) ) );
        }

        if( allowViewRoster && !isMyWorkspace )
        {
            peopleGroup.add( addEntry( menu, rl.getString( "java.manageParticipants" ), "doMenu_siteInfo_manageParticipants", activeTab.equals( SiteInfoActiveTab.MANAGE_PARTICIPANTS ) ) );
        }

        if( allowUpdateSiteMembership && !isMyWorkspace )
        {
            boolean allowEditRosterEnabled = ServerConfigurationService.getBoolean( SiteConstants.SAK_PROP_SITE_SETUP_ALLOW_EDIT_ROSTER, SiteConstants.SAK_PROP_SITE_SETUP_ALLOW_EDIT_ROSTER_DEFAULT );
            SiteTypeUtil siteTypeUtil = new SiteTypeUtil(SS, ServerConfigurationService.getInstance());
            if( allowEditRosterEnabled && siteType != null && siteTypeUtil.isCourseSite( siteType ) )
            {
                peopleGroup.add( addEntry( menu, rl.getString( "java.editc" ), "doMenu_siteInfo_editClass", activeTab.equals( SiteInfoActiveTab.EDIT_CLASS_ROSTERS ) ) );
            }
        }

        if( allowUpdateGroupMembership )
        {
            boolean groupSupportEnabled = ServerConfigurationService.getBoolean( SiteAction.SAK_PROP_SITE_SETUP_GROUP_SUPPORT, SiteAction.SAK_PROP_SITE_SETUP_GROUP_SUPPORT_DEFAULT );
            if( !isMyWorkspace && groupSupportEnabled ) {
                peopleGroup.add( addEntry( menu, rl.getString( "java.group" ), "doManageGroupHelper", activeTab.equals( SiteInfoActiveTab.MANAGE_GROUPS ) ) );
            }
        }

        if( allowUpdateSite && !isMyWorkspace )
        {
            if( !TM.isStealthed( "sakai-site-manage-link-helper" ) )
            {
                accessGroup.add( addEntry( menu, rl.getString( "java.link" ), "doLinkHelper", activeTab.equals( SiteInfoActiveTab.LINK_TO_PARENT_SITE ) ) );
            }

            if( !TM.isStealthed( "sakai.lti.admin.helper" ) )
            {
                toolsGroup.add( addEntry( menu, rl.getString( "java.external" ), "doExternalHelper", activeTab.equals( SiteInfoActiveTab.EXTERNAL_TOOLS ) ) );
            }

            List<String> providedSiteTypes = siteTypeProvider.getTypes();
            boolean isProvidedType = false;
            if( siteType != null && providedSiteTypes.contains( siteType ) )
            {
                isProvidedType = true;
            }

            if( !isProvidedType )
            {
                accessGroup.add( addEntry( menu, rl.getString( "java.siteaccess" ), "doMenu_edit_site_access", activeTab.equals( SiteInfoActiveTab.MANAGE_ACCESS ) ) );

                boolean duplicateSiteEnabled = ServerConfigurationService.getBoolean( SiteConstants.SAK_PROP_ALLOW_DUPLICATE_SITE, SiteConstants.SAK_PROP_ALLOW_DUPLICATE_SITE_DEFAULT );
                if( SS.allowAddSite( null ) && duplicateSiteEnabled )
                {
                    accessGroup.add( addEntry( menu, rl.getString( "java.duplicate" ), "doMenu_siteInfo_duplicate", activeTab.equals( SiteInfoActiveTab.DUPLICATE_SITE ) ) );
                }

                List<Site> updatableSites = SS.getSites( SelectionType.UPDATE, null, null, null, SortType.TITLE_ASC, null );
                if( updatableSites.size() > 0 )
                {
                    String action = ServerConfigurationService.getBoolean( SiteConstants.SAK_PROP_CLEAN_IMPORT_SITE, SiteConstants.SAK_PROP_CLEAN_IMPORT_SITE_DEFAULT )
                                    ? "doMenu_siteInfo_importSelection" : "doMenu_siteInfo_import";

                    accessGroup.add( addEntry( menu, rl.getString( "java.import" ), action, activeTab.equals( SiteInfoActiveTab.IMPORT_FROM_SITE ) ) );

                    boolean importFromFileEnabled = ServerConfigurationService.getBoolean( SiteConstants.SAK_PROP_SITE_SETUP_IMPORT_FILE, SiteConstants.SAK_PROP_SITE_SETUP_IMPORT_FILE_DEFAULT );
                    if( importFromFileEnabled )
                    {
                        accessGroup.add( addEntry( menu, rl.getString( "java.importFile" ), "doAttachmentsMtrlFrmFile", activeTab.equals( SiteInfoActiveTab.IMPORT_FROM_ARCHIVE ) ) );
                    }
                }
            }

            boolean eventLogEnabled = ServerConfigurationService.getBoolean( SiteConstants.SAK_PROP_DISPLAY_USER_AUDIT_LOG, SiteConstants.SAK_PROP_DISPLAY_USER_AUDIT_LOG_DEFAULT );
            if( !TM.isStealthed( "sakai.useraudit" ) && eventLogEnabled )
            {
                accessGroup.add( addEntry( menu, rl.getString( "java.userAuditEventLog" ), "doUserAuditEventLog", activeTab.equals( SiteInfoActiveTab.USER_AUDIT_LOG ) ) );
            }
        }

        if( allowUpdateSite )
        {
            List<SitePage> pages = site.getPages();
            for( SitePage page : pages )
            {
                if( page.isHomePage() )
                {
                    siteGroup.add( addEntry( menu, rl.getString( "manage.overview" ), "doManageOverview", activeTab.equals( SiteInfoActiveTab.MANAGE_OVERVIEW ) ) );
                    break;
                }
            }
        }

        Map<String, List<MenuEntry>> navGroups = new LinkedHashMap<>();
        if( !siteGroup.isEmpty() )
        {
            navGroups.put( rl.getString( "nav.group.site" ), siteGroup );
        }
        if( !toolsGroup.isEmpty() )
        {
            navGroups.put( rl.getString( "nav.group.tools" ), toolsGroup );
        }
        if( !peopleGroup.isEmpty() )
        {
            navGroups.put( rl.getString( "nav.group.people" ), peopleGroup );
        }
        if( !accessGroup.isEmpty() )
        {
            navGroups.put( rl.getString( "nav.group.access" ), accessGroup );
        }
        if( !navGroups.isEmpty() )
        {
            context.put( CONTEXT_SITE_INFO_NAV_GROUPS, navGroups );
            context.put( CONTEXT_SITE_INFO_NAV_LABEL, rl.getString( "nav.sections" ) );
        }

        addMenuToContext( menu, context );
    }

    private static MenuEntry addEntry( Menu menu, String title, String action, boolean isCurrent )
    {
        MenuEntry entry = buildMenuEntry( title, action, isCurrent );
        menu.add( entry );
        return entry;
    }

    /**
     * Utility method to build a {@link MenuItem} for the given values
     * 
     * @param title the title of the {@link MenuItem} (the text that appears in the UI for the tab)
     * @param action the action of the {@link MenuItem} (the method in SiteAction this tab calls when clicked)
     * @param isCurrent true if this {@link MenuItem} is the currently selected tab; false otherwise
     * @return the built {@link MenuItem}
     */
    private static MenuEntry buildMenuEntry( String title, String action, boolean isCurrent )
    {
        MenuEntry entry = new MenuEntry( title, action );
        entry.setIsCurrent( isCurrent );
        return entry;
    }

    /**
     * Utility method to add the menu to the context under the parameter name "menu", only if the menu contains items.
     *
     * @param menu the {@link Menu} to add to the context if not empty
     * @param context the {@link Context} to add the menu to
     */
    public static void addMenuToContext( Menu menu, Context context )
    {
        if( !menu.isEmpty() )
        {
            context.put( Menu.CONTEXT_MENU, menu );
        }
    }
}
