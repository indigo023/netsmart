package ajaxdzda.hfgjj;

import database.DbField;
import database.DbFieldSqlUtil;

import java.util.LinkedList;
import java.util.List;

public class test {
    public static void main(String[] args) {
        DbFieldSqlUtil dbField = new DbFieldSqlUtil("BS_013_INFO");

        dbField.addInsertField(new DbField("ID", "123"));
        dbField.addInsertField(new DbField("ID", "321"));
        if (dbField.getInsertSql().indexOf("sad") > 0) {
            System.out.println("you");
        }

        String colName = "DATA_09";
        String colValue = "123";


        int a= 9;
        for (int i = 0; i < 20; i++) {

            a++;
        }
        System.out.println(a);

        int[] arr = new int[]{5,8,9,5,4,9,5,2,3,8,4,8,9,};
        String[] asdd = {"50","6","5","8"};
        bubbleSort(arr);
        List list = new LinkedList();
        for (int c:
                arr) {
            list.add(c);
        }
        System.out.println(list.toString());


    }
    public static void bubbleSort(int[] arr){
        for (int i = 0; i < arr.length; i++) {
            for (int j = 0; j < arr.length - i - 1; j++) {
                if (arr[j] > arr[j + 1]) {
                    int temp = arr[j + 1];
                    arr[j + 1] = arr[j];
                    arr[j] = temp;
                }
            }
        }
    }


}
