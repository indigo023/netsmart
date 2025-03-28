import org.apache.log4j.Logger;


public class ExceptionTest {
    public static void main(String[] args) {
        Logger log = Logger.getLogger(ExceptionTest.class);
        boolean tranFlag = false;
        log.info("开始事务");
        //记录档案数据
        try {
            String a = null;

            a = a.replace("1", "");
            tranFlag = true;
        } catch (Exception e) {
            log.error("档案数据处理异常");
            throw new RuntimeException(e);
        } finally {
            if (tranFlag) {
                System.out.println("cg");

            } else {
                System.out.println("sb");

            }

        }

    }
}
