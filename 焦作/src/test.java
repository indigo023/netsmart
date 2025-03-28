import database.DBExecuteTranMgr;
import database.databaseIDMgr;

import java.util.Calendar;

public class test {
    public static void main(String[] args) {
        Calendar time = Calendar.getInstance();

        String ljYear = String.valueOf(time.get(1));
        System.out.println(ljYear);

        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        String aj_type="";
        String aj_year="";
        String save_time="";
        String aj_branch="";

        String danghao="0187"+aj_type+aj_year+save_time+aj_branch;//档号前部分0187-ZY·GJ·2022·Y·BZ


        String nextValue = databaseIDMgr.getFieldNextValue(dbTran, "LOAN_MAIN_AJXX", "DANG_HAO", "always", danghao);


    }
}
