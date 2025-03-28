package rsmemory.json.miniui;

import basic.BasicStringUtil;
import menuMgr.menuBuildMgr;
import menuMgr.menuItem;
import menuMgr.menuSubItem;
import menuMgr.menuUserMgr;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 获取左侧各层级所有菜单数据
 * 
 * @author LiuXin
 * AjaxTreeJsonAction
 * 2018年8月1日
 */
public class GetMenus implements AjaxJsonInterface
{
	Logger log = Logger.getLogger(GetMenus.class);

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public boolean ajaxExecute(AjaxJsonActionItem ajax, HttpServletRequest request, RSMemoryMgr rsMgr)
	{
		if (menuBuildMgr.vcMenuModelMgr.size() < 1)
		{
			log.error("menuBuildMgr.vcMenuModelMgr.size() : " + menuBuildMgr.vcMenuModelMgr.size());
		}

		HttpSession session = request.getSession();

		// 获取所有菜单

		List<Map<String, Object>> resList = new ArrayList<Map<String, Object>>();
		Map<String, Object> item1 = null;
		Map<String, Object> item2 = null;
		Map<String, Object> item3 = null;
		for (int i = 0; i < menuBuildMgr.vcMenuModelMgr.size(); i++)
		{
			menuBuildMgr level1Menu = (menuBuildMgr) menuBuildMgr.vcMenuModelMgr.get(i);
			
			// 如果无权限，直接跳过
			if (!checkPermission(session, level1Menu.getModelUserRight()))
			{
				continue;
			}

			item1 = new HashMap<String, Object>();
			resList.add(item1);

			item1.put("id", BasicStringUtil.subString(level1Menu.getId(), 4, 10));
			item1.put("iconCls", level1Menu.getImagePath());
			item1.put("text", level1Menu.getModelName());
			item1.put("open", false);
			item1.put("level", 1);
			if (level1Menu.menuVector.size() > 0)
			{
				item1.put("children", new ArrayList<Map<String, Object>>());

				for (int j = 0; j < level1Menu.menuVector.size(); j++)
				{
					menuItem level2Menu = (menuItem) level1Menu.menuVector.get(j);

					// 如果无权限，直接跳过
					if (!checkPermission(session, level2Menu.getUserRight()))
					{
						continue;
					}

					item2 = new HashMap<String, Object>();
					((ArrayList) item1.get("children")).add(item2);

					item2.put("id", BasicStringUtil.subString(level2Menu.getId(), 4, 10));
					item2.put("iconCls", level2Menu.getImagePath());
					item2.put("text", level2Menu.getMenuName());
					item2.put("open", level2Menu.getIsDefaultOpen());
					item2.put("level", 2);
					if (level2Menu.subMenuVector.size() > 0)
					{
						item2.put("children", new ArrayList<Map<String, Object>>());

						for (int k = 0; k < level2Menu.subMenuVector.size(); k++)
						{
							menuSubItem level3Menu = (menuSubItem) level2Menu.subMenuVector.get(k);

							// 如果无权限，直接跳过
							if (!checkPermission(session, level3Menu.getUserRight()))
							{
								continue;
							}

							item3 = new HashMap<String, Object>();
							((ArrayList) item2.get("children")).add(item3);

							item3.put("id", BasicStringUtil.subString(level3Menu.getId(), 4, 10));
							item3.put("iconCls", level3Menu.getImagePath());
							item3.put("text", level3Menu.getMenuName());
							item3.put("open", false);
							item3.put("level", 3);
							item3.put("url", appendContentPathForUrl(request, level3Menu.getClickHref()));
						}
					}
					else
					{
						item2.put("url", appendContentPathForUrl(request, level2Menu.getClickHref()));
					}
				}

				// 用于为每个模块(一级菜单)展示流程图html页面
				if (BasicStringUtil.isNotNullString(level1Menu.getClickHref()) 
						&& level1Menu.getClickHref().trim().endsWith(".html"))
				{
					item1.put("url", appendContentPathForUrl(request, level1Menu.getClickHref()));
				}
			}
			else
			{
				item1.put("url", appendContentPathForUrl(request, level1Menu.getClickHref()));
			}

		}

		ajax.setAjaxReturnList(resList);

		return true;
	}

	
	/**
	 * 检查当前用户是否具有指定的权限
	 * 
	 * @param session
	 * @param permissionCode 权限码(XML中写的resourcesCode)
	 * @return
	 */
	private boolean checkPermission (HttpSession session, String permissionCode)
	{
		if (BasicStringUtil.isNotNullString(permissionCode) && !menuUserMgr.isHaveManyRight(session, permissionCode))
		{
			return false;
		}

		return true;
	}
	
	/**
	 * 给菜单URL上追加一个contextPath
	 * 
	 * @param request
	 * @param url
	 * @return
	 */
	private String appendContentPathForUrl(HttpServletRequest request, String url)
	{
		if (BasicStringUtil.isNotNullString(url))
		{
			url = request.getContextPath() + url;
		}

		return url;
	}
}
