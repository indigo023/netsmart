public class forEachTest {
    public static void main(String[] args) {
        Test test = (name, age) -> {
            System.out.println(name + age + "岁了！");
            return age + 1;
        };
        int age = test.test("小新", 18);
        System.out.println(age);


        int x = 10;
        int y = 5;

        int z = x > y ? x > y ? x < y ? 100 : 50 : 10 : 0;//100

        System.out.println(z); // 100
    }
}

interface Test {
    public int test(String name, int age);
}
