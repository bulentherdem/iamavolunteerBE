package tr.edu.aybu.iamavolunteer.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import tr.edu.aybu.iamavolunteer.model.Randevu;
import tr.edu.aybu.iamavolunteer.service.IRandevuService;



/*
 * @author: bh 
 * @date: 30.06.2022
 * @time: 00:44
 * 
 * */


@RestController
@RequestMapping(value="/api/randevu",
				produces = "text/plain;charset=UTF-8") //prepath
public class RandevuController {
	

	@Autowired
	private IRandevuService randevuService;
	
	//randevu ilk kayıt
	@PostMapping("randevuKaydet")
	public ResponseEntity<?> randevuKaydet( @RequestBody Randevu randevu, String dilKodu) {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;
		
	    return new ResponseEntity<String>(randevuService.randevuKaydet(randevu, dilKoduSecilen), HttpStatus.OK);
	}
		
	
	// Randevu oluşturan kendi randevularını görebilir
	@GetMapping("randevularimListe")
    public ResponseEntity<?> randevularimListe(@RequestParam("oidDoktor") Long oidDoktor, String dilKodu)    {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

        return ResponseEntity.ok(randevuService.randevularimListe(oidDoktor, dilKoduSecilen));
    }
	
	
	// Hasta bir doktorun randevularını görebilir 
	@GetMapping("doktorRandevuListe")
    public ResponseEntity<?> doktorRandevuListe(@RequestParam("oidDoktor") Long oidDoktor, String dilKodu)    {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

        return ResponseEntity.ok(randevuService.doktorRandevuListe(oidDoktor, dilKoduSecilen));
    }
	
	// Hasta sistemden randevu arar
	@GetMapping("randevuAramaListe")
    public ResponseEntity<?> randevuAramaListe(
    		@RequestParam("tarih1") String tarih1, 
    		@RequestParam("tarih2") String tarih2,
    		@RequestParam("ulkesi") short ulkesi,
    		@RequestParam("ili") short ili,
    		@RequestParam("oidRandevuVeren") Long oidRandevuVeren,
    		@RequestParam("brans") short brans,
    		String dilKodu)    {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

        return ResponseEntity.ok(randevuService.randevuAramaListe(tarih1, tarih2, ulkesi, ili, oidRandevuVeren, brans, dilKoduSecilen));
    }
	
	
	//Randevu İptal et
	@PostMapping("randevuIptalEt")
	public ResponseEntity<?> randevuIptalEt( @RequestParam("oidRandevu") Long oidRandevu, String dilKodu) {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

	    return new ResponseEntity<String>(randevuService.randevuIptalEt(oidRandevu, dilKoduSecilen), HttpStatus.OK);
	}

	//Randevu Sil
	@PostMapping("randevuSil")
	public ResponseEntity<?> randevuSil( @RequestParam("oidRandevu") Long oidRandevu, String dilKodu) {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

	    return new ResponseEntity<String>(randevuService.randevuSil(oidRandevu, dilKoduSecilen), HttpStatus.OK);
	}

	
	
}
