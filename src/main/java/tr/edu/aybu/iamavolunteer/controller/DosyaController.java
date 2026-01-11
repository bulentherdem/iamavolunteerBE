package tr.edu.aybu.iamavolunteer.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import tr.edu.aybu.iamavolunteer.service.DosyaService;


/*
 * @author: bh 
 * @date: 30.06.2022
 * @time: 00:44
 * 
 * */

@RestController
@RequestMapping(value="/dosya" /*, produces = "text/plain;charset=UTF-8"*/  ) //prepath
public class DosyaController {
	
	  @Autowired
	  DosyaService dosyaService;
	
	  @PostMapping("/dosyaKaydet")
	  public ResponseEntity<?> dosyaKaydet(@RequestParam("dosya") MultipartFile dosya,  String dilKodu) {
	    
			String dilKoduSecilen = "en";
			if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
				dilKoduSecilen = dilKodu;
		  return new ResponseEntity<>(dosyaService.dosyaKaydet(dosya, dilKoduSecilen).toString(), HttpStatus.OK);
	  }	
	
	
	  @GetMapping("/dosyaGetir/{dosyaAdi:.+}")
	  public ResponseEntity<?> downloadFile(@PathVariable String dosyaAdi, String dilKodu) {
	    //Resource file = dosyaService.dosyaGetir(dosyaadi, request);

			String dilKoduSecilen = "en";
			if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
				dilKoduSecilen = dilKodu;
		  
          String contentType = "application/octet-stream";
          String headerValue = "attachment; filename=\"" + dosyaAdi + "\"";
           
          return ResponseEntity.ok()
                  .contentType(MediaType.parseMediaType(contentType))
                  .header(HttpHeaders.CONTENT_DISPOSITION, headerValue)
                  .body( dosyaService.dosyaGetir(dosyaAdi, dilKoduSecilen) );		    	  
		  
	  }	

}
