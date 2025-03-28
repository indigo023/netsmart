package netsmart.bookPacking;

import net.sf.json.JSONObject;
import netsmart.bookPacking.service.BookPackingService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@Controller
@RequestMapping(value = {"/netsmart/bookPacking/BookPackingController"}, produces = {"application/json;charset=UTF-8"})
public class BookPackingController {
    @RequestMapping({"/packing"})
    @ResponseBody
    public String packing(HttpServletRequest request) {
        String bookId = request.getParameter("bookId");
        String boxId = request.getParameter("boxId");
        System.out.println("--------------"+bookId);
        System.out.println("--------------"+boxId);
        Map res = BookPackingService.packing(bookId, boxId);
        System.out.println(JSONObject.fromObject(res).toString());
        return JSONObject.fromObject(res).toString();
    }
}
