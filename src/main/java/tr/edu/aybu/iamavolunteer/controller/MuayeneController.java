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

import tr.edu.aybu.iamavolunteer.model.Muayene;
import tr.edu.aybu.iamavolunteer.service.IMuayeneService;



/*
 * @author: bh 
 * @date: 30.06.2022
 * @time: 00:44
 * 
 * */

@RestController
@RequestMapping(value="/api/muayene",
				produces = "text/plain;charset=UTF-8") //prepath
public class MuayeneController {
	

	@Autowired
	private IMuayeneService muayeneService;
	
	
	@PostMapping("muayeneKaydet")
	public ResponseEntity<?> muayeneKaydet(@RequestBody Muayene muayene, String dilKodu) {
		
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;
		
		return new ResponseEntity<>(muayeneService.muayeneKaydet(muayene, dilKoduSecilen), HttpStatus.OK);
	}
	
	//Hastaya dönen muayene listesi
	@GetMapping("hastaMuayeneListe")
	public ResponseEntity<?> hastaMuayeneListe(@RequestParam("oidHasta") Long oidHasta, String dilKodu) {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

		return new ResponseEntity<>(muayeneService.hastaMuayeneListe(oidHasta, dilKoduSecilen).toString(), HttpStatus.OK);
	}
	
	//Doktora dönen muayene listesi
	@GetMapping("doktorMuayeneListe")
	public ResponseEntity<?> doktorMuayeneListe(@RequestParam("oidDoktor") Long oidDoktor, String dilKodu) {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;
		
		return new ResponseEntity<>(muayeneService.doktorMuayeneListe(oidDoktor, dilKoduSecilen).toString(), HttpStatus.OK);
	}
	
	
	//Hasta Muayeneyi İptal etti
	@PostMapping("muayeneIptalEt")
	public ResponseEntity<?> muayeneIptalEt( @RequestParam("oidMuayene") Long oidMuayene, @RequestParam("oidIptalEden") Long oidIptalEden, String dilKodu) {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

	    return new ResponseEntity<>(muayeneService.muayeneIptalEt(oidMuayene, oidIptalEden, dilKoduSecilen), HttpStatus.OK);
	}

	
	@GetMapping("hastayaAcikDoktorGorusleriListe")
	public ResponseEntity<?> hastayaAcikDoktorGorusleriListe( @RequestParam("oidHasta") Long oidHasta, String dilKodu) {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

		return new ResponseEntity<>(muayeneService.hastayaAcikDoktorGorusleriListe(oidHasta, dilKoduSecilen).toString(), HttpStatus.OK);
	}

	@GetMapping("doktoraOzelDoktorGorusleriListe")
	public ResponseEntity<?> doktoraOzelDoktorGorusleriListe( @RequestParam("oidHasta") Long oidHasta, String dilKodu) {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

		return new ResponseEntity<>(muayeneService.doktoraOzelDoktorGorusleriListe(oidHasta, dilKoduSecilen).toString(), HttpStatus.OK);
	}
	
	
	@GetMapping("doktorYildizBilgileriListe")
	public ResponseEntity<?> doktorYildizBilgileriListe( @RequestParam("oidDoktor") Long oidDoktor, String dilKodu) {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

		return new ResponseEntity<>(muayeneService.doktorYildizBilgileriListe(oidDoktor, dilKoduSecilen).toString(), HttpStatus.OK);
	}	
		
	
	//Doktor Muayeneye not girerek kapattı 
	@PostMapping("doktorMuayeneKapat")
	public ResponseEntity<?> doktorMuayeneKapat( 
			@RequestParam("oidMuayene") Long oidMuayene, 
			@RequestParam("doktorOzelNotu") String doktorOzelNotu,
			@RequestParam("doktorAcikNotu") String doktorAcikNotu, String dilKodu) {

		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

	    return new ResponseEntity<>(muayeneService.doktorMuayeneKapat(oidMuayene, doktorOzelNotu, doktorAcikNotu, dilKoduSecilen), HttpStatus.OK);
	}

	
	//Hasta Muayeneye doktor için yorum-yıldız girerek kapattı 
	@PostMapping("hastaMuayeneKapat")
	public ResponseEntity<?> hastaMuayeneKapat( 
			@RequestParam("oidMuayene") Long oidMuayene, 
			@RequestParam("hastaYorum") String hastaYorum,
			@RequestParam("verilenYildiz") Byte verilenYildiz, String dilKodu) {

		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

	    return new ResponseEntity<>(muayeneService.hastaMuayeneKapat(oidMuayene, hastaYorum, verilenYildiz, dilKoduSecilen), HttpStatus.OK);
	}

	//Hasta Muayeneye giriş yaptı 
	@PostMapping("hastaMuayeneGirisSaatGuncelle")
	public ResponseEntity<?> hastaMuayeneGirisSaatGuncelle( 
			@RequestParam("oidMuayene") Long oidMuayene, String dilKodu) {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

	    return new ResponseEntity<>(muayeneService.hastaMuayeneGirisSaatGuncelle(oidMuayene, dilKoduSecilen), HttpStatus.OK);
	}

	//Doktor Muayeneye giriş yaptı 
	@PostMapping("doktorMuayeneGirisSaatGuncelle")
	public ResponseEntity<?> doktorMuayeneGirisSaatGuncelle( 
			@RequestParam("oidMuayene") Long oidMuayene, String dilKodu) {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;


	    return new ResponseEntity<>(muayeneService.doktorMuayeneGirisSaatGuncelle(oidMuayene, dilKoduSecilen), HttpStatus.OK);
	}

	
	
	
	
	
}
