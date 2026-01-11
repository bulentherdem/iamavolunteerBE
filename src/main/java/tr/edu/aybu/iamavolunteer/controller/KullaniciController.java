package tr.edu.aybu.iamavolunteer.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import tr.edu.aybu.iamavolunteer.model.Kullanici;
import tr.edu.aybu.iamavolunteer.model.KullaniciBrans;
import tr.edu.aybu.iamavolunteer.service.IKullaniciBransService;
import tr.edu.aybu.iamavolunteer.service.IKullaniciService;



/*
 * @author: bh 
 * @date: 30.06.2022
 * @time: 00:44
 * 
 * */

@RestController
@RequestMapping(value="/api/kullanici",
				produces = "text/plain;charset=UTF-8") //prepath
public class KullaniciController {
	
	@Autowired
	private IKullaniciService kullaniciService;

	
	/* kullanılmıyor
	@GetMapping("profilGetirOid")
	public ResponseEntity<?> profilGetirOid( @RequestParam("oid") Long oid, String dilKodu) {
				
		return new ResponseEntity<>(kullaniciService.profilGetirOid(oid, dilKodu).toString(), HttpStatus.OK);
	}
	 */
	
	
	
	@PostMapping("sifreGuncelle")
	public ResponseEntity<?> sifreGuncelle( @RequestParam("eskiSifre") String eskiSifre, 
			 										 @RequestParam("yeniSifre") String yeniSifre, 
			 										@RequestParam("yeniSifre2") String yeniSifre2,
			 										String dilKodu) {
		
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;
		return new ResponseEntity<String>(kullaniciService.sifreGuncelle(eskiSifre, yeniSifre, yeniSifre2, dilKoduSecilen), HttpStatus.OK);
	}
	
	@PostMapping("sifremiUnuttumSifreGuncelle")
	public ResponseEntity<?> sifremiUnuttumSifreGuncelle(   @RequestParam("eposta") String eposta, String yeniSifre, String yeniSifre2, String dilKodu, String kod) {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

		return new ResponseEntity<String>(kullaniciService.sifremiUnuttumSifreGuncelle(eposta, kod, yeniSifre, yeniSifre2, dilKoduSecilen), HttpStatus.OK);
	}
	
	
	@PostMapping("sifremiUnuttumEpostaKodGonder")
	public ResponseEntity<?> sifremiUnuttumEpostaKodGonder( @RequestParam("eposta") String eposta, String dilKodu) {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

		return new ResponseEntity<String>(kullaniciService.sifremiUnuttumEpostaKodGonder(eposta, dilKoduSecilen), HttpStatus.OK);
	}
	

	@GetMapping("sifremiUnuttumKodKontrol")
	public ResponseEntity<?> sifremiUnuttumKodKontrol( @RequestParam("eposta") String eposta, String dilKodu, String kod) {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

		return new ResponseEntity<String>(kullaniciService.sifremiUnuttumKodKontrol(eposta, dilKoduSecilen, kod), HttpStatus.OK);
	}
	
	
	
	
	
	
	@PostMapping("kullaniciBilgileriKaydet")
	public ResponseEntity<?>  kullaniciBilgileriKaydet(@RequestBody Kullanici user, short bransKod, String dilKodu) throws Exception{
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		String userName = authentication.getName();
		
		//Oturum açan kullanıcı sadece kendi kullanıcısını güncelleyebilsin. 
		if (!userName.equals(user.getUsername()))
			return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
			
		try {
			return new ResponseEntity<> (kullaniciService.kullaniciBilgileriKaydet(user, bransKod,  dilKoduSecilen), HttpStatus.OK);
			
		}catch(Exception e) {
			return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
		
	}
	
	@PostMapping("kullaniciBilgileriGuncelle")
	public ResponseEntity<?>  kullaniciBilgileriGuncelle(@RequestBody Kullanici user, String dilKodu) throws Exception{
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		String userName = authentication.getName();
		
		//Oturum açan kullanıcı sadece kendi kullanıcısını güncelleyebilsin. 
		if (!userName.equals(user.getUsername()))
			return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
			
		try {
			return new ResponseEntity<> (kullaniciService.kullaniciBilgileriGuncelle(user,  dilKoduSecilen), HttpStatus.OK);
			
		}catch(Exception e) {
			return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
		
	}
	
	@GetMapping("kullaniciBilgileriGetir") 
	public ResponseEntity<?> kullaniciBilgileriGetir( @RequestParam("oid") Long oid, String dilKodu ) {
		
		String dilKoduSecilen = "en";
	
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

		return new ResponseEntity<>(kullaniciService.kullaniciBilgileriGetir(oid, dilKoduSecilen).toString(), HttpStatus.OK);
		
	}	


	
	////////////////////////////////////////////////
	///// KULLANICI BRANŞ İŞLEMLERİ
	////////////////////////////////////////////////
	
	@Autowired
	private IKullaniciBransService kullaniciBransService;
	
	//Doktor-Diyetisyen seçilen Branşı ekle
	@PostMapping("bransEkle")
	public ResponseEntity<?> bransEkle( KullaniciBrans kullaniciBrans, String dilKodu) {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

	    return new ResponseEntity<String>(kullaniciBransService.bransEkle(kullaniciBrans, dilKoduSecilen), HttpStatus.OK);
	}
	
	//Doktor-Diyetisyen seçilen Branşı ekle
	@PostMapping("bransSil")
	public ResponseEntity<?> bransSil( @RequestParam("oidBrans") Long oidBrans,  @RequestParam("oidKullanici") Long oidKullanici, String dilKodu) {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

	    return new ResponseEntity<String>(kullaniciBransService.bransSil (oidKullanici, oidBrans, dilKoduSecilen), HttpStatus.OK);
	}	
	
	// Randevu oluşturan kendi randevularını görebilir
	@GetMapping("kullaniciBransListe")
    public ResponseEntity<?> kullaniciBransListe(@RequestParam("oidKullanici") Long oidKullanici, @RequestParam("bransPrm") String bransPrm, String dilKodu)    {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

        return ResponseEntity.ok(kullaniciBransService.kullaniciBransListe(oidKullanici, bransPrm, dilKoduSecilen));
    }
	
	// Randevu oluşturan kendi randevularını görebilir("brans1, brans2 .." şeklinde döner )
	@GetMapping("kullaniciBransListeStr")
    public ResponseEntity<?> kullaniciBransListeStr(@RequestParam("oidKullanici") Long oidKullanici, @RequestParam("bransPrm") String bransPrm, String dilKodu)    {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

        return ResponseEntity.ok( kullaniciService.bransAckGetir(oidKullanici, bransPrm, dilKoduSecilen));
    }
	
	
	
	
}
