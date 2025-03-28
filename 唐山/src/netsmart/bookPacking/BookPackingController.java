package netsmart.bookPacking;

import net.sf.json.JSONObject;
import netsmart.bookPacking.service.BookPackingService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping(value = "/netsmart/bookPacking/BookPackingController", produces = "application/json;charset=UTF-8")
public class BookPackingController {
    @RequestMapping(value="/packing")
    @ResponseBody
    //public Map packing (HttpServletRequest request){
	public String packing (HttpServletRequest request){
        String bookId = (String) request.getParameter("bookId");
        String boxId = (String) request.getParameter("boxId");
        //return BookPackingService.packing(bookId, boxId);
        Map res = BookPackingService.packing(bookId, boxId);
        System.out.println(JSONObject.fromObject(res).toString());
        return JSONObject.fromObject(res).toString();
    }

    @RequestMapping({"/addBook"})
    @ResponseBody
    public Map addBook(HttpServletRequest request) {
        Map res = new HashMap();
        res.put("flag", false);
        res.put("msg", "添加失败");
        String bookCode = (String) request.getParameter("bookCode");
        String ljId = (String) request.getParameter("ljId");
        try {
            ljId=java.net.URLDecoder.decode(ljId, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        String user = (String) request.getSession().getAttribute("SessionUserCode");
        if(BookPackingService.addBook(bookCode, ljId, user)){
            res.put("flag", true);
            res.put("msg", "添加成功");
        }
        return res;
    }
}
