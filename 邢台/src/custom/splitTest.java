package custom;

public class splitTest {
    public static void main(String[] args) {
        String s="40302093,40307172,40312573,40313620,40314502,40320320,40321130,40321412";
        String []temp =s.split(",");

        for (String a:temp
             ) {
            System.out.println(a);
        }
    }


}
