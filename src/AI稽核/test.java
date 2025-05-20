package AI稽核;

public class test {
    public static void main(String[] args) {
//        ExecutorService executor = Executors.newFixedThreadPool(5); // 4个线程的池
//
//        // 提交1000个任务到线程池
//        for (int i = 1; i <= 1000; i++) {
//            final int taskId = i; // 必须是 final 或 effectively final
//            executor.submit(() -> {
//                System.out.println("任务 " + taskId + " 由线程 " + Thread.currentThread().getName() + " 处理");
//                int randomNumber = (int) (Math.random() * 26) + 2000;
//                System.out.println("随机年度: " + randomNumber);
//
//            });
//        }
//
//        executor.shutdown();
//

        for (int i = 1; i <= 3000000; i++) {
            // 执行业务逻辑
            // 每5万次循环触发一次GC
            if (i % 10000 == 0) {
                System.out.println("第 " + i + " 次循环，开始进行垃圾回收...");
                System.gc();
            }
        }

    }
}
