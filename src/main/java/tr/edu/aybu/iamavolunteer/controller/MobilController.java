package tr.edu.aybu.iamavolunteer.controller;



import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import tr.edu.aybu.iamavolunteer.config.Consts;
import tr.edu.aybu.iamavolunteer.service.IMobilAnasayfaService;



/*
 * @author: bh 
 * @date: 30.06.2022
 * @time: 00:44
 * 
 * */

@RestController
@RequestMapping(value="/api/mobil",
				produces = "text/plain;charset=UTF-8") //prepath
public class MobilController {
	
	@Autowired
	private IMobilAnasayfaService mobilAnasayfaService;	
	
	
	@GetMapping("favoriDoktorDetayListe") 
	public ResponseEntity<?> favoriDoktorDetayListe(Long oidDoktor, String dilKodu ) {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

		return new ResponseEntity<>(mobilAnasayfaService.favoriDoktorDetayListe(oidDoktor, dilKoduSecilen).toString(), HttpStatus.OK);
		
	}
	
	
		
	
	@GetMapping("doktorPerformansPuanGetir") 
	public ResponseEntity<?> doktorPerformansPuanGetir( @RequestParam("oidDoktor") Long oidDoktor,  String dilKodu ) {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

		return new ResponseEntity<>(mobilAnasayfaService.doktorPerformansPuanGetir(oidDoktor, dilKoduSecilen).toString(), HttpStatus.OK);
		
	}
	
	
	@GetMapping(
			  value = "logodhp.png",
			  produces = MediaType.APPLICATION_OCTET_STREAM_VALUE
			)
			public @ResponseBody byte[] getFile() throws IOException {
				InputStream in = new FileInputStream(Consts.imagesPath+"\\logodhp.png");
			    return IOUtils.toByteArray(in);
			}
			
	@GetMapping("zegocloudBilgileriGetir") 
	public ResponseEntity<?> zegocloudBilgileriGetir( @RequestParam("dilKodu") String dilKodu ) {
		
		String dilKoduSecilen = "en";
	
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

		return new ResponseEntity<>(mobilAnasayfaService.zegocloudBilgileriGetir(dilKoduSecilen).toString(), HttpStatus.OK);
		
	}
			
	
	
}
