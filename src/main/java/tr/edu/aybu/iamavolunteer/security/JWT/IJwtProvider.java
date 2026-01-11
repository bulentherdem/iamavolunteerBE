package tr.edu.aybu.iamavolunteer.security.JWT;

import javax.servlet.http.HttpServletRequest;

import org.springframework.security.core.Authentication;

import tr.edu.aybu.iamavolunteer.security.UserPrincipal;

/*
 * @author: bh 
 * @date: 28.06.2022
 * @time: 12:02
 * 
 * */

public interface IJwtProvider
{
    String generateToken(UserPrincipal auth);

    Authentication getAuthentication(HttpServletRequest request);

    boolean validateToken(HttpServletRequest request);
}