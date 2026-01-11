package tr.edu.aybu.iamavolunteer.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tr.edu.aybu.iamavolunteer.model.Kullanici;
import tr.edu.aybu.iamavolunteer.service.IAuthenticationService;
import tr.edu.aybu.iamavolunteer.service.IKullaniciService;



/*
 * @author: bh 
 * @date: 30.06.2022
 * @time: 00:44
 * 
 * */

@RestController
@RequestMapping(value="/api/authentication",
				produces = "text/plain;charset=UTF-8") //prepath
public class AuthenticationController {
	
	@Autowired
	private IAuthenticationService authenticationService;
	
	@Autowired
	private IKullaniciService userService;

	@PostMapping("sign-up")
	public ResponseEntity<?> signUp(@RequestBody Kullanici user, short bransKod, String dilKodu) throws Exception{

		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

		return new ResponseEntity<>(userService.kullaniciBilgileriKaydet(user, bransKod, dilKoduSecilen), HttpStatus.OK);
	}
	  
	@PostMapping("sign-in")
//	public ResponseEntity<?> signIn(@RequestBody Kullanici kullanici, @RequestParam (defaultValue = "tr") String dilKodu){
	public ResponseEntity<?> signIn( @RequestBody Kullanici kullanici, String dilKodu){

		//String psw = passwordEncoder.encode("1234567");
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;
		return new ResponseEntity<>(authenticationService.signInAndReturnJWT(kullanici, dilKoduSecilen), HttpStatus.OK);
	}

	
	
	
}
