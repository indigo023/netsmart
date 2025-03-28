<%@ page
        import="basic.*,database.*,java.util.*,UserMgr.*,html.*,rsmemory.*,storeMgr.docindex.*,storeMgr.*,systemconfig.*,httpvardefine.SessionDefine" %>
<%@ page contentType="text/html;charset=GBK" %>


<%
    String userCode = (String) session.getAttribute(SessionDefine.UserCode);
    String userId = request.getParameter("userid");
    String sysCode = request.getParameter("syscode");

    String flowcode = (String) request.getParameter("FLOW_CODE");
    String bussinesscode = (String) request.getParameter("BUSINESS_CODE");

    String ajcode = (String) request.getAttribute("ajcode");

    if (BasicStringUtil.isNullString(ajcode))
        ajcode = request.getParameter("ajcode");

    String ajDOC_PARAM = "";
    String ajOther = "";

    if (BasicStringUtil.isNotNullString(bussinesscode, flowcode)) {
        // ajcode = ajcode+"?user="+userCode+"&VIEW_MODEL=1&BUSINESS_CODE="+bussinesscode+"&FLOW_CODE="+flowcode;
        ajDOC_PARAM = "VIEW_MODEL,user,BUSINESS_CODE,FLOW_CODE";
        ajOther = "BUSINESS_CODE=" + bussinesscode + "&FLOW_CODE=" + flowcode;
    } else {
        //ajcode = ajcode+"?user="+userCode+"&VIEW_MODEL=1";
        ajDOC_PARAM = "VIEW_MODEL,user";
        ajOther = "_";
    }

    String ajname = request.getParameter("ajname");

    if (BasicStringUtil.isNullString(ajname))
        ajname = (String) request.getAttribute("ajname");

    String doctype = request.getParameter("doctype");

    String ajtype = request.getParameter("ajtype");

    if (BasicStringUtil.isNullString(ajtype))
        ajtype = (String) request.getAttribute("ajtype");

    String viewModel = "0";

    if (OracleUserSessionMgrProcedure.UserHaveManyRightProcedure(session, "ADVANCEDOCPRINT.OPERATOR")) {
        viewModel = "1";
    }

    if (BasicStringUtil.isNullString(ajname))
        ajname = "";

    if (ajname.length() > 2) {
        ajname = ajname.substring(0, 2);
    }

    if (doctype == null)
        doctype = "";

    String model = "1";
    System.out.println("scanCtaisuserCode----------------------------------------------------------------------------------------------------:" + userCode);

    Map docSvrMap = ClientConnectDocumentServerUtil.getDocumentServer(request);

    docQueryInfoManager manager = new docQueryInfoManager();
    DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
    String sql = "insert into loan_main_mark_log(AJ_CODE,USER_CODE,AJ_NAME,DO_FLAG,CREATE_TIME) values(" + "'" + ajcode + "'" + "," + "'" + userCode + "'" + "," + "'" + ajname + "'" + "," + "'10'" + ",sysdate)";
    //String sql = "insert into loan_main_mark_log(AJ_CODE,USER_CODE,AJ_NAME,DO_FLAG,CREATE_TIME) values("+"'"+ajcode+"','"+userCode+"','"+ajname+"','10',sysdate)";
    boolean result = dbTran.ExecuteUpdateOnlyoneSQL(sql);
    if (result) {
        System.out.println("新建标识成功~~~~~~~~~");
    } else {
        System.out.println("新建标识失败~~~~~~~~~");
    }


%>

<!DOCTYPE HTML>
<HTML>
<HEAD>
    <meta http-equiv="X-UA-Compatible" content="IE=9;IE=8;IE=7;IE=EDGE">
    <TITLE><%=systemConfigMgr.getConfigString("branchMgrName")%><%=systemConfigMgr.getConfigString("systemName")%>
        ——[<%=ajcode%>]-[<%=ajname%>]</TITLE>
    <!-- <OBJECT ID="scanClientOCX" WIDTH="100%" HEIGHT="100%" CLASSID="clsid:19CB0E96-A1B2-46C7-882C-4086EA8114EB"></OBJECT> -->
    <style>
        .mini-button.mini-state-default.mini-corner-all {
            width: auto !important;
            padding: 5px 4px !important;
        }

        .mini-button {
            width: 70px !important;
        }
    </style>
    <!--<script src='/miniui/scripts/boot.js'></script>-->
    <script src="./json2.js"></script>
    <script src='/miniui-script/boot.js'></script>
    <!--<script src="https://cdn.bootcdn.net/ajax/libs/axios/0.21.1/axios.min.js"></script>-->
</HEAD>

<BODY style="margin:0px;overflow: hidden;">
<div id=scanDownload style='display:none' align=center><a href='/download/setupScanocx-kunming.exe'><img
        src='/images/download.gif' align="absmiddle">下载图像显示控件</a></div>
<table height="100%" width="100%">
    <tr>
        <td align=center valign=center>
            正在打开案卷信息...
        </td>
    </tr>
</table>
<script language="javascript">
    var showModal = false;
    var winopen = null;
    var freshload = false;
    var bussinesscode = '<%=bussinesscode%>';
    var ajtype = '<%=ajtype%>';

    function closeDocument() {
        setTimeout(function () {
            if (winopen) {
                winopen.close();
            }

            window.opener = null;
            window.open('', '_self');
            window.close();
        }, 10);
    }


    //选择跳转的操作系统
    function beforeOpenDocumentByExe() {
        mini.MessageBox.buttonText['a'] = "老控件查看(OCX)";
        mini.MessageBox.buttonText['b'] = "网页版控件";
        mini.MessageBox.buttonText['c'] = "老控件查看(新)";
        mini.showMessageBox({
            title: "选择当前客户端操作系统",
            buttons: ["a", "b", "c"],
            iconCls: "mini-messagebox-question",
            width: 400,
            height: 230,
            x: "center",
            y: "center",
            html: '<p style="width: 350px;font-size: 14px;"><label style="color: gray;"><input type="checkbox" name="like" value="1" onchange="remenber(this)">记住本次选择，不再询问</label></p><p style="font-size: 12px;color: gray;">(清除浏览器缓存后可重新选择)</p>',
            callback: function (action) {
                if ('abc'.indexOf(action) > -1) {
                    if (isRemenber) {
                        getAndsetStorage(1, action);//存储
                    }
                    osType = action;
                    OpenDocumentByExe();
                }
            }
        });
    }


    //跳转到选择的操作系统
    function OpenDocumentByExe() {
		var ip = location.hostname;
        var isChrome = navigator.userAgent.toLowerCase().match(/chrome/) != null;

        //var url = 'OpenDocument://12345rrr?openType=webscanclient_old.exe&parSvrCode=&parHostAddr=&parHostPort=&parBranchCode=0491&parOpenMode=1&showPageButton=1';
        var url;
        if (osType == "a") {
            //老控件查看(OCX)
            url = './scanCtaisDocument_libo_old.jsp?ajcode=<%=ajcode%>&ftpHost='+ip+'&ftpPort=<%=docSvrMap.get("DOC_PORT")%>&UserCode=<%=userCode%>&syscode=<%=sysCode%>&FLOW_CODE=<%=flowcode%>&BUSINESS_CODE=<%=bussinesscode%>&ajtype=<%=ajtype%>&doctype=<%=doctype%>&ajname=<%=ajname%>';
             //url = './scanCtaisDocument_libo_old.jsp?ajcode=<%=ajcode%>&ftpHost=<%=docSvrMap.get("DOC_IPADDR")%>&ftpPort=<%=docSvrMap.get("DOC_PORT")%>&UserCode=<%=userCode%>&syscode=<%=sysCode%>&FLOW_CODE=<%=flowcode%>&BUSINESS_CODE=<%=bussinesscode%>&ajtype=<%=ajtype%>&doctype=<%=doctype%>&ajname=<%=ajname%>';
            //location.href = url;

            window.open(url, "_blank");
            setTimeout(function () {
                window.open('', '_self');
                window.close();
            }, 1000);

        } else if (osType == "b") {
            //网页版
            url =
                '/netsmart/controlclient/scan/index.html?VIEW_MODEL=1&ajCode=<%=ajcode%>&ftpHost=<%=docSvrMap.get("DOC_IPADDR")%>&ftpPort=<%=docSvrMap.get("DOC_PORT")%>';
            //window.open(url);
            //window.open('','_self');
            //window.close();

            caiJiTest(url);
        } else if (osType == 'c') {
            //老控件查看(新)
            url = 'OpenDocument://doc?DOC_TITLE=<%=ajname%>&parCropWin=true&TreeCheckBoxs=true&user=<%=userCode%>&DOC_PARAM=<%=ajDOC_PARAM%>&VIEW_MODEL=1&<%=ajOther%>&AJ_FLOW=2&AJ_JNXX_NO=3&parPdfViewer=2&openType=webscanclient_new.exe&parSvrCode=<%=systemConfigMgr.getConfigString("docsvrconfig.docsvrcode")%>&parHostAddr='+ip+'&parHostPort=<%=docSvrMap.get("DOC_PORT")%>&ajcode=<%=ajcode%>&parBranchCode=0491&parOpenMode=1&showPageButton=1&parCheckFileCount=true&parShowFolderFileCount=true&commitClose=false&parClientUpdate=<%=docSvrMap.get("DOC_IPADDR")%>:8080';
            //url = 'OpenDocument://doc?DOC_TITLE=<%=ajname%>&parCropWin=true&TreeCheckBoxs=true&user=<%=userCode%>&DOC_PARAM=<%=ajDOC_PARAM%>&VIEW_MODEL=1&<%=ajOther%>&AJ_FLOW=2&AJ_JNXX_NO=3&parPdfViewer=2&openType=webscanclient_new.exe&parSvrCode=<%=systemConfigMgr.getConfigString("docsvrconfig.docsvrcode")%>&parHostAddr=<%=docSvrMap.get("DOC_IPADDR")%>&parHostPort=<%=docSvrMap.get("DOC_PORT")%>&ajcode=<%=ajcode%>&parBranchCode=0491&parOpenMode=1&showPageButton=1&parCheckFileCount=true&parShowFolderFileCount=true&commitClose=false&parClientUpdate=<%=docSvrMap.get("DOC_IPADDR")%>:8080';
            winopen = window.open(url, '_blank');
            if (!isChrome && showModal) {
                var op11 = window.showModalDialog("/scandoc/showdocmessage.jsp", window, "dialogHeight:200px;dialogWidth:300px");
            } else {
                setTimeout("closeDocument()", 500);
            }
        } else {
            beforeOpenDocumentByExe();
        }
    }


    var osType = "";
    osType = 'a';
    OpenDocumentByExe();
    //检查是否安装了皮卡丘
    // getDeviceInfo(function(res){
    // 	if(res){
    // 		//获取存储
    // 		getAndsetStorage(0,'',function(data){
    // 			osType=data.osType;
    // 			if (osType) {
    // 				OpenDocumentByExe();
    // 				//beforeOpenDocumentByExe();
    // 			} else {
    // 				beforeOpenDocumentByExe();
    // 			}
    // 		});
    // 	}else{
    // 		alert('您未安装网页版控件，为您打开老控件进行查看！');
    // 		osType='a';
    // 		OpenDocumentByExe();
    // 	}
    // });

    var isRemenber = false;

    function caiJiTest(URL) {

        // var IP='https://'+location.hostname+':9527/newscan';//https 测试
        var IP = 'https://' + location.hostname + ':9527';//https 生产
        // var IP=location.protocol + "//" + location.host;//http 生产或者测试
        jQuery.support.cors = true;
        var postUrl = IP + URL + '&t_=' + (+new Date());
        // console.log(postUrl);
        $.ajax({
            url: "http://127.0.0.1:3000/action/intoBrowser",
            type: "post",
            cache: false,
            data: {
                "url": postUrl,
                "BrowserMode": 0,
                "showMode": '0', //内置浏览器窗口等级0或者1

            },
            dataType: "json",
            success: function (res) {
                setTimeout(function () {
                    window.open('', '_self');
                    window.close();
                }, 1000)

            },
            error: function (e) {
                alert('打开内置浏览器失败！');
            }
        })
    }

    function remenber(t) {
        isRemenber = t.checked;
    }

    window.onunload = function () {
        try {
            if (freshload)
                scanClientOCX.Clean();
        } catch (err) {

        }
    }


    //设置获取存储
    function getAndsetStorage(type, val, callback) {
        var LocalInfo = type ? "setLocalInfo" : "getLocalInfo";
        var config = type ? {"config": JSON.stringify({"osType": val})} : {};
        jQuery.support.cors = true;
        $.ajax({
            type: "get",
            dataType: "json",
            url: "http://127.0.0.1:3000/action/" + LocalInfo,
            data: config,
            success: function (res) {
                if (res.code == 200) {
                    if (callback) {
                        //获取
                        callback(res.data.config);
                    }
                }
            },
            error: function (err) {
                alert('设置获取存储失败！');
            },
        });
    }

    //是否开启控件
    function getDeviceInfo(fn) {
        jQuery.support.cors = true;
        $.ajax({
            url: "http://127.0.0.1:3000/action/getSysType",
            dataType: "json",
            success: function (res) {
                fn(true);
            },
            error: function (err) {
                fn(false);
            },
        })
    }

</script>
</BODY>
</HTML>

