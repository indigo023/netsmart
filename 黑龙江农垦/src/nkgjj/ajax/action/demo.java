package nkgjj.ajax.action;

import java.util.Scanner;

public class demo {

    public static void main(String[] args) {

        for (; ; ) {
            Scanner scan = new Scanner(System.in);

            String question = scan.nextLine();

            String answer = question.replace('你', '我').replace('吗', ' ').replace('？', '！');

            System.out.println(answer);

        }

    }


}
