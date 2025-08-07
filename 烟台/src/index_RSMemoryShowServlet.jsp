<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page
        import="basic.BasicStringUtil,htmlTreeMgr.dTreeControl,httpvardefine.RequestDefine,rsmemory.json.miniui.MiniBindEbsUtil,java.net.URLEncoder" %>

<%

    /**
     为兼容老系统中绝大部分写法需要留着该jsp，目前仅仅作为一个中转过渡枢纽
     **/

    try {
        System.out.println("----------------------------------走的000000000000000000000000000000000000000");
        String showContent = (String) request.getAttribute(RequestDefine.ShowFileName);

        String treecontrol = (String) request.getParameter("treecontrol");

        String includefile = (String) request.getParameter("includefile");
        includefile = BasicStringUtil.isNull(includefile, (String) request.getAttribute("showincludefile"));
//        System.out.println("showContent======================" + showContent);
//        System.out.println("treecontrol======================" + treecontrol);
//        System.out.println("includefile======================" + includefile);

        if (BasicStringUtil.isNotNullString(showContent)) {
            // fileShowServlet.jsp用不着删了
            // showContent尾缀小写本来应限制在.doc, .xls, .pdf这三种范围中，但估计也不会有超出
            System.out.println("----------------------------------走的1111111111111111111111111:");
            System.out.println("showContent======================" + showContent);
            // 1、请求文件
            response.sendRedirect(showContent);
        } else if (BasicStringUtil.isNotNullString(treecontrol)) {
            // 2、treecontrol不为空就重定向跳转到2U页面
            System.out.println("----------------------------------走的22222222222222222222222222222222222222:");

            dTreeControl.getTreeControlOtherMap(request);
            String initialUrl = request.getRequestURI().toString() + "?" + request.getQueryString();

            String twoUrl = "rsmemoryDefault2U.jsp?initialUrl=" + URLEncoder.encode(initialUrl, "UTF-8");
            response.sendRedirect(twoUrl);

        } else if (BasicStringUtil.isNullString(includefile)) {
            System.out.println("----------------------------------走的33333333333333333333333333333333332:");
            // 3、includefile为空就转发跳转到memory页面
            String memoryPage = BasicStringUtil.isNull(MiniBindEbsUtil.getRSMemoryCustomPage(request), "rsmemoryGrid.jsp");
            request.getRequestDispatcher(memoryPage).forward(request, response);

        } else {

            // 4、否则走向includefile指向的地址
            if (includefile.endsWith(".jsp")) {
                System.out.println("----------------------------------4444444444444444444444444444444444444444444444444:");
                // 转发
                request.getRequestDispatcher(includefile).forward(request, response);
            } else if (includefile.contains("http") && !includefile.contains(":8080") && !includefile.contains(":8088") && !includefile.contains(":8081")) {
				System.out.println("----------------------------------555555555555555555555555555555555555555555555555555555555");

//				return;
				request.getRequestDispatcher("error.html").forward(request, response);

            } else {
				System.out.println("----------------------------------666666666666666666666666666666666666666666666666666666666");

				response.sendRedirect(includefile + "?" + request.getQueryString().replace("includefile=" + includefile, ""));
            }


        }

        return;
    } catch (Exception e) {
        e.printStackTrace();
    }
%>
