package tr.edu.aybu.iamavolunteer.service;

import tr.edu.aybu.iamavolunteer.model.Kullanici;

/*
 * @author: bh 
 * @date: 29.06.2022
 * @time: 23:53
 * 
 * */

public interface IAuthenticationService {

	String signInAndReturnJWT(Kullanici signInRequest, String dilKodu);

	
	
}
