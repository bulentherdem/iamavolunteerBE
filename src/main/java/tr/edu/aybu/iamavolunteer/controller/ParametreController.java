package tr.edu.aybu.iamavolunteer.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import tr.edu.aybu.iamavolunteer.util.Utils;



/*
 * @author: bh 
 * @date: 30.06.2022
 * @time: 00:44
 * 
 * */

@RestController
@RequestMapping(value="/api/prm",
				produces = "text/plain;charset=UTF-8") //prepath
public class ParametreController {
	
	@Autowired
	private Utils utils;

	
	@GetMapping("parametreListe")
	public ResponseEntity<?> parametreListe( @RequestParam("parametre") String prm, String dilKodu) {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

		return new ResponseEntity<>(utils.parametreListe(prm, dilKoduSecilen), HttpStatus.OK);
	}
	
	
	@GetMapping("frontendDegerGetir")
	public ResponseEntity<?> frontendDegerGetir( @RequestParam("degisken") String degisken, String dilKodu) {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;
		
		return new ResponseEntity<>(utils.languageDegerGetir("frontend",degisken, dilKoduSecilen), HttpStatus.OK);
	}
	
	
	@GetMapping("frontendEkranEtiketListe")
	public ResponseEntity<?> frontendEkranEtiketListe( @RequestParam("sayfaAdi") String sayfaAdi, String dilKodu) {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;
	
		return new ResponseEntity<>(utils.frontendEkranEtiketListe(sayfaAdi, dilKoduSecilen), HttpStatus.OK);
	}
	
	
	
	
}
