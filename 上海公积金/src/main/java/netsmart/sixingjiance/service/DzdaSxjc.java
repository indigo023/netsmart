package netsmart.sixingjiance.service;

import database.DBExecuteTranMgr;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

public interface DzdaSxjc {
    boolean sxjc(DBExecuteTranMgr paramDBExecuteTranMgr, Map paramMap1, Map paramMap2, HttpServletRequest paramHttpServletRequest);
}
