package tr.edu.aybu.iamavolunteer.service;

import java.time.LocalDateTime;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tr.edu.aybu.iamavolunteer.config.Consts;
import tr.edu.aybu.iamavolunteer.config.Consts.KayitDurum;
import tr.edu.aybu.iamavolunteer.exception.ApiRequestException;
import tr.edu.aybu.iamavolunteer.model.Kullanici;
import tr.edu.aybu.iamavolunteer.model.KullaniciBrans;
import tr.edu.aybu.iamavolunteer.repository.IKullaniciBransRepository;
import tr.edu.aybu.iamavolunteer.repository.querylist.IKullaniciBransListeItem;
import tr.edu.aybu.iamavolunteer.util.Utils;

/*
 * @author: bh 
 * @date: 27.07.2022
 * @time: 23:25
 * 
 * */
@Service
public class KullaniciBransService implements IKullaniciBransService {

	@Autowired
	private Utils utils;	
	
//	@Autowired
//	private MessageSource messageSource;	
	
	@Autowired
	private IKullaniciBransRepository kullaniciBransRepository;
	
 	@Autowired
	private KullaniciService kullaniciService;

	
	public void bransZatenTanimliKontrol(Long oidKullanici, short bransKod, String dilKodu) {
		
		//String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.kullaniciBransService.bransEkle.hata.bransZatenTanimli", null,  LocaleUtils.toLocale(dilKodu) )).toString();
		String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.kullaniciBransService.bransEkle.hata.bransZatenTanimli",dilKodu) ).toString();
		
		
		if ( kullaniciBransRepository.kullaniciBransVarmi(oidKullanici, bransKod) > 0 )
			throw new ApiRequestException(hataMesaj0);
	}
	
	
	@Override
	@Transactional  // Branş Ekle 
	public String bransEkle(KullaniciBrans kullaniciBrans, String dilKodu) {

		//Mesajlar:
		//String basariMesaj = utils.successResponse(messageSource.getMessage("apiresp.basari.kayitEdildi",null, LocaleUtils.toLocale(dilKodu) )).toString();
		//String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.hata.kayitEdilemedi",null, LocaleUtils.toLocale(dilKodu) )).toString();
		String basariMesaj = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.basari.kayitEdildi",dilKodu) ).toString();
		String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.hata.kayitEdilemedi",dilKodu) ).toString();
	
		if (kullaniciBrans.getOidKullanici() == null  ) // paramete gelmemişse: 
	    	throw new ApiRequestException(hataMesaj0); 
		
		
		//oidKullanıcı sistemde var mı?
		try {
			
			Kullanici kullanici = kullaniciService.findByOid(kullaniciBrans.getOidKullanici());
			if(kullanici==null)
				throw new ApiRequestException(hataMesaj0); 
		}	
		catch(Exception e) {
			throw new ApiRequestException(hataMesaj0); 
		}

		
		if (kullaniciBrans.getBrans() == 0)// paramete gelmemişse: 
	    	throw new ApiRequestException(hataMesaj0); 
		
		bransZatenTanimliKontrol( kullaniciBrans.getOidKullanici(),  kullaniciBrans.getBrans(),  dilKodu);
		
	    try {
	    	
	    	kullaniciBrans.setKayitDurum( Consts.KayitDurum.aktif );
	    	kullaniciBrans.setKayitZaman( LocalDateTime.now() );
	    	kullaniciBransRepository.save( kullaniciBrans );
	    }
	    catch(Exception ex) {
	    	System.out.println(ex.getLocalizedMessage());
	    	throw new ApiRequestException(hataMesaj0);
	    }
	    
	    return basariMesaj;		
	}

	
	
	
	public void acikRandevuKontrol(Long oidBrans, String dilKodu) {
		
		//String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.kullaniciBransService.bransSil.hata.acikRandevuVar", null,  LocaleUtils.toLocale(dilKodu) )).toString();
		String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","",dilKodu) ).toString();
		
		if ( kullaniciBransRepository.acikRandevuVarmi(oidBrans) > 0 )
			throw new ApiRequestException(hataMesaj0);
	}
	
	
	@Override
	public String bransSil(Long oidKullanici, Long oidBrans, String dilKodu) {
		//Mesajlar:
		//String basariMesaj = utils.successResponse(messageSource.getMessage("apiresp.basari.kayitSilindi",null, LocaleUtils.toLocale(dilKodu) )).toString();
		//String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.hata.kayitSilinemedi",null, LocaleUtils.toLocale(dilKodu) )).toString();
		//String hataMesaj1 = utils.failureResponse(messageSource.getMessage("apiresp.kullaniciBransService.bransSil.hata.sonTanimliBransSilinemez",null, LocaleUtils.toLocale(dilKodu) )).toString();
		String basariMesaj = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.basari.kayitSilindi",dilKodu) ).toString();
		String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.hata.kayitSilinemedi",dilKodu) ).toString();
		String hataMesaj1 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.kullaniciBransService.bransSil.hata.sonTanimliBransSilinemez",dilKodu) ).toString();
	
		if (oidBrans == null  ) // paramete gelmemişse: 
	    	throw new ApiRequestException(hataMesaj0); 
		
		
		// son branşsa silmeye izin verme
		if (kullaniciBransRepository.kullaniciBransAdet(oidKullanici)==1)
	    	throw new ApiRequestException(hataMesaj1); 
		
		
	    try {
	    	KullaniciBrans kb = kullaniciBransRepository.getById(oidBrans);
	    	if(kb.getKayitDurum() != KayitDurum.aktif)
	    		throw new ApiRequestException(hataMesaj0);
	    	
	    	kb.setKayitDurum( Consts.KayitDurum.silindi );
	    	kb.setKayitZaman( LocalDateTime.now() );

	    	kullaniciBransRepository.save( kb );
	    }
	    catch(Exception ex) {
	    	System.out.println(ex.getLocalizedMessage());
	    	throw new ApiRequestException(hataMesaj0);
	    }
	    
	    return basariMesaj;		
	}


	@Override
    public String kullaniciBransListe(Long oidKullanici, String bransPrm, String dilKodu)
    {   
		//Mesajlar:
		//String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.KullaniciBransService.kullaniciBransListe.hata.bransTanimliDegil",null, LocaleUtils.toLocale(dilKodu) )).toString();
		String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.KullaniciBransService.kullaniciBransListe.hata.bransTanimliDegil",dilKodu) ).toString();
			
		
		List<IKullaniciBransListeItem> liste = kullaniciBransRepository.kullaniciBransListe( oidKullanici );
		
		if (liste.isEmpty())
			throw new ApiRequestException(hataMesaj0);

		JSONArray jListe = new JSONArray();
		
		liste.forEach((obj) -> { 
			JSONObject jObj = new JSONObject(); 
				jObj.put("oidBrans", obj.getOidBrans());
				jObj.put("bransKod", obj.getBransKod());
				jObj.put("brans", utils.parametreDegerGetir(bransPrm, Integer.parseInt( obj.getBransKod()), dilKodu)) ; 
				jListe.put(jObj);
			});
		
		return jListe.toString();			
    }		
	
	

	
	
	
	
}
