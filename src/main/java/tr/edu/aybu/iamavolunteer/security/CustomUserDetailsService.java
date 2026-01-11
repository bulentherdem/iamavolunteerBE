package tr.edu.aybu.iamavolunteer.security;

import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import tr.edu.aybu.iamavolunteer.model.Kullanici;
import tr.edu.aybu.iamavolunteer.service.IKullaniciService;
import tr.edu.aybu.iamavolunteer.util.SecurityUtils;


/*
 * @author: bh 
 * @date: 28.06.2022
 * @time: 12:15
 * 
 * */

@Service
public class CustomUserDetailsService implements UserDetailsService
{
    @Autowired
    private IKullaniciService userService;

    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException
    {
    	
    	Kullanici user = userService.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(username));

        Set<GrantedAuthority> authorities = Set.of(SecurityUtils.convertToAuthority(user.getRole().name()));

        return UserPrincipal.builder()
                .user(user).id(user.getOid())
                .username(username)
                .password(user.getPassword())
                .authorities(authorities)
                .build();
    
    }
    
}
