package tr.edu.aybu.iamavolunteer.service;
 

import java.util.Optional;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import tr.edu.aybu.iamavolunteer.config.Consts;
import tr.edu.aybu.iamavolunteer.exception.ApiRequestException;
import tr.edu.aybu.iamavolunteer.model.Kullanici;
import tr.edu.aybu.iamavolunteer.security.UserPrincipal;
import tr.edu.aybu.iamavolunteer.security.JWT.IJwtProvider;
import tr.edu.aybu.iamavolunteer.util.Utils;


/*
 * @author: bh 
 * @date: 29.06.2022
 * @time: 23:53
 * 
 * */
@Service
public class AuthenticationService implements IAuthenticationService 
{
    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private IJwtProvider jwtProvider;

    @Autowired
    private KullaniciService kullaniciService;
    
    @Autowired
    private Utils utils;
    
//	@Autowired
//	private MessageSource messageSource;	
	
	
    @Override
    public String signInAndReturnJWT(Kullanici signInRequest, String dilKodu)
    {  
    	
    	String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.AuthenticationController.signin.hata.kullaniciSifreHata",dilKodu) ).toString();
    			
//		String hataMesaj1 = utils.failureResponse(messageSource.getMessage("apiresp.AuthenticationController.signin.hata.sistemeGirisHata",null, LocaleUtils.toLocale(dilKodu) )).toString();
//		String hataMesaj2 = utils.failureResponse(messageSource.getMessage("apiresp.AuthenticationController.signin.hata.kullaniciAktifDegil",null, LocaleUtils.toLocale(dilKodu) )).toString();
		
		String hataMesaj1 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.AuthenticationController.signin.hata.sistemeGirisHata",dilKodu) ).toString();
		String hataMesaj2 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.AuthenticationController.signin.hata.kullaniciAktifDegil",dilKodu) ).toString();
		
		
		if (signInRequest.getUsername().isEmpty())
			throw new ApiRequestException(hataMesaj0);
    	
		if (signInRequest.getPassword().isEmpty())
			throw new ApiRequestException(hataMesaj0);
    	
		if (!kullaniciService.findByUsername(signInRequest.getUsername()).isPresent())
			throw new ApiRequestException(hataMesaj0);
    	
		JSONObject obj= new JSONObject();
    	try {
			Authentication authentication = authenticationManager.authenticate(
	            new UsernamePasswordAuthenticationToken(signInRequest.getUsername(), signInRequest.getPassword())
	        );
	
	        
			UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
	        String jwt = jwtProvider.generateToken(userPrincipal);
	
	        Kullanici signInUser = userPrincipal.getUser();
	        
	        if (signInUser.getKullaniciDurum() != Consts.KullaniciDurum.aktif)
				throw new ApiRequestException(hataMesaj2);
	        
	        
	        
	        signInUser.setToken(jwt);
	
	        Optional<Kullanici> KullaniciOpt = Optional.of(signInUser);
	        obj = kullaniciService.kullaniciToJSON(KullaniciOpt, dilKodu);
    	}
    	catch( BadCredentialsException e) {
    		e.printStackTrace();
			throw new ApiRequestException(hataMesaj0);
    	}
    	catch( ApiRequestException e) {
    		e.printStackTrace();
			throw e;
    	}
    	catch( Exception e) {
    		e.printStackTrace();
			throw new ApiRequestException(hataMesaj1);
    		
    	}
    	
    	
        return obj.toString();
    }
}