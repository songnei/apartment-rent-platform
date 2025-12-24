package com.psbc.lease.common.utils;


import com.psbc.lease.common.exception.LeaseException;
import com.psbc.lease.common.result.ResultCodeEnum;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Date;

public class JwtUtil {

    private static long tokenExpiration = 7 * 24 * 60 * 60 * 1000L;
    private static SecretKey tokenSignKey = Keys.hmacShaKeyFor("M0PKKI6pYGVWWfDZw90a0lTpGYX1d4AQ".getBytes());

    public String createToken(Long userId, String username) {
        String token = Jwts.builder().
                setSubject("USER_INFO").
                setExpiration(new Date(System.currentTimeMillis() + tokenExpiration)).
                claim("userId", userId).
                claim("username", username).
                signWith(tokenSignKey).
                compact();
        return token;
    }

    public Claims parseToken(String token){
        if (token==null){
            throw new LeaseException(ResultCodeEnum.ADMIN_LOGIN_AUTH);
        }
        try{
            JwtParser jwtParser = Jwts.parserBuilder().setSigningKey(tokenSignKey).build();
            return jwtParser.parseClaimsJws(token).getBody();
        }catch (ExpiredJwtException e){
            throw new LeaseException(ResultCodeEnum.TOKEN_EXPIRED);
        }catch (JwtException e){
            throw new LeaseException(ResultCodeEnum.TOKEN_INVALID);
        }
    }

    public static void main(String[] args) {
        // eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJVU0VSX0lORk8iLCJleHAiOjE3MzA2ODMwMjcsInVzZXJJZCI6MiwidXNlcm5hbWUiOiJ1c2VyIn0.FwcKZMwa6Bh_-L5Bn2gZlsT6SxAZqqu8nQzeAidK-IA
        // eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJVU0VSX0lORk8iLCJleHAiOjE3MjY0MDExMzAsInVzZXJJZCI6OCwidXNlcm5hbWUiOiI2MzA5NDAxODJAcXEuY29tIn0.DptD_nnqq4rWDYAluS5weGUdmSNbCc2b3MQR0PnLkqE
        System.out.println(new JwtUtil().createToken(8L, "630940182@qq.com"));
    }
}
