//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//


import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.util.Arrays;

public class DecodeMain {
    static JFrame frame = new JFrame("档案文件解密软件");
    static JPanel p = new JPanel();
    JButton jb = new JButton("选择文件夹");
    JFileChooser chooser;
    String choosertitle;
    private static final byte[] keyBytes = new byte[]{17, 34, 79, 88, -120, 16, 64, 56, 40, 37, 121, 81, -53, -35, 85, 102, 119, 41, 116, -104, 48, 64, 54, -30};

    public DecodeMain() {
    }

    public static void main(String[] args) {
//        (new DecodeMain()).Show();

        getFilename("E:\\桌面\\img\\123");




    }

    public void Show() {
        this.jb.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String path = "";
                DecodeMain.this.chooser = new JFileChooser();
                DecodeMain.this.chooser.setCurrentDirectory(new File("."));
                DecodeMain.this.chooser.setDialogTitle(DecodeMain.this.choosertitle);
                DecodeMain.this.chooser.setFileSelectionMode(1);
                DecodeMain.this.chooser.setAcceptAllFileFilterUsed(false);
                if (DecodeMain.this.chooser.showOpenDialog(DecodeMain.p) == 0) {
                    path = DecodeMain.this.chooser.getSelectedFile().getAbsolutePath();
                    (new DecodeMain()).getFilename(path);
                    JOptionPane.showMessageDialog(DecodeMain.p, "解密完成，请在同级文件目录中查找DAImg文件夹", "标题", 2);
                    System.exit(0);
                } else {
                    System.out.println("No Selection ");
                }

            }
        });
        p.add(this.jb);
        frame.add(p, "Center");
        frame.setSize(320, 240);
        Toolkit toolkit = Toolkit.getDefaultToolkit();
        int x = (int)(toolkit.getScreenSize().getWidth() - (double)frame.getWidth()) / 2;
        int y = (int)(toolkit.getScreenSize().getHeight() - (double)frame.getHeight()) / 2;
        frame.setLocation(x, y);
        frame.setVisible(true);
    }

    public static void getFilename(String path) {
        File file = new File(path);
        if (file.exists()) {
            File[] files = file.listFiles();
            if (files == null || files.length == 0) {
                System.out.println("文件夹是空的!");
                return;
            }

            File[] var4 = files;
            int var5 = files.length;

            for(int var6 = 0; var6 < var5; ++var6) {
                File file2 = var4[var6];
                if (file2.isDirectory()) {
                    System.out.println("文件夹:" + file2.getAbsolutePath());
                    getFilename(file2.getAbsolutePath());
                } else {
                    String fileName = file2.getName();
                    String suffix = fileName.substring(fileName.lastIndexOf("."));
                    getJmFile(file2, file2.getAbsolutePath());
                    System.out.println("文件:" + file2.getAbsolutePath());
                }
            }
        } else {
            System.out.println("文件不存在!");
        }

    }

    public static void getJmFile(File file, String filePath) {
        try {
            String fileName = file.getName();
            byte[] data = (byte[])null;
            ByteArrayOutputStream swapStream = new ByteArrayOutputStream();
            FileInputStream is1 = new FileInputStream(file);
            byte[] buffer = new byte[1024];
            boolean var8 = false;

            int rc;
            while((rc = is1.read(buffer, 0, 1024)) > 0) {
                swapStream.write(buffer, 0, rc);
            }

            data = swapStream.toByteArray();
            System.out.println("=========1234========" + Arrays.toString(buffer));
            String ename = "DESede";
            byte[] data2 = getDnc(data, ename, keyBytes);
            createFile(data2, filePath);
            swapStream.close();
            is1.close();
        } catch (IOException var12) {
            var12.printStackTrace();
        }

    }

    public static byte[] getDnc(byte[] bt, String ename, byte[] skeyname) {
        System.out.println("================222222222222");
        byte[] btx = (byte[])null;
        SecretKey deskey = new SecretKeySpec(skeyname, ename);
        System.out.println("================333333333333333333" + deskey.toString());
        btx = DesDec(bt, deskey);
        return btx;
    }

    public static byte[] DesDec(byte[] bt, SecretKey key) {
        byte[] ptext = (byte[])null;

        try {
            Cipher cp = Cipher.getInstance("DESede");
            cp.init(2, key);
            ptext = cp.doFinal(bt);
        } catch (Exception var5) {
            var5.printStackTrace();
        }

        return ptext;
    }

    /*public static void createFile(byte[] content, String filePath) {
        try {
            System.out.println("=========1234========" + filePath);
            String newpath = filePath.split(":")[0] + ":\\DAImg\\01\\" + filePath.split("\\\\01\\\\", 2)[1];
            System.out.println("=========4444444========" + newpath);
            File file = new File(newpath.substring(0, newpath.lastIndexOf("\\")));
            if (!file.exists()) {
                file.mkdirs();
            }

            FileOutputStream out = new FileOutputStream(newpath);
            out.write(content);
            out.close();
        } catch (Exception var7) {
            var7.printStackTrace();
        }

    }*/
    public static void createFile(byte[] content, String filePath) {
        try {
            File ofile = new File(filePath);
            System.out.println("=========1234========" + filePath);
            String newpath =filePath.substring(0, filePath.lastIndexOf("\\"))+"\\deImg"+"\\"+ofile.getName();
            System.out.println("=========4444444========" + newpath);
            File file = new File(newpath.substring(0, newpath.lastIndexOf("\\")));
            if (!file.exists()) {
                file.mkdirs();
            }

            FileOutputStream out = new FileOutputStream(newpath);
            out.write(content);
            out.close();
        } catch (Exception var7) {
            var7.printStackTrace();
        }

    }
}
