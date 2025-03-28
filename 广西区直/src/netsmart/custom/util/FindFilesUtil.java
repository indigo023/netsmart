package netsmart.custom.util;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class FindFilesUtil {
    /**
     * 递归遍历文件夹及其子文件夹内所有文件的绝对路径。
     *
     * @param directoryPath 文件夹的绝对路径
     * @return 包含所有文件绝对路径的列表
     */
    public static List<String> listAllFiles(String directoryPath) {
        File directory = new File(directoryPath);
        if (!directory.exists() || !directory.isDirectory()) {
            return new ArrayList<>();
        }

        List<String> fileList = new ArrayList<>();
        listAllFilesRecursively(directory, fileList);
        return fileList;
    }

    private static void listAllFilesRecursively(File directory, List<String> fileList) {
        File[] files = directory.listFiles();
        if (files == null) {
            return;
        }

        for (File file : files) {
            if (file.isDirectory()) {
                listAllFilesRecursively(file, fileList);
            } else {
                fileList.add(file.getAbsolutePath());
            }
        }
    }

    public static void main(String[] args) {
        // 测试方法
        String directoryPath = "E:\\桌面\\流程测试--1(1)"; // 替换为实际的根目录路径

        List<String> filePaths = listAllFiles(directoryPath);
        if (!filePaths.isEmpty()) {
            System.out.println("All file paths:");
            for (String filePath : filePaths) {
                System.out.println(filePath);
            }
        } else {
            System.out.println("No files found in the directory.");
        }


        // 测试方法
        String fileName = "说明文件.xml"; // 替换为需要查找的文件名

        String filePath = findFile(directoryPath, fileName);
        if (filePath != null) {
            System.out.println("Found file at: " + filePath);
        } else {
            System.out.println("File not found.");
        }
    }


    /**
     * 递归查找指定文件，并返回其绝对路径。
     *
     * @param directoryPath 根目录的绝对路径
     * @param fileName      需要查找的文件名
     * @return 查找的文件的绝对路径，如果未找到则返回null
     */
    public static String findFile(String directoryPath, String fileName) {
        File directory = new File(directoryPath);
        if (!directory.exists() || !directory.isDirectory()) {
            return null;
        }

        return findFileRecursively(directory, fileName);
    }

    private static String findFileRecursively(File directory, String fileName) {
        File[] files = directory.listFiles();
        if (files == null) {
            return null;
        }

        for (File file : files) {
            if (file.isDirectory()) {
                String foundPath = findFileRecursively(file, fileName);
                if (foundPath != null) {
                    return foundPath;
                }
            } else if (file.getName().equals(fileName)) {
                return file.getAbsolutePath();
            }
        }

        return null;
    }

}
