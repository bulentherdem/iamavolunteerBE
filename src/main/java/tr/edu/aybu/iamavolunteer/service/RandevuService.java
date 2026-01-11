package tr.edu.aybu.iamavolunteer.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tr.edu.aybu.iamavolunteer.config.Consts;
import tr.edu.aybu.iamavolunteer.config.Consts.Eposta;
import tr.edu.aybu.iamavolunteer.config.EpostaSablon;
import tr.edu.aybu.iamavolunteer.exception.ApiRequestException;
import tr.edu.aybu.iamavolunteer.model.Kullanici;
import tr.edu.aybu.iamavolunteer.model.Randevu;
import tr.edu.aybu.iamavolunteer.repository.IKullaniciRepository;
import tr.edu.aybu.iamavolunteer.repository.IMuayeneRepository;
import tr.edu.aybu.iamavolunteer.repository.IRandevuRepository;
import tr.edu.aybu.iamavolunteer.repository.querylist.IDoktorMuayeneItem;
import tr.edu.aybu.iamavolunteer.repository.querylist.IRandevuAramaItem;
import tr.edu.aybu.iamavolunteer.repository.querylist.IRandevularimListeItem;
import tr.edu.aybu.iamavolunteer.util.Utils;

/*
 * @author: bh 
 * @date: 03.09.2022
 * @time: 18:07
 * 
 * */
@Service
public class RandevuService implements IRandevuService {

//	@Autowired
//	private EpostaService epostaService;

	@Autowired
	private KullaniciService kullaniciService;

	@Autowired
	private IRandevuRepository randevuRepository;
	
	@Autowired
	private IMuayeneRepository muayeneRepository;
	
	@Autowired
	private IKullaniciRepository kullaniciRepository;
	
//	@Autowired
//	private MessageSource messageSource;
	
	@Autowired
	private EpostaSablon epostaSablon;
	
	@Autowired
	private Utils utils;
	
  	@Autowired
	private EpostaService eposta;

  	
  	public JSONObject kullaniciToJSON(Optional<Randevu> randevu) {

		
		JSONObject obj = new JSONObject();
		
		obj.put("oid", randevu.get().getOid());
		obj.put("kayitDurum", randevu.get().getKayitDurum());
		obj.put("randevuDurum", randevu.get().getRandevuDurum());
		obj.put("oidRandevuVeren", randevu.get().getOidRandevuVeren());
		obj.put("baslama", randevu.get().getBaslamaSaat());
		obj.put("bitis", randevu.get().getBitisSaat());
		obj.put("kayitZaman", randevu.get().getKayitZaman());
		
		return obj;
	}	 
	
	
	public void randevuKaydetZorunlulukKontrolleri(Randevu randevu, String dilKodu )  {
		
	//	String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.hata.zorunluAlanEksik",null, LocaleUtils.toLocale(dilKodu) )).toString();
		String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.hata.zorunluAlanEksik",dilKodu) ).toString();

		if (randevu.getBaslamaSaat()==null ||
			randevu.getBitisSaat()==null ||
			randevu.getRandevuTarih()==null ||
			randevu.getOidRandevuVeren()==null ) {
			
			throw new ApiRequestException(hataMesaj0); 
		}
		
	}
		
	public void randevuVerenKontrol(Randevu randevu, String dilKodu )  {
		
	//	String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.hata.kayitEdilemedi",null, LocaleUtils.toLocale(dilKodu) )).toString();
		String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.hata.kayitEdilemedi",dilKodu) ).toString();

		Kullanici randevuVeren = kullaniciService.findByOid(randevu.getOidRandevuVeren());

		// randevu veren kullanıcı tablosunda bulunamadı!
		if (randevuVeren==null)
	    	throw new ApiRequestException(hataMesaj0); 
			
		// randevu kaydeden doktor ya da diyetisyen olabilir.
		if (randevuVeren.getKullaniciTur() != Consts.KullaniciTur.doktor && randevuVeren.getKullaniciTur() != Consts.KullaniciTur.diyetisyen )
	    	throw new ApiRequestException(hataMesaj0); 
		
	}
		
	public void saatKontrol(Randevu randevu, String dilKodu )  {
		
	//	String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.randevuService.randevuOlustur.hata.baslamaBitistenSonraOlamaz",null, LocaleUtils.toLocale(dilKodu) )).toString();
		String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.randevuService.randevuOlustur.hata.baslamaBitistenSonraOlamaz",dilKodu) ).toString();

	    if ( randevu.getBaslamaSaat().isAfter(randevu.getBitisSaat()) ) 
	    	throw new ApiRequestException(hataMesaj0); 
		
	}
		
	
	public void kesisenRandevuKontrol(Randevu randevu, String dilKodu )  {
		// String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.randevuService.randevuOlustur.hata.randevuKesisti",null, LocaleUtils.toLocale(dilKodu) )).toString();
		String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.randevuService.randevuOlustur.hata.randevuKesisti",dilKodu) ).toString();

    	if ( randevuRepository.verilenRandevuKesisti(randevu.getOidRandevuVeren(), randevu.getRandevuTarih(), randevu.getBaslamaSaat(), randevu.getBitisSaat()) > 0 )
	    	throw new ApiRequestException(hataMesaj0);
		
	}
		
	
	public void gecmisTarihliRandevuKontrol(Randevu randevu, String dilKodu )  {
		
	//	String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.randevuService.randevuOlustur.hata.gecmisTarihliRandevu",null, LocaleUtils.toLocale(dilKodu) )).toString();
		String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.randevuService.randevuOlustur.hata.gecmisTarihliRandevu",dilKodu) ).toString();
		
		if ( randevu.getRandevuTarih().isBefore(LocalDate.now()) )		
	    	throw new ApiRequestException(hataMesaj0);

	}
		
	
	
	
	@Override
	@Transactional  // Yeni Randevu kaydet 
	public String randevuKaydet(Randevu randevu, String dilKodu )  {
		//Mesajlar:
		//String basariMesaj = utils.successResponse(messageSource.getMessage("apiresp.basari.kayitEdildi",null, LocaleUtils.toLocale(dilKodu) )).toString();
		//String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.hata.kayitEdilemedi",null, LocaleUtils.toLocale(dilKodu) )).toString();
		String basariMesaj = utils.successResponse( utils.languageDegerGetir("messages","apiresp.basari.kayitEdildi",dilKodu) ).toString();
		String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.hata.kayitEdilemedi",dilKodu) ).toString();
	
		// Yeni Kayıtsa oid null olmalı
		if (randevu.getOid() != null  ) 
	    	throw new ApiRequestException(hataMesaj0); 

		// Doktor randevu  sistem iptalleri: 
		randevuRepository.doktorRandevuSistemIptal();
		
		try {
			//zorunluluk kontrolleri
			randevuKaydetZorunlulukKontrolleri(randevu, dilKodu);
			
			// randevu kaydeden doktor ya da diyetisyen olabilir.
			randevuVerenKontrol(randevu, dilKodu);
			
			//Saatlerin kontrolü:
			saatKontrol(randevu, dilKodu);
	
		    //kesişen randevu kontrolü 
			kesisenRandevuKontrol(randevu, dilKodu);
		    
			//Bugünden önceki bir tarih için randevu verilemez
			gecmisTarihliRandevuKontrol(randevu, dilKodu);
		}
		catch(ApiRequestException exApi) {
			throw exApi;
		}
		
		
	    try {
	    	randevu.setKayitDurum( Consts.KayitDurum.aktif );
	    	randevu.setRandevuDurum( Consts.RandevuDurum.bosta ) ;
			randevu.setKayitZaman( LocalDateTime.now() );			
			randevuRepository.save(randevu);
			
	    }
	    catch(Exception ex) {
	    	System.out.println(ex.getLocalizedMessage());
	    	throw new ApiRequestException(hataMesaj0);
	    }
	    
	    return basariMesaj;		
	}

	
	
	

	@Override
	@Transactional
    public String randevularimListe(Long oidDoktor, String dilKodu)
    {   
		//Mesajlar:
		//String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.hata.kayityok",null, LocaleUtils.toLocale(dilKodu) )).toString();
		String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.hata.kayityok",dilKodu) ).toString();
			
		// Doktor randevu  sistem iptalleri: 
		randevuRepository.doktorRandevuSistemIptal();
		
		List<IRandevularimListeItem> liste = randevuRepository.randevularimListe( oidDoktor );
		
		if (liste.isEmpty())
			throw new ApiRequestException(hataMesaj0);

		JSONArray jListe = new JSONArray();
		
		liste.forEach((obj) -> { 
			JSONObject jObj = new JSONObject(); 
				jObj.put("oidRandevu", obj.getOidRandevu());
				jObj.put("oidMuayene", obj.getOidMuayene());
				jObj.put("randevuTarih", obj.getRandevuTarih());
				jObj.put("baslamaSaat", obj.getBaslamaSaat());
				jObj.put("bitisSaat", obj.getBitisSaat());
				jListe.put(jObj);
			});
		
		return jListe.toString();			
    }	
	
	@Override
	@Transactional
   public String doktorRandevuListe(Long oidDoktor, String dilKodu)
    {   
		//Mesajlar:
	//	String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.hata.kayityok",null, LocaleUtils.toLocale(dilKodu) )).toString();
		String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.hata.kayityok",dilKodu) ).toString();
		
		// Doktor randevu  sistem iptalleri: 
		randevuRepository.doktorRandevuSistemIptal();

		
		Kullanici kullanici;
	    try {
	    	 kullanici =  kullaniciService.findByOid(oidDoktor);		
	    }
	    catch(Exception ex) {
	    	throw new ApiRequestException(hataMesaj0);
	    }		
		
		List<IRandevularimListeItem> liste = randevuRepository.randevularimListe(oidDoktor);
		
		if (liste.isEmpty())
			throw new ApiRequestException(hataMesaj0);

		JSONArray jListe = new JSONArray();
		
		liste.forEach((obj) -> { 
			JSONObject jObj = new JSONObject(); 
				jObj.put("oidDoktor", kullanici.getOid());
				jObj.put("doktorAdi", kullanici.getAdi());
				jObj.put("doktorSoyadi", kullanici.getSoyadi());
				jObj.put("oidRandevu", obj.getOidRandevu());
				jObj.put("oidMuayene", obj.getOidMuayene());
				jObj.put("randevuTarih", obj.getRandevuTarih());
				jObj.put("baslamaSaat", obj.getBaslamaSaat());
				jObj.put("bitisSaat", obj.getBitisSaat());
				jListe.put(jObj);
			});
		
		return jListe.toString();			
    }	
	
	
	@Override
    public String randevuAramaListe(String tarih1, String tarih2, short ulkesi, short ili, Long oidRandevuVeren, short brans, String dilKodu)
    {   
		//Mesajlar:
	//	String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.hata.zorunluAlanEksik",null, LocaleUtils.toLocale(dilKodu) )).toString();
	//	String hataMesaj1 = utils.failureResponse(messageSource.getMessage("apiresp.hata.kayityok",null, LocaleUtils.toLocale(dilKodu) )).toString();
		String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.hata.zorunluAlanEksik",dilKodu) ).toString();
		String hataMesaj1 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.hata.kayityok",dilKodu) ).toString();
		
		if (brans==0)
			throw new ApiRequestException(hataMesaj0);
		
		List<IRandevuAramaItem> liste = randevuRepository.randevuAramaListe(tarih1, tarih2, ulkesi, ili, oidRandevuVeren, brans );
		
		if (liste.isEmpty())
			throw new ApiRequestException(hataMesaj1);

		JSONArray jListe = new JSONArray();
		
		liste.forEach((obj) -> { 
			JSONObject jObj = new JSONObject(); 
				jObj.put("oidDoktor", obj.getOidDoktor());
				jObj.put("doktorAdi", obj.getDoktorAdi());
				jObj.put("doktorSoyadi", obj.getDoktorSoyadi());
				jObj.put("oidRandevu", obj.getOidRandevu());
				jObj.put("randevuTarih", obj.getRandevuTarihi());
				jObj.put("baslamaSaat", obj.getBaslamaSaat());
				jObj.put("bitisSaat", obj.getBitisSaat());				
				jObj.put("brans", utils.parametreTopluDegerGetir("doktorbrans", obj.getBrans(), dilKodu)) ; 
				jObj.put("ulkesi", utils.parametreTopluDegerGetir("ulke", obj.getUlkesi(), dilKodu)) ; 
				jObj.put("ili", utils.parametreTopluDegerGetir("il."+obj.getUlkesi(), obj.getIli(), dilKodu)) ; 
				
				jListe.put(jObj);
		});
		
		return jListe.toString();				
	
    }	

	
	@Override
	@Transactional
	public String randevuIptalEt(Long oidRandevu, String dilKodu)  {
		
		//Mesajlar:
	//	String basariMesaj = utils.successResponse(messageSource.getMessage("apiresp.basari.kayitEdildi",null, LocaleUtils.toLocale(dilKodu) )).toString();
	//	String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.hata.kayitEdilemedi",null, LocaleUtils.toLocale(dilKodu) )).toString();
		String basariMesaj = utils.successResponse( utils.languageDegerGetir("messages","apiresp.basari.kayitEdildi",dilKodu) ).toString();
		String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.hata.kayitEdilemedi",dilKodu) ).toString();
		
//		String randevuIptalkonu = utils.failureResponse(messageSource.getMessage("eposta.randevuIptal.konu",null, LocaleUtils.toLocale(dilKodu) )).toString();
//		String randevuIptalBilgilendirme = utils.failureResponse(messageSource.getMessage("eposta.randevuIptal.bilgilendirme",null, LocaleUtils.toLocale(dilKodu) )).toString();
		String randevuIptalkonu = utils.languageDegerGetir("messages","eposta.randevuIptal.konu",dilKodu) ;
		String randevuIptalBilgilendirme = utils.languageDegerGetir("messages","eposta.randevuIptal.bilgilendirme",dilKodu) ;
		
		
		if (oidRandevu==null )
			throw new ApiRequestException(hataMesaj0);
		
		//randevu VT'de var mı?
		Optional<Randevu> vtRandevu = randevuRepository.findById( oidRandevu );
		if ( vtRandevu.isEmpty() )
	    	throw new ApiRequestException(hataMesaj0); 
		
		try {

			int randevuIptalAdet = randevuRepository.randevuIptalEt(oidRandevu);
			if (randevuIptalAdet==0)
				throw new ApiRequestException(hataMesaj0);
			
			IDoktorMuayeneItem item = muayeneRepository.doktorMuayeneGetir(vtRandevu.get().getOid());
			
			if (item.getOidMuayene()!=null) {
				
				int muayeneIptalAdet = muayeneRepository.doktorMmuayeneIptalEt(oidRandevu, vtRandevu.get().getOidRandevuVeren());
				if (muayeneIptalAdet==0)
					throw new ApiRequestException(hataMesaj0);
				
				Kullanici kullaniciHasta = kullaniciRepository.findByOid( Long.parseLong( item.getOidHasta() ) );
				
				
				// doktor muayene iptali yaptı, hastaya mail at:
				String bildirim = vtRandevu.get().getRandevuTarih()+" "+vtRandevu.get().getBaslamaSaat() +" >> "+ randevuIptalBilgilendirme;
        		JSONObject epostaBilgileri =  epostaSablon.bilgilendirmeEpostaHazirla(kullaniciHasta,  Eposta.bilgiResim, randevuIptalkonu, bildirim,  dilKodu); 
        		String kime = epostaBilgileri.get("kime").toString();
        		String konu = epostaBilgileri.get("konu").toString();
        		String icerik = epostaBilgileri.get("icerik").toString();
	       		eposta.sendHtmlEmail( kime, konu, icerik );			            
				
			}
			
			Kullanici kullaniciDoktor = kullaniciRepository.findByOid( Long.parseLong( item.getOidDoktor() ) );
			
			// doktor randevu iptali yaptı, kendisine mail at:
			String bildirim = vtRandevu.get().getRandevuTarih()+" "+vtRandevu.get().getBaslamaSaat() +" >> "+ randevuIptalBilgilendirme;
    		JSONObject epostaBilgileri =  epostaSablon.bilgilendirmeEpostaHazirla(kullaniciDoktor, Eposta.bilgiResim, randevuIptalkonu ,bildirim,  dilKodu); 
    		String kime = epostaBilgileri.get("kime").toString();
    		String konu = epostaBilgileri.get("konu").toString();
    		String icerik = epostaBilgileri.get("icerik").toString();
       		eposta.sendHtmlEmail( kime, konu, icerik );			            
			
			
	    }
	    catch(Exception ex) {
	    	System.out.println(ex.getLocalizedMessage());
	    	throw new ApiRequestException(hataMesaj0);
	    }

		return basariMesaj;
	}
	
	
	@Override
	@Transactional
	public String randevuSil(Long oidRandevu, String dilKodu)  {
		
		//Mesajlar:
	//	String basariMesaj = utils.successResponse(messageSource.getMessage("apiresp.basari.kayitEdildi",null, LocaleUtils.toLocale(dilKodu) )).toString();
	//	String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.hata.kayitEdilemedi",null, LocaleUtils.toLocale(dilKodu) )).toString();
	//	String hataMesaj1 = utils.failureResponse(messageSource.getMessage("apiresp.randevuService.randevuSil.hata.birHastaRandevuyaKatilmis",null, LocaleUtils.toLocale(dilKodu) )).toString();
		String basariMesaj = utils.successResponse( utils.languageDegerGetir("messages","apiresp.basari.kayitEdildi",dilKodu) ).toString();
		String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.hata.kayitEdilemedi",dilKodu) ).toString();
		String hataMesaj1 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.randevuService.randevuSil.hata.birHastaRandevuyaKatilmis",dilKodu) ).toString();
		
		if (oidRandevu==null )
			throw new ApiRequestException(hataMesaj0);
		
		try {
	    	//hastadan muayene istek girişi yapılmışsa silemsin.
			if (muayeneRepository.beklenenMuayeneAdetGetir(oidRandevu) > 0)
				throw new ApiRequestException(hataMesaj1);
			
			randevuRepository.randevuSil(oidRandevu);
	    }
	    catch(Exception ex) {
	    	System.out.println(ex.getLocalizedMessage());
	    	throw new ApiRequestException(hataMesaj0);
	    }

		return basariMesaj;
	}


	
}














