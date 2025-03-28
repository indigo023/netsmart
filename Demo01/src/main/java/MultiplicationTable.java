public class MultiplicationTable {
    public static void main(String[] args) {
        int size = 9; // 乘法表的大小
        for (int i = 1; i <= size; i++) {
            for (int j = 1; j <= size; j++) {
                int product = i * j;
                System.out.print(i + " x " + j + " = " + product + "\t");
            }
            System.out.println();
        }
    }
}