import java.util.Scanner;

public class ChickenRabbit {
    public static void main(String[] args) {
        int head, foot; //头数和脚数
        int chicken, rabbit; //鸡数和兔数
        Scanner input = new Scanner(System.in);
        System.out.print("请输入头数：");
        head = input.nextInt();
        System.out.print("请输入脚数：");
        foot = input.nextInt();
        rabbit = (foot - head * 2) / 2;
        chicken = head - rabbit;
        System.out.println("鸡的数量为" + chicken + "只，兔的数量为" + rabbit + "只。");
    }
}