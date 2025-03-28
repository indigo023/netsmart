package util;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import database.databaseIDMgr;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;

import java.io.*;
import java.nio.charset.Charset;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

import static org.springframework.util.FileCopyUtils.BUFFER_SIZE;

public class Test {

    public static void toZip(String srcDir,OutputStream out,boolean KeepDi){
        try {
            long start = System.currentTimeMillis();
            ZipOutputStream zos = null;
            try {
                zos = new ZipOutputStream(out);
                File sourceFile = new File(srcDir);
                compress(sourceFile,zos,sourceFile.getName(),KeepDi);
                long end = System.currentTimeMillis();
                System.out.println("压缩完成，耗时："+(end-start)+"ms");
            }catch (Exception e){
                e.printStackTrace();
            }finally {
                if (zos != null){
                    try {
                        zos.close();
                    }catch (Exception e){
                        e.printStackTrace();
                    }
                }
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    private static void compress(File sourceFile,ZipOutputStream zos,String name,boolean KeepDi){
        try {
            byte[] buf = new byte[BUFFER_SIZE];
            if (sourceFile.isFile()){
                zos.putNextEntry(new ZipEntry(name));
                int len;
                FileInputStream in = new FileInputStream(sourceFile);
                while ((len = in.read(buf)) != -1){
                    zos.write(buf,0,len);
                }
                zos.closeEntry();
                in.close();
            }else {
                File[] listFiles = sourceFile.listFiles();
                if (listFiles == null || listFiles.length == 0){
                    if (KeepDi){
                        zos.putNextEntry(new ZipEntry(name + "/"));
                        zos.closeEntry();
                    }
                }else {
                    for (File file:listFiles){
                        if (KeepDi){
                            compress(file,zos,name+"/"+file.getName(),KeepDi);
                        }else {
                            compress(file,zos,file.getName(),KeepDi);
                        }
                    }
                }
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    public static boolean getXML(Map zipDataMap,String descDir,String zipFileName){
        boolean flag = false;
        final String destZipDir = BasicFileUtil.getMakeFilePath(descDir,zipFileName,"FLZLGD.xml");
        System.out.println("destZipDir"+destZipDir);
        Element flzlElement=null;
        Element fileElement=null;
        List selectNodes=null;
        try {
            SAXReader reader=new SAXReader();
            Document document=reader.read(new File(destZipDir));
            document.getRootElement();
            if (document!=null){
                //获取案卷创建人     trim去除获取值中的空格
                String ywlsh=document.selectSingleNode("/root/ywlsh").getText().trim();
                //获取业务机构
                String ywlxdm=document.selectSingleNode("/root/ywlxdm").getText().trim();
                //获取业务日期
                String datm=document.selectSingleNode("/root/datm").getText().trim();
                String ywlxmc=document.selectSingleNode("/root/ywlxmc").getText().trim();
                String ywrq=document.selectSingleNode("/root/ywrq").getText().trim();
                String czgyzh=document.selectSingleNode("/root/czgyzh").getText().trim();
                String ywbljgdm=document.selectSingleNode("/root/ywbljgdm").getText().trim();
                String ywcsjgdm=document.selectSingleNode("/root/ywcsjgdm").getText().trim();
                String ajtm=document.selectSingleNode("/root/ajtm").getText().trim();
                String blqd=document.selectSingleNode("/root/blqd").getText().trim();
                String sfclzz=document.selectSingleNode("/root/sfclzz").getText().trim();
                String gjjzh=document.selectSingleNode("/root/gjjzh").getText().trim();
                String dwmc=document.selectSingleNode("/root/dwmc").getText().trim();
                String dwzh=document.selectSingleNode("/root/dwzh").getText().trim();
                String xm=document.selectSingleNode("/root/xm").getText().trim();
                String zjhm=document.selectSingleNode("/root/zjhm").getText().trim();
                String hth=document.selectSingleNode("/root/hth").getText().trim();
                String jkbh=document.selectSingleNode("/root/jkbh").getText().trim();
                String je=document.selectSingleNode("/root/je").getText().trim();
                String yhhb=document.selectSingleNode("/root/yhhb").getText().trim();
                String lpbh=document.selectSingleNode("/root/lpbh").getText().trim();
                String lpmc=document.selectSingleNode("/root/lpmc").getText().trim();
                String xmbh=document.selectSingleNode("/root/xmbh").getText().trim();
                String xmmc=document.selectSingleNode("/root/xmmc").getText().trim();
                String kfsbh=document.selectSingleNode("/root/kfsbh").getText().trim();
                String kfsmc=document.selectSingleNode("/root/kfsmc").getText().trim();

                zipDataMap.put("USER",czgyzh);
                zipDataMap.put("AJ_BRANCH",ywcsjgdm);
                zipDataMap.put("AJ_DATE",ywrq);
                zipDataMap.put("AJ_NAME",ajtm);
                zipDataMap.put("AJ_SCANBRANCH",ywbljgdm);
                zipDataMap.put("FIELD01",ywlsh);
                zipDataMap.put("FIELD02",zjhm);
                zipDataMap.put("FIELD03",ywlxdm);
                zipDataMap.put("FIELD04",blqd);
                zipDataMap.put("FIELD05",sfclzz);
                zipDataMap.put("FIELD06",gjjzh);
                zipDataMap.put("FIELD07",dwmc);
                zipDataMap.put("FIELD08",dwzh);
                zipDataMap.put("FIELD09",xm);
                zipDataMap.put("FIELD010",hth);
                zipDataMap.put("FIELD011",jkbh);
                zipDataMap.put("FIELD012",je);
                zipDataMap.put("FIELD013",yhhb);
                zipDataMap.put("FIELD014",lpbh);
                zipDataMap.put("FIELD015",lpmc);
                zipDataMap.put("FIELD016",xmbh);
                zipDataMap.put("FIELD017",xmmc);
                zipDataMap.put("FIELD018",kfsbh);
                zipDataMap.put("FIELD019",kfsmc);

                List flzlList=document.selectNodes("/root/doc");
                zipDataMap.put("JNXX_NUM",flzlList.size());
                for (int i = 0; i <flzlList.size() ; i++) {
                    flzlElement=(Element) flzlList.get(i);
                    selectNodes=flzlElement.selectNodes("images");
                    zipDataMap.put(i+"ITEM_ORDER",flzlElement.elementTextTrim("mlxh"));
                    zipDataMap.put(i+"JNXX_PAGES",flzlElement.elementTextTrim("ycjys"));
                    zipDataMap.put(i+"JNXX_TITLE",flzlElement.elementTextTrim("mlmc"));
                    zipDataMap.put(i+"JNXX_NO",flzlElement.elementTextTrim("mlbh"));
                    zipDataMap.put(i+"JNXX_DATE",flzlElement.elementTextTrim("cjrq"));
                    zipDataMap.put(i+"FILE_NUM",flzlElement.elementTextTrim("cjys"));
                    zipDataMap.put(i+"IS_NEED",flzlElement.elementTextTrim("sfbs"));
                    zipDataMap.put(i+"FIELD01",flzlElement.elementTextTrim("cjrygyh"));
                    zipDataMap.put(i+"FILE_NUM",selectNodes.size());
                    for (int j = 0; j <selectNodes.size() ; j++) {
                        fileElement=(Element)selectNodes.get(j);
                        zipDataMap.put(j+"FILE_MC"+i,fileElement.elementTextTrim("wjmc"));
                        System.out.println(zipDataMap);
                    }
                }


                flag = true;
            }else{
                System.out.println("目标xml文件内容不存在！");
            }
        } catch (DocumentException e) {
            e.printStackTrace();
        }
        return flag;
    }

    public static String getRootPath()
    {
        String classpath = Test.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    public static void SaveFileFromInputStream(InputStream stream, String path, String filename) throws IOException {
        String filePath = path + "/" + filename;
        FileOutputStream fs = new FileOutputStream(filePath);
        byte[] buffer = new byte[1024 * 1024];
        int bytesum = 0;
        int byteread = 0;
        while ((byteread = stream.read(buffer)) != -1) {
            bytesum += byteread;
            fs.write(buffer, 0, byteread);
            fs.flush();
        }
        fs.close();
    }

    public static void unZipFiles(File zipFile, String descDir)throws IOException
    {
        File pathFile = new File(descDir);
        if(!pathFile.exists())
        {
            pathFile.mkdirs();
        }
        //解决zip文件中有中文目录或者中文文件
        ZipFile zip = new ZipFile(zipFile, Charset.forName("UTF-8"));
        for(Enumeration entries = zip.entries(); entries.hasMoreElements();)
        {
            ZipEntry entry = (ZipEntry)entries.nextElement();
            String zipEntryName = entry.getName();
            System.out.println("zipEntryName"+zipEntryName);
            InputStream in = zip.getInputStream(entry);
            String outPath = (descDir+zipEntryName).replaceAll("\\*", "/");;
            //判断路径是否存在,不存在则创建文件路径
            File file = new File(outPath.substring(0, outPath.lastIndexOf('/')));
            if(!file.exists())
            {
                file.mkdirs();
            }
            //判断文件全路径是否为文件夹,如果是上面已经上传,不需要解压
            if(new File(outPath).isDirectory())
            {
                continue;
            }
            //输出文件路径信息
            System.out.println(outPath);
            OutputStream out = new FileOutputStream(outPath);
            byte[] buf1 = new byte[1024];
            int len;
            while((len=in.read(buf1))>0)
            {
                out.write(buf1,0,len);
            }
            in.close();
            out.close();
        }
        System.out.println("******************解压完毕********************");
    }

    public static boolean getAjxxSql(DBExecuteTranMgr dbTranMgr, Map fieldMap){
        boolean flag = false;
        String nextValue = databaseIDMgr.getFieldNextValue(dbTranMgr,"LOAN_MAIN_AJXX","AJ_NO","always", BasicDateUtil.getCurrentDateString());
        String ajNo = BasicStringUtil.fillLeftString(nextValue,5,"0");
        String ajType = (String) fieldMap.get("AJ_TYPE");
        String ajCode = BasicDateUtil.getCurrentDateString().substring(0,4)+ajType+ajNo;

        DbFieldSqlUtil dbField = new DbFieldSqlUtil("LOAN_MAIN_AJXX","AJ_CODE");
        dbField.addInsertField(new DbField("AJ_CODE",ajCode));
        dbField.addInsertField(new DbField("AJ_NAME",(String) fieldMap.get("AJ_NAME")));
        dbField.addInsertField(new DbField("AJ_YEAR",((String) fieldMap.get("AJ_DATE")).substring(0,4)));
        dbField.addInsertField(new DbField("AJ_DATE",(String) fieldMap.get("AJ_DATE")));
        dbField.addInsertField(new DbField("AJ_TYPE",ajType));
        dbField.addInsertField(new DbField("AJ_BRANCH",(String) fieldMap.get("AJ_BRANCH")));
        dbField.addInsertField(new DbField("AJ_NO",ajNo));
        dbField.addInsertField(new DbField("AJ_SAVETIME","1","NUMBER"));
        dbField.addInsertField(new DbField("AJ_SCANBRANCH",(String) fieldMap.get("AJ_SCANBRANCH")));
        dbField.addInsertField(new DbField("AJ_SCANMAN","USER"));
        dbField.addInsertField(new DbField("AJ_SCANDATE",(String) fieldMap.get("AJ_DATE")));
        dbField.addInsertField(new DbField("FIELD01",(String) fieldMap.get("FIELD01")));
        dbField.addInsertField(new DbField("FIELD02",(String) fieldMap.get("FIELD02")));
        dbField.addInsertField(new DbField("FIELD03",(String) fieldMap.get("FIELD03")));
        dbField.addInsertField(new DbField("FIELD04",(String) fieldMap.get("FIELD04")));
        dbField.addInsertField(new DbField("FIELD05",(String) fieldMap.get("FIELD05")));
        dbField.addInsertField(new DbField("FIELD06",(String) fieldMap.get("FIELD06")));
        dbField.addInsertField(new DbField("FIELD06",(String) fieldMap.get("FIELD07")));
        dbField.addInsertField(new DbField("FIELD06",(String) fieldMap.get("FIELD08")));
        dbField.addInsertField(new DbField("FIELD06",(String) fieldMap.get("FIELD09")));
        dbField.addInsertField(new DbField("FIELD06",(String) fieldMap.get("FIELD10")));
        dbField.addInsertField(new DbField("FIELD06",(String) fieldMap.get("FIELD11")));
        dbField.addInsertField(new DbField("FIELD06",(String) fieldMap.get("FIELD12")));
        dbField.addInsertField(new DbField("FIELD06",(String) fieldMap.get("FIELD13")));
        dbField.addInsertField(new DbField("FIELD06",(String) fieldMap.get("FIELD14")));
        dbField.addInsertField(new DbField("FIELD06",(String) fieldMap.get("FIELD15")));
        dbField.addInsertField(new DbField("FIELD06",(String) fieldMap.get("FIELD16")));
        dbField.addInsertField(new DbField("FIELD06",(String) fieldMap.get("FIELD17")));
        dbField.addInsertField(new DbField("FIELD06",(String) fieldMap.get("FIELD18")));
        dbField.addInsertField(new DbField("FIELD06",(String) fieldMap.get("FIELD19")));

        if (dbTranMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())){
            fieldMap.put("AJ_CODE",ajCode);
            flag = true;
        }
        return flag;
    }

    public static boolean getAj(DBExecuteTranMgr dbTran,String ywlsh, String ywdm,Map dataMap){
        boolean flag = false;
        String message="";
        String docId="";
        String selSql = "SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='"+ywdm+"'";
        docId = dbTran.getFirstSQLFieldValue(selSql);
        String selSql2 = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID='"+docId+"'";
        String code = dbTran.getFirstSQLFieldValue(selSql2);
        if (BasicStringUtil.isNotNullString(code)){
            String selSql3 = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='"+ywlsh+"' AND AJ_TYPE='"+code+"'";
            dataMap.put("AJ_TYPE",code);
            String ajCode = dbTran.getFirstSQLFieldValue(selSql3);
            if (BasicStringUtil.isNullString(ajCode)){
                if (Test.getAjxxSql(dbTran,dataMap)){
                    message = "案卷创建成功";
                    flag = true;
                }else {
                    message = "创建案卷异常";
                }
            }else {
                dataMap.put("AJ_CODE",ajCode);
                message = "案卷已存在无需创建";
                flag = true;
            }
        }else {
            message = "此业务类型不存在";
        }
        System.out.println(message);
        return flag;
    }
}
