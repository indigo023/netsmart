package netsmart.shanghai.util;

import basic.BasicStringUtil;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @author liszt
 * * @date 2024/6/30
 */
public class JwtUtil {
    

    public static String generateJwtToken(String apiKey, String secretKey) {
        if(BasicStringUtil.isNullString(apiKey, secretKey)){
            System.out.println("获取token失败，apiKey或secretKey为空");
            return null;
        }
        // 设置JWT的过期时间，这里设置为2小时后过期
        Date now = new Date();
        long millisecondsTimestamp = now.getTime();
        //long expirationTime = millisecondsTimestamp + 2 * 60 * 60 * 1000; // 2 hour

        Map<String, Object> header = new HashMap<>(2);
        header.put("typ", "JWT");

        // 构建payload，可以包含你需要传递的信息
        Map<String, Object> claims = new HashMap<>();
        claims.put("api_key", apiKey);
        claims.put("iat", millisecondsTimestamp); // 签发时间

        // 使用HS256算法生成JWT
        String jwtToken = Jwts.builder()
                .setHeader(header)
                .setClaims(claims)
                //.setExpiration(new Date(expirationTime)) // 设置过期时间
                .signWith(SignatureAlgorithm.HS256, secretKey.getBytes()) // HS256算法和密钥
                .compact();

        return jwtToken;
    }

}
