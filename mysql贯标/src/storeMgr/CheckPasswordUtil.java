/*     */ package storeMgr;
/*     */
/*     */

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import org.apache.commons.lang.StringUtils;

import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/*     */
/*     */
/*     */
/*     */
/*     */
/*     */
/*     */ public class CheckPasswordUtil
/*     */ {
/*  21 */   public static String[] KEYBOARD_SLOPE_ARR = { "!qaz", "1qaz", "@wsx", "2wsx", "#edc", "3edc", "$rfv", "4rfv", "%tgb", "5tgb", "^yhn", "6yhn", "&ujm", "7ujm", "*ik,", "8ik,", "(ol.", "9ol.", ")p;/", "0p;/", "+[;.", "=[;.", "_pl,", "-pl,", ")okm", "0okm", "(ijn", "9ijn", "*uhb", "8uhb", "&ygv", "7ygv", "^tfc", "6tfc", "%rdx", "5rdx", "$esz", "4esz" };
/*  22 */   public static String[] KEYBOARD_HORIZONTAL_ARR = { "01234567890-=", "!@#$%^&*()_+", "qwertyuiop[]", "QWERTYUIOP{}", "asdfghjkl;'", "ASDFGHJKL:", "zxcvbnm,./", "ZXCVBNM<>?" };
/*     */
/*  24 */   public static String DEFAULT_SPECIAL_CHAR = "!\"#$%&'()*+,-./:;<=>?@[\\]^_`{|}~";
/*  25 */   public static String SPECIAL_CHAR = "!\"#$%&'()*+,-./:;<=>?@[\\]^_`{|}~";
/*     */   public static Logger logger = Logger.getLogger(CheckPasswordUtil.class.getName());
/*     */   public static boolean checkContainCase(String password)
/*     */   {
/*  34 */     char[] chPass = password.toCharArray();
/*  35 */     boolean flag = false;
/*  36 */     int char_count = 0;
/*     */
/*  38 */     for (int i = 0; i < chPass.length; i++)
/*     */     {
/*  40 */       if (Character.isLetter(chPass[i]))
/*     */       {
/*  42 */         char_count++;
/*     */       }
/*     */     }
/*  45 */     if (char_count >= 1)
/*     */     {
/*  47 */       flag = true;
/*     */     }
/*  49 */     return flag;
/*     */   }
/*     */
/*     */   public static boolean checkContainDigit(String password)
/*     */   {
/*  59 */     char[] chPass = password.toCharArray();
/*  60 */     boolean flag = false;
/*  61 */     int num_count = 0;
/*     */
/*  63 */     for (int i = 0; i < chPass.length; i++)
/*     */     {
/*  65 */       if (Character.isDigit(chPass[i]))
/*     */       {
/*  67 */         num_count++;
/*     */       }
/*     */     }
/*  70 */     if (num_count >= 1)
/*     */     {
/*  72 */       flag = true;
/*     */     }
/*  74 */     return flag;
/*     */   }
/*     */
/*     */   public static boolean checkContainLowerCase(String password)
/*     */   {
/*  84 */     char[] chPass = password.toCharArray();
/*  85 */     boolean flag = false;
/*  86 */     int char_count = 0;
/*     */
/*  88 */     for (int i = 0; i < chPass.length; i++)
/*     */     {
/*  90 */       if (Character.isLowerCase(chPass[i]))
/*     */       {
/*  92 */         char_count++;
/*     */       }
/*     */     }
/*  95 */     if (char_count >= 1)
/*     */     {
/*  97 */       flag = true;
/*     */     }
/*  99 */     return flag;
/*     */   }
/*     */
/*     */   public static boolean checkContainSpecialChar(String password)
/*     */   {
/* 109 */     char[] chPass = password.toCharArray();
/* 110 */     boolean flag = false;
/* 111 */     int special_count = 0;
/*     */
/* 113 */     for (int i = 0; i < chPass.length; i++)
/*     */     {
/* 115 */       if (SPECIAL_CHAR.indexOf(chPass[i]) != -1)
/*     */       {
/* 117 */         special_count++;
/*     */       }
/*     */     }
/*     */
/* 121 */     if (special_count >= 1)
/*     */     {
/* 123 */       flag = true;
/*     */     }
/* 125 */     return flag;
/*     */   }
/*     */
/*     */   public static boolean checkContainUpperCase(String password)
/*     */   {
/* 135 */     char[] chPass = password.toCharArray();
/* 136 */     boolean flag = false;
/* 137 */     int char_count = 0;
/*     */
/* 139 */     for (int i = 0; i < chPass.length; i++)
/*     */     {
/* 141 */       if (Character.isUpperCase(chPass[i]))
/*     */       {
/* 143 */         char_count++;
/*     */       }
/*     */     }
/* 146 */     if (char_count >= 1)
/*     */     {
/* 148 */       flag = true;
/*     */     }
/* 150 */     return flag;
/*     */   }
/*     */
/*     */   public static boolean checkKeyboardSlantSite(String password, int repetitions, boolean isLower)
/*     */   {
/* 161 */     String t_password = new String(password);
/* 162 */     t_password = t_password.toLowerCase();
/* 163 */     int n = t_password.length();
/*     */
/* 167 */     boolean flag = false;
/* 168 */     int arrLen = KEYBOARD_SLOPE_ARR.length;
/* 169 */     int limit_num = repetitions;
/*     */
/* 171 */     for (int i = 0; i + limit_num <= n; i++)
/*     */     {
/* 173 */       String str = t_password.substring(i, i + limit_num);
/* 174 */       String distinguishStr = password.substring(i, i + limit_num);
/* 175 */       for (int j = 0; j < arrLen; j++)
/*     */       {
/* 177 */         String configStr = KEYBOARD_SLOPE_ARR[j];
/* 178 */         String revOrderStr = new StringBuffer(KEYBOARD_SLOPE_ARR[j]).reverse().toString();
/*     */
/* 180 */         if (isLower)
/*     */         {
/* 183 */           String UpperStr = KEYBOARD_SLOPE_ARR[j].toUpperCase();
/* 184 */           if ((configStr.indexOf(distinguishStr) != -1) || (UpperStr.indexOf(distinguishStr) != -1))
/*     */           {
/* 186 */             flag = true;
/* 187 */             return flag;
/*     */           }
/*     */
/* 190 */           String revUpperStr = new StringBuffer(UpperStr).reverse().toString();
/* 191 */           if ((revOrderStr.indexOf(distinguishStr) != -1) || (revUpperStr.indexOf(distinguishStr) != -1))
/*     */           {
/* 193 */             flag = true;
/* 194 */             return flag;
/*     */           }
/*     */         }
/*     */         else {
/* 198 */           if (configStr.indexOf(str) != -1)
/*     */           {
/* 200 */             flag = true;
/* 201 */             return flag;
/*     */           }
/*     */
/* 204 */           if (revOrderStr.indexOf(str) != -1)
/*     */           {
/* 206 */             flag = true;
/* 207 */             return flag;
/*     */           }
/*     */         }
/*     */       }
/*     */     }
/* 212 */     return flag;
/*     */   }
/*     */
/*     */   public static boolean checkLateralKeyboardSite(String password, int repetitions, boolean isLower)
/*     */   {
/* 222 */     String t_password = new String(password);
/*     */
/* 224 */     t_password = t_password.toLowerCase();
/* 225 */     int n = t_password.length();
/*     */
/* 229 */     boolean flag = false;
/* 230 */     int arrLen = KEYBOARD_HORIZONTAL_ARR.length;
/* 231 */     int limit_num = repetitions;
/*     */
/* 233 */     for (int i = 0; i + limit_num <= n; i++)
/*     */     {
/* 235 */       String str = t_password.substring(i, i + limit_num);
/* 236 */       String distinguishStr = password.substring(i, i + limit_num);
/*     */
/* 238 */       for (int j = 0; j < arrLen; j++)
/*     */       {
/* 240 */         String configStr = KEYBOARD_HORIZONTAL_ARR[j];
/* 241 */         String revOrderStr = new StringBuffer(KEYBOARD_HORIZONTAL_ARR[j]).reverse().toString();
/*     */
/* 244 */         if (isLower)
/*     */         {
/* 247 */           String UpperStr = KEYBOARD_HORIZONTAL_ARR[j].toUpperCase();
/* 248 */           if ((configStr.indexOf(distinguishStr) != -1) || (UpperStr.indexOf(distinguishStr) != -1))
/*     */           {
/* 250 */             flag = true;
/* 251 */             return flag;
/*     */           }
/*     */
/* 254 */           String revUpperStr = new StringBuffer(UpperStr).reverse().toString();
/* 255 */           if ((revOrderStr.indexOf(distinguishStr) != -1) || (revUpperStr.indexOf(distinguishStr) != -1))
/*     */           {
/* 257 */             flag = true;
/* 258 */             return flag;
/*     */           }
/*     */         }
/*     */         else {
/* 262 */           if (configStr.indexOf(str) != -1)
/*     */           {
/* 264 */             flag = true;
/* 265 */             return flag;
/*     */           }
/*     */
/* 268 */           if (revOrderStr.indexOf(str) != -1)
/*     */           {
/* 270 */             flag = true;
/* 271 */             return flag;
/*     */           }
/*     */         }
/*     */       }
/*     */     }
/* 276 */     return flag;
/*     */   }
/*     */
/*     */   public static boolean checkPasswordLength(String password, String minNum, String maxNum)
/*     */   {
/* 286 */     boolean flag = false;
/* 287 */     if (StringUtils.isBlank(maxNum))
/*     */     {
/* 289 */       minNum = StringUtils.isBlank(minNum) ? "0" : minNum;
/* 290 */       if (password.length() >= Integer.parseInt(minNum))
/*     */       {
/* 292 */         flag = true;
/*     */       }
/*     */     }
/*     */     else {
/* 296 */       minNum = StringUtils.isBlank(minNum) ? "0" : minNum;
/* 297 */       if ((password.length() >= Integer.parseInt(minNum)) && (password.length() <= Integer.parseInt(maxNum)))
/*     */       {
/* 299 */         flag = true;
/*     */       }
/*     */     }
/* 302 */     return flag;
/*     */   }
/*     */
/*     */   public static boolean HasDigit(String content)
/*     */   {
/* 307 */     boolean flag = false;
/* 308 */     Pattern p = Pattern.compile(".*\\d+.*");
/* 309 */     Matcher m = p.matcher(content);
/* 310 */     if (m.matches()) {
/* 311 */       flag = true;
/*     */     }
/* 313 */     return flag;
/*     */   }
/*     */
/*     */   public static boolean isSpecialChar(String str)
/*     */   {
/* 318 */     String regEx = "[ _`~!@#$%^&*()+=|{}':;',\\[\\].<>/?~！@#￥%……&*（）——+|{}【】‘；：”“’。，、？]|\n|\r|\t";
/* 319 */     Pattern p = Pattern.compile(regEx);
/* 320 */     Matcher m = p.matcher(str);
/* 321 */     return m.find();
/*     */   }
/*     */
/*     */   public static boolean checkSequentialChars(String password, int repetitions, boolean isLower)
/*     */   {
/* 331 */     String t_password = new String(password);
/* 332 */     boolean flag = false;
/* 333 */     int limit_num = repetitions;
/* 334 */     int normal_count = 0;
/* 335 */     int reversed_count = 0;
/*     */
/* 337 */     if (!isLower)
/*     */     {
/* 339 */       t_password = t_password.toLowerCase();
/*     */     }
/* 341 */     int n = t_password.length();
/* 342 */     char[] pwdCharArr = t_password.toCharArray();
/*     */
/* 344 */     for (int i = 0; i + limit_num <= n; i++)
/*     */     {
/* 346 */       normal_count = 0;
/* 347 */       reversed_count = 0;
/* 348 */       for (int j = 0; j < limit_num - 1; j++)
/*     */       {
/* 350 */         if (pwdCharArr[(i + j + 1)] - pwdCharArr[(i + j)] == 1)
/*     */         {
/* 352 */           normal_count++;
/* 353 */           if (normal_count == limit_num - 1)
/*     */           {
/* 355 */             return true;
/*     */           }
/*     */         }
/*     */
/* 359 */         if (pwdCharArr[(i + j)] - pwdCharArr[(i + j + 1)] == 1)
/*     */         {
/* 361 */           reversed_count++;
/* 362 */           if (reversed_count == limit_num - 1)
/*     */           {
/* 364 */             return true;
/*     */           }
/*     */         }
/*     */       }
/*     */     }
/* 369 */     return flag;
/*     */   }
/*     */
/*     */   public static boolean checkSequentialSameChars(String password, int repetitions)
/*     */   {
/* 379 */     String t_password = new String(password);
/* 380 */     int n = t_password.length();
/* 381 */     char[] pwdCharArr = t_password.toCharArray();
/* 382 */     boolean flag = false;
/* 383 */     int limit_num = repetitions;
/* 384 */     int count = 0;
/* 385 */     for (int i = 0; i + limit_num <= n; i++)
/*     */     {
/* 387 */       count = 0;
/* 388 */       for (int j = 0; j < limit_num - 1; j++)
/*     */       {
/* 390 */         if (pwdCharArr[(i + j)] == pwdCharArr[(i + j + 1)])
/*     */         {
/* 392 */           count++;
/* 393 */           if (count == limit_num - 1)
/*     */           {
/* 395 */             return true;
/*     */           }
/*     */         }
/*     */       }
/*     */     }
/* 400 */     return flag;
/*     */   }
/*     */
/*     */   public static boolean checkPassword(String password)
/*     */   {
/* 406 */     boolean retFlag = false;
/* 407 */     boolean matches = password.matches(".*\\d+.*");
/*     */
/* 409 */     boolean matches2 = password.matches(".*[a-z|A-Z]+.*");
/*     */
/* 413 */     boolean matches3 = password.matches(".*[`|~|!|@|#|$|%|^|&|\\*|(|)|_|-|=|+|{|}|;|:|'|,|.|<|>|?|\"|\\[|\\]|\\|\\/]+.*");
/*     */
/* 417 */     if ((matches) && (matches2) && (matches3))
/*     */     {
/* 419 */       retFlag = true;
/*     */     }
/*     */
/* 422 */     return retFlag;
/*     */   }
/*     */
/*     */   public static void main(String[] args)
/*     */   {
/* 430 */     String str = "1A23~";
/* 431 */     boolean matches = str.matches(".*\\d+.*");
/* 432 */     logger.info("1111111:" + matches);
/* 433 */     boolean matches2 = str.matches(".*[a-z|A-Z]+.*");
/* 434 */     logger.info("1111111:" + matches2);
/* 435 */     boolean matches3 = str.matches(".*[#|$|_|\\*|!|^|~]+.*");
/* 436 */     logger.info("1111111:" + matches3);
/*     */   }
/*     */
/*     */   public static boolean chekcPasswordTime(String username, String password, DBExecuteTranMgr dbTran)
/*     */   {
/* 454 */     boolean retFlag = false;
/*     */
/* 456 */     String lastUpdateTime = dbTran.getFirstSQLFieldValue("select name from users where name ='" + username + "' and last_update_time is not null and (sysdate-last_update_time) < 90 ");
/* 457 */     if (BasicStringUtil.isNotNullString(lastUpdateTime))
/*     */     {
/* 459 */       retFlag = true;
/*     */     }
/*     */     else
/*     */     {
/* 463 */       logger.info("从未改过密码或密码超过3个月未修改，需要先改密码！");
/* 464 */       retFlag = false;
/*     */     }
/* 466 */     return retFlag;
/*     */   }
/*     */
/*     */   public static boolean markLockData(String username, DBExecuteTranMgr dbTran)
/*     */   {
/* 473 */     boolean retFlag = false;
/* 474 */     String updateLockTimeSql = "update users set last_retry_time=now() where name ='" + username + "'";
/* 475 */     if (dbTran.ExecuteUpdateOnlyoneSQL(updateLockTimeSql))
/*     */     {
/* 477 */       if (dbTran.isExistsData("select retry_time from users where name ='" + username + "' and retry_time >=3 "))
/*     */       {
/* 480 */         if (!dbTran.ExecuteUpdateOnlyoneSQL("update users set is_lock ='1' where name ='" + username + "'"))
/*     */         {
/* 482 */           logger.info("锁定账号时，系统操作失败了！");
/*     */         }
/*     */       }
/*     */     }
/*     */     else
/*     */     {
/* 488 */       logger.info("代码异常，记录密码错误次数和操作时间失败了！updateLockTimeSql：" + updateLockTimeSql);
/*     */     }
/* 490 */     return retFlag;
/*     */   }
/*     */ }

/* Location:           E:\资料\文件\沧州升级说明-20210331--2\ROOT\WEB-INF\classes\
 * Qualified Name:     storeMgr.CheckPasswordUtil
 * JD-Core Version:    0.6.2
 */