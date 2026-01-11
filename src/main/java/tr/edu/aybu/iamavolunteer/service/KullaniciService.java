package tr.edu.aybu.iamavolunteer.service;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

import javax.mail.MessagingException;
import javax.mail.internet.AddressException;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.NoSuchMessageException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tr.edu.aybu.iamavolunteer.config.Consts;
import tr.edu.aybu.iamavolunteer.config.Consts.Eposta;
import tr.edu.aybu.iamavolunteer.config.Consts.KayitDurum;
import tr.edu.aybu.iamavolunteer.config.Consts.KullaniciDurum;
import tr.edu.aybu.iamavolunteer.config.Consts.KullaniciTur;
import tr.edu.aybu.iamavolunteer.config.EpostaSablon;
import tr.edu.aybu.iamavolunteer.exception.ApiRequestException;
import tr.edu.aybu.iamavolunteer.model.Kullanici;
import tr.edu.aybu.iamavolunteer.model.KullaniciBrans;
import tr.edu.aybu.iamavolunteer.repository.IKullaniciBransRepository;
import tr.edu.aybu.iamavolunteer.repository.IKullaniciRepository;
import tr.edu.aybu.iamavolunteer.security.Role;
import tr.edu.aybu.iamavolunteer.util.Utils;


/*
 * @author: bh 
 * @date: 27.07.2022
 * @time: 23:25
 * 
 * */
@Service
public class KullaniciService implements IKullaniciService {

	@Autowired
	private IKullaniciRepository userRepository;
	
	@Autowired
	private IKullaniciBransService kullaniciBransService;
	
	@Autowired
	private KullaniciBrans kullaniciBrans;
	
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	
//	@Autowired
//	private MessageSource messageSource;
	
	@Autowired	
	private Utils utils;
		
	@Autowired
	private EpostaService epostaServis;
	
	@Autowired
	private EpostaSablon epostaSablon;

	@Autowired
	private MobilAnasayfaService mobilAnasayfaService;
			
	@Autowired
	private IKullaniciBransRepository kullaniciBransRepository;	
	
	public void zorunlulukKontrol(Kullanici guncelKullanici, String dilKodu){
		
		//String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.hata.zorunluAlanEksik",null, LocaleUtils.toLocale(dilKodu) )).toString();
		String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.hata.zorunluAlanEksik",dilKodu) ).toString();
		
	//	if(guncelKullanici.getOid()==null)
		//	throw new ApiRequestException(hataMesaj1);
			
		if (guncelKullanici.getUsername()==null || guncelKullanici.getUsername().isEmpty()) 
			throw new ApiRequestException(hataMesaj0);
		
		if (guncelKullanici.getPassword()==null || guncelKullanici.getPassword().isEmpty()) 			
			throw new ApiRequestException(hataMesaj0);
		
		if (guncelKullanici.getAdi()==null || guncelKullanici.getAdi().isEmpty()) 			
			throw new ApiRequestException(hataMesaj0);
		
		if (guncelKullanici.getSoyadi()==null || guncelKullanici.getSoyadi().isEmpty()) 			
			throw new ApiRequestException(hataMesaj0);
		
		if (guncelKullanici.getDogumTarihi()==null) 			
			throw new ApiRequestException(hataMesaj0);
		
		if (guncelKullanici.getEposta()==null || guncelKullanici.getEposta().isEmpty()  ) 			
			throw new ApiRequestException(hataMesaj0);
		
		
	}
	
	@Override
	@Transactional
	public String kullaniciBilgileriKaydet(Kullanici guncelKullanici, short bransKod, String dilKodu)  {
		
		//Mesajlar
	//	String basariMesaj = utils.successResponse(messageSource.getMessage("apiresp.basari.kayitEdildi",null,  LocaleUtils.toLocale(dilKodu) )).toString();
	//	String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.hata.kayitEdilemedi",null, LocaleUtils.toLocale(dilKodu) )).toString();
	//	String hataMesaj1 = utils.failureResponse(messageSource.getMessage("apiresp.AuthenticationController.signUp.hata.epostaMevcut",null, LocaleUtils.toLocale(dilKodu) )).toString();
	//	String hataMesaj2 = utils.failureResponse(messageSource.getMessage("apiresp.KullaniciService.kaydet.hata.kullaniciAdiZatenMevcut",null, LocaleUtils.toLocale(dilKodu) )).toString();
		String basariMesaj = utils.successResponse( utils.languageDegerGetir("messages","apiresp.basari.kayitEdildi",dilKodu) ).toString();
		String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.hata.kayitEdilemedi",dilKodu) ).toString();
		String hataMesaj1 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.AuthenticationController.signUp.hata.epostaMevcut",dilKodu) ).toString();
		String hataMesaj2 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.KullaniciService.kaydet.hata.kullaniciAdiZatenMevcut",dilKodu) ).toString();
		String hataMesaj3 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.hata.zorunluAlanEksik",dilKodu) ).toString();
		
		
		try{
			zorunlulukKontrol(guncelKullanici, dilKodu);
			
			if (bransKod == 0)
		    	throw new ApiRequestException(hataMesaj3); 
			
		}
		catch(ApiRequestException ex) {
			throw ex;
		}
		
		try {
			
			Kullanici vtKullanici = findByOid(guncelKullanici.getOid());
					 
	        if(vtKullanici == null) { //yeni kullanıcı
	        	guncelKullanici.setPassword(passwordEncoder.encode(guncelKullanici.getPassword()));
	        	guncelKullanici.setKullaniciDurum( KullaniciDurum.pasif );
	        	guncelKullanici.setKayitDurum( KayitDurum.aktif );
	        	
	    		// kullanıcı varsa kayıt yapmasın.
	    		Optional<Kullanici> eposta = findByEposta(guncelKullanici.getEposta());
	    		if (eposta.isPresent())
	    			throw new ApiRequestException(hataMesaj1);
	    		Optional<Kullanici> kullanici = findByUsername(guncelKullanici.getUsername());
	    		if (kullanici.isPresent())
	    			throw new ApiRequestException(hataMesaj2);
	        	
	        }
	        
	        guncelKullanici.setRole(Role.USER);
        	guncelKullanici.setKayitZaman(LocalDateTime.now());
        	guncelKullanici.setAdi( Utils.capitalizeFirstLetter(guncelKullanici.getAdi()) );
        	guncelKullanici.setSoyadi( Utils.capitalizeFirstLetter(guncelKullanici.getSoyadi()) );
        	
        	guncelKullanici = userRepository.save(guncelKullanici);
        
        	
        	//Brans Ekleniyor:
        	kullaniciBrans.setOidKullanici(guncelKullanici.getOid());
        	kullaniciBrans.setBrans(bransKod);
        	kullaniciBrans.setKayitDurum( Consts.KayitDurum.aktif );
	    	kullaniciBrans.setKayitZaman( LocalDateTime.now() );
	    	kullaniciBransRepository.save( kullaniciBrans );        	
        	
        	
        	
        	 if(vtKullanici == null) { //yeni kullanıcı ise aktivasyon maili gönder
            		
            		JSONObject epostaBilgileri =  epostaSablon.yeniKullaniciEpostaHazirla(guncelKullanici, dilKodu);
            		String kime = epostaBilgileri.get("kime").toString();
            		String konu = epostaBilgileri.get("konu").toString();
            		String icerik = epostaBilgileri.get("icerik").toString();
            		
            		epostaServis.sendHtmlEmail( kime, konu, icerik );
        	 }
        	
		}
		catch(ApiRequestException ex) {
			throw ex;
		}
		catch(Exception ex) {
			ex.printStackTrace();
			throw new ApiRequestException(hataMesaj0);
		}
		
		JSONObject jObj = new JSONObject();
		jObj.put("mesaj", basariMesaj);
		jObj.put("oidKullanici", guncelKullanici.getOid());
		
		
		
		return jObj.toString();
	}

	
	@Override
	@Transactional
	public String kullaniciBilgileriGuncelle(Kullanici guncelKullanici, String dilKodu)  {
		
		//Mesajlar
		//String basariMesaj = utils.successResponse(messageSource.getMessage("apiresp.basari.kayitEdildi",null,  LocaleUtils.toLocale(dilKodu) )).toString();
		//String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.hata.kayitEdilemedi",null, LocaleUtils.toLocale(dilKodu) )).toString();
		String basariMesaj = utils.successResponse( utils.languageDegerGetir("messages","apiresp.basari.kayitEdildi",dilKodu) ).toString();
		String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.hata.kayitEdilemedi",dilKodu) ).toString();
		
		try{
			zorunlulukKontrol(guncelKullanici, dilKodu);
		}
		catch(ApiRequestException ex) {
			throw ex;
		}
		
				
		try {
			
        	guncelKullanici.setKayitZaman(LocalDateTime.now());
        	guncelKullanici.setKayitDurum(KayitDurum.aktif);
        	guncelKullanici = userRepository.save(guncelKullanici);
        	        	
		}catch(Exception ex) {
			ex.printStackTrace();
			throw new ApiRequestException(hataMesaj0);
		}
		
		JSONObject jObj = new JSONObject();
		jObj.put("mesaj", basariMesaj);
		jObj.put("oidKullanici", guncelKullanici.getOid());
		
		return jObj.toString();
	}

	
    @Override
    public String kullaniciBilgileriGetir(Long oid, String dilKodu) {
    	Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String username = auth.getName();
		Optional<Kullanici> optKul = findByUsername(username);
        return kullaniciToJSON(optKul, dilKodu).toString();
    }
	
	
	
	
	
	@Override
	public Optional<Kullanici> findByUsername(String username) {
		
		return userRepository.findByUsername(username);
	}
	
	@Override
	public Optional<Kullanici> findByEposta(String eposta) {
		
		return userRepository.findByEposta(eposta);
	}
	
	
	@Override
	public Kullanici findByOid(Long oid) {
		
		return userRepository.findByOid(oid);
	}

	
	public String bransAckGetir(Long oidKullanici, String bransPrm, String dilKodu) {
		
		if (bransPrm==null || bransPrm.isEmpty()) 
			return "";
		
		JSONArray jsonArr = new JSONArray( kullaniciBransService.kullaniciBransListe(oidKullanici, bransPrm, dilKodu) );
		String branslarStr="";
		for (int i = 0; i < jsonArr.length(); i++) {
		        JSONObject jsonObj = jsonArr.getJSONObject(i);
		        branslarStr += jsonObj.get("brans")+", ";
		}		 
		
		return branslarStr.substring(0, branslarStr.length()-2);
	}
	
	
	
	@Override
	public String profilGetirOid(Long Oid, String dilKodu) {

		JSONObject kullaniciObj = new JSONObject();
		
		//Mesajlar
		//JSONObject basariMesajObj = utils.successResponse(messageSource.getMessage("apiresp.basari.kayitGetirildi",null, LocaleUtils.toLocale(dilKodu) ));
		//String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.hata.kayitGetirilemedi",null, LocaleUtils.toLocale(dilKodu) )).toString();
		
		JSONObject basariMesajObj = utils.successResponse( utils.languageDegerGetir("messages","apiresp.basari.kayitGetirildi",dilKodu) );
		String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.hata.kayitGetirilemedi",dilKodu) ).toString();
		
		JSONObject retObj;
		try {
			kullaniciObj =  kullaniciToJSON(userRepository.findById(Oid), dilKodu);
		
			retObj = new JSONObject(kullaniciObj, JSONObject.getNames(kullaniciObj));
			for(String key : JSONObject.getNames(basariMesajObj))
			{
				retObj.put(key, basariMesajObj.get(key));
			}
		}
		catch(Exception ex) {
			ex.printStackTrace();
			throw new ApiRequestException(hataMesaj0);
		}
			
		
		return retObj.toString();
	}

	
	
	
	
	
	
	@Override
	@Transactional
	public String sifreGuncelle(String eskiSifre, String yeniSifre, String yeniSifre2, String dilKodu)  {
		
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String username = auth.getName();
		Optional<Kullanici> optKul = findByUsername(username);
		Kullanici  kullanici =  findByOid(optKul.get().getOid());
		
		//Mesajlar
		//String basariMesaj = utils.successResponse(messageSource.getMessage("apiresp.basari.kayitEdildi",null, LocaleUtils.toLocale(dilKodu) )).toString();
		//String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.hata.zorunluAlanEksik",null, LocaleUtils.toLocale(dilKodu) )).toString();
		//String hataMesaj1 = utils.failureResponse(messageSource.getMessage("apiresp.hata.kayitEdilemedi",null, LocaleUtils.toLocale(dilKodu) )).toString();
		String basariMesaj = utils.successResponse( utils.languageDegerGetir("messages","apiresp.basari.kayitEdildi",dilKodu) ).toString();
		String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.hata.zorunluAlanEksik",dilKodu) ).toString();
		String hataMesaj1 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.hata.kayitEdilemedi",dilKodu) ).toString();
		
		if (kullanici == null  ) {
			 throw new ApiRequestException(hataMesaj0);
	    }
		
		
		if (!passwordEncoder.matches(eskiSifre, kullanici.getPassword()) ) {
			 throw new ApiRequestException(hataMesaj1);
		}
		   
		
		
		if (!yeniSifre.equals(yeniSifre2)) 
			 throw new ApiRequestException(hataMesaj1);
		
	    
    	try {	 
    		 kullanici.setPassword(passwordEncoder.encode(yeniSifre));
    		 kullanici.setKayitZaman(LocalDateTime.now());
    		 userRepository.save(kullanici);
    	}
    	catch (Exception e) {
    		throw new ApiRequestException(hataMesaj1);
		}
	    
	    return basariMesaj;
    	
	}
	
	@Override
	@Transactional
	public String sifremiUnuttumSifreGuncelle(String eposta, String kod, String yeniSifre, String yeniSifre2, String dilKodu)  {
		
		Optional<Kullanici> optKul = findByEposta(eposta);
		Kullanici  kullanici =  findByOid(optKul.get().getOid());
		
		//Mesajlar
		//String basariMesaj = utils.successResponse(messageSource.getMessage("apiresp.basari.kayitEdildi",null, LocaleUtils.toLocale(dilKodu) )).toString();
		//String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.hata.zorunluAlanEksik",null, LocaleUtils.toLocale(dilKodu) )).toString();
		//String hataMesaj1 = utils.failureResponse(messageSource.getMessage("apiresp.hata.kayitEdilemedi",null, LocaleUtils.toLocale(dilKodu) )).toString();
		String basariMesaj = utils.successResponse( utils.languageDegerGetir("messages","apiresp.basari.kayitEdildi",dilKodu) ).toString();
		String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.hata.zorunluAlanEksik",dilKodu) ).toString();
		String hataMesaj1 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.hata.kayitEdilemedi",dilKodu) ).toString();
		
		if (kullanici == null  ) {
			 throw new ApiRequestException(hataMesaj0);
	    }
		
		
		if ( !kullanici.getSifremiUnuttumKod().equals( kod ) ) {
			 throw new ApiRequestException(hataMesaj1);
		}
		
		
		if (!yeniSifre.equals(yeniSifre2)) 
			 throw new ApiRequestException(hataMesaj1);
		
	    
    	try {	 
    		 kullanici.setPassword(passwordEncoder.encode(yeniSifre));
    		 kullanici.setKayitZaman(LocalDateTime.now());
    		 userRepository.save(kullanici);
    	}
    	catch (Exception e) {
    		throw new ApiRequestException(hataMesaj1);
		}
	    
	    return basariMesaj;
    	
	}
	
	
	@Override
	@Transactional
	public String sifremiUnuttumEpostaKodGonder(String eposta, String dilKodu)  {
		
		Optional<Kullanici> optKul = findByEposta(eposta);
		
		
		//Mesajlar
		//String basariMesaj = utils.successResponse(messageSource.getMessage("apiresp.basari.islem",null, LocaleUtils.toLocale(dilKodu) )).toString();
		//String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.hata.islem",null, LocaleUtils.toLocale(dilKodu) )).toString();
		String basariMesaj = utils.successResponse( utils.languageDegerGetir("messages","apiresp.basari.islem",dilKodu) ).toString();
		String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.hata.islem",dilKodu) ).toString();
		String hataMesaj1 = utils.failureResponse( utils.languageDegerGetir("messages","eposta.sifrenuttum.hata.kullaniciAktifDegil",dilKodu) ).toString();



		if (optKul.isEmpty() ) {
			 throw new ApiRequestException(hataMesaj0);
	    }
		else {
			
			Random rand = new Random();
			int kod1 = rand.nextInt(9);
			int kod2 = rand.nextInt(9);
			int kod3 = rand.nextInt(9);
			int kod4 = rand.nextInt(9);			
			String kod = ""+kod1+kod2+kod3+kod4;
			
			Kullanici  kullanici =  findByOid(optKul.get().getOid());
			
			if (kullanici.getKullaniciDurum() != Consts.KullaniciDurum.aktif ) {
				 throw new ApiRequestException(hataMesaj1);
			}
			
			
			
			kullanici.setSifremiUnuttumKod(kod);
	
			userRepository.save(kullanici);
			
			
			JSONObject epostaBilgileri;
			try {
				/*
				epostaBilgileri = epostaSablon.bilgilendirmeEpostaHazirla( kullanici, Eposta.bilgiResim, 
						messageSource.getMessage("eposta.sifremiUnuttum.konu",null, LocaleUtils.toLocale(dilKodu) ), 
						messageSource.getMessage("eposta.sifremiUnuttum.bilgilendirme", null, LocaleUtils.toLocale(dilKodu) )+" "+kullanici.getUsername()+" / "+kod ,  dilKodu);
				*/
				
				epostaBilgileri = epostaSablon.bilgilendirmeEpostaHazirla( kullanici, Eposta.bilgiResim, 
						utils.languageDegerGetir("messages","eposta.sifremiUnuttum.konu",dilKodu), 
						utils.languageDegerGetir("messages","eposta.sifremiUnuttum.bilgilendirme",dilKodu) +" "+kullanici.getUsername()+" / "+kod ,  dilKodu);

	    		String kime = epostaBilgileri.get("kime").toString();
	    		String konu = epostaBilgileri.get("konu").toString();
	    		String icerik = epostaBilgileri.get("icerik").toString()+" "+kod;
	    		epostaServis.sendHtmlEmail( kime, konu, icerik );			            
			
			} catch (UnsupportedEncodingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (NoSuchMessageException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (AddressException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (MessagingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} 
			
			
			return basariMesaj;
		}
	}
	
	
	@Override
	public String sifremiUnuttumKodKontrol(String eposta, String dilKodu, String kod)  {
		
		Optional<Kullanici> optKul = findByEposta(eposta);
		
		//Mesajlar
		//String basariMesaj = utils.successResponse(messageSource.getMessage("apiresp.basari.islem",null, LocaleUtils.toLocale(dilKodu) )).toString();
		//String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.hata.islem",null, LocaleUtils.toLocale(dilKodu) )).toString();
		String basariMesaj = utils.successResponse( utils.languageDegerGetir("messages","apiresp.basari.islem",dilKodu) ).toString();
		String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.hata.islem",dilKodu) ).toString();
		
		if (optKul.isEmpty() ) {
			 throw new ApiRequestException(hataMesaj0);
	    }
		else {
			
			Kullanici  kullanici =  findByOid(optKul.get().getOid());
			if ( kullanici.getSifremiUnuttumKod().equals(kod)  )
				return basariMesaj;
			else
				return hataMesaj0;
			
		}
	}
	
	
	
	
	
	
	
	
public JSONObject kullaniciToJSON(Optional<Kullanici> kullanici, String dilKodu) {
		
		JSONObject obj = new JSONObject();
		

		//Ortak verilen alanlar
		obj.put("oid", kullanici.get().getOid());
		obj.put("adi", kullanici.get().getAdi());
		obj.put("soyadi", kullanici.get().getSoyadi());
		obj.put("username", kullanici.get().getUsername());
		obj.put("cinsiyetKod", kullanici.get().getCinsiyet());
		obj.put("dogumTarihi", kullanici.get().getDogumTarihi());
		obj.put("eposta", kullanici.get().getEposta());
		obj.put("ulkeKod", kullanici.get().getUlkesi());
		obj.put("ilKod", kullanici.get().getIli());
		obj.put("ilceKod", kullanici.get().getIlce());
		obj.put("kanGrubuKod", kullanici.get().getKanGrubu());
		obj.put("kanGrubu", utils.parametreDegerGetir("kangrubu", kullanici.get().getKanGrubu(), dilKodu)); 
		obj.put("kayitDurum", kullanici.get().getKayitDurum());
		obj.put("kayitZaman", kullanici.get().getKayitZaman());
		obj.put("kullaniciDurum", kullanici.get().getKullaniciDurum());
		obj.put("kullaniciTur", kullanici.get().getKullaniciTur());
		obj.put("role", kullanici.get().getRole()); 
		obj.put("tel", kullanici.get().getTel());
		obj.put("token", kullanici.get().getToken());
		obj.put("oidFoto", kullanici.get().getOidFoto());
		obj.put("role", kullanici.get().getRole());
		obj.put("password", kullanici.get().getPassword());

		obj.put("calismaYeri", kullanici.get().getCalismaYeri());
		obj.put("web", kullanici.get().getWeb());
		obj.put("linkedin", kullanici.get().getLinkedin());
		obj.put("mezuniyetBilgisi", kullanici.get().getMezuniyetBilgisi());
		obj.put("doktorTescilNo", kullanici.get().getDoktorTescilNo());
		
		obj.put("kronikRahatsizliklar", kullanici.get().getKronikRahatsizliklar());
		
		
        //Kodlara ait parametre değerleri getiriliyor
        int ulkeKod = kullanici.get().getUlkesi(); 
		obj.put("ulkesi", utils.parametreDegerGetir("ulke", ulkeKod , dilKodu)) ;        
        
		int ilKod = kullanici.get().getIli();
		obj.put("ili", utils.parametreDegerGetir("il."+ulkeKod, ilKod , dilKodu)) ;        
        
		int ilceKod = kullanici.get().getIlce();
		obj.put("ilcesi", utils.parametreDegerGetir("il."+ulkeKod+"."+ilKod, ilceKod, dilKodu)) ;        
        
		obj.put("cinsiyet", utils.parametreDegerGetir("cinsiyet", kullanici.get().getCinsiyet(), dilKodu)) ;        
		
		String bransPrm = "";
		byte kullTur = kullanici.get().getKullaniciTur();
		if (kullTur==KullaniciTur.doktor)
			bransPrm = "doktorbrans";
		if (kullTur==KullaniciTur.diyetisyen)
			bransPrm = "diyetisyenbrans";
		
		//Branslar getiriliyor:
		obj.put("brans", bransAckGetir( kullanici.get().getOid(), bransPrm, dilKodu) ); 
		
		
		//kullanıcı doktorsa performans puanları getiriliyor:
		if (kullanici.get().getKullaniciTur()==Consts.KullaniciTur.doktor) {
			String jsonStr = mobilAnasayfaService.favoriDoktorDetayListe(kullanici.get().getOid(), dilKodu).toString().replace("[","").replace("]","");
			JSONObject json = new JSONObject( jsonStr );
			obj.put("baktigiHastaSayisi", json.get("baktigiHastaSayisi")  ); 
			obj.put("yildizOrtalamasi", json.get("yildizOrtalamasi")  ); 
			obj.put("performansPuan", json.get("performansPuan")  ); 
		}
		else {
			obj.put("baktigiHastaSayisi", "0"  ); 
			obj.put("yildizOrtalamasi", "0"  ); 
			obj.put("performansPuan", "0"  ); 
			
		}
			
		
		
		return obj;
	}	 
		
	
	
	
	@Override
	@Transactional
	public void makeAdmin(String username) {
		
		userRepository.updateUserRole(username, Role.ADMIN);
	}


	@Override
	@Transactional
	public String kullaniciHesapAktivasyon(String encodedStr, String dilKodu) {
		
		//JSONObject hata = utils.failureResponse(messageSource.getMessage("apiresp.KullaniciService.kullaniciHesapAktivasyon.hata.aktivasyonGerceklesmedi",null, LocaleUtils.toLocale(dilKodu) ));
		//JSONObject konu = utils.failureResponse(messageSource.getMessage("apiresp.KullaniciService.kullaniciHesapAktivasyon.konu",null, LocaleUtils.toLocale(dilKodu) ));
		//JSONObject Bilgilendirme = utils.failureResponse(messageSource.getMessage("apiresp.KullaniciService.kullaniciHesapAktivasyon.bilgilendirme",null, LocaleUtils.toLocale(dilKodu) ));
		JSONObject hata = utils.failureResponse(utils.languageDegerGetir("messages","apiresp.KullaniciService.kullaniciHesapAktivasyon.hata.aktivasyonGerceklesmedi",dilKodu ));
		JSONObject konu = utils.failureResponse(utils.languageDegerGetir("messages","apiresp.KullaniciService.kullaniciHesapAktivasyon.konu", dilKodu ));
		JSONObject Bilgilendirme = utils.failureResponse(utils.languageDegerGetir("messages","apiresp.KullaniciService.kullaniciHesapAktivasyon.bilgilendirme",dilKodu ));
		
// String encodedStr = URLEncoder.encode( kullanici.getOid()+"_"+kullanici.getPassword() , );    		
		
		String donusBilgileriHata="";
		String donusBilgileriBasari="";
		try {
			donusBilgileriHata = epostaSablon.bilgilendirmeEpostaHazirla(null, Eposta.hataResim, konu.get("messageTxt").toString(), hata.get("messageTxt").toString(),  dilKodu).get("icerik").toString();
			donusBilgileriBasari = epostaSablon.bilgilendirmeEpostaHazirla(null, Eposta.bilgiResim, konu.get("messageTxt").toString(), Bilgilendirme.get("messageTxt").toString(),  dilKodu).get("icerik").toString();
		} catch (UnsupportedEncodingException e1) {
			
			e1.printStackTrace();
		}
		String donusBilgiStr = donusBilgileriBasari;
		
		try {
	   		
			String decodedStr = URLDecoder.decode(encodedStr, StandardCharsets.UTF_8.toString());
			
			String[] bilgi = decodedStr.split("_");
			Long oidKullanici =  Long.parseLong( bilgi[0] );
			String sifre =  bilgi[1];

			Kullanici  kullanici =  findByOid( oidKullanici );
			
			if (kullanici==null || !kullanici.getPassword().equals( sifre ))
				donusBilgiStr = donusBilgileriHata;
			else {
				userRepository.kullaniciaktifEt(oidKullanici);
			}	

		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
			donusBilgiStr = donusBilgileriHata;
		} 
		
		
		
		return donusBilgiStr;
	}
	
	
}
