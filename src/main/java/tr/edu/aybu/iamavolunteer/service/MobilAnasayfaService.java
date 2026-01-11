package tr.edu.aybu.iamavolunteer.service;

import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import tr.edu.aybu.iamavolunteer.repository.IMobilAnasayfaRepository;
import tr.edu.aybu.iamavolunteer.repository.querylist.IFavoriDoktorDetayListeItem;
import tr.edu.aybu.iamavolunteer.repository.querylist.IParametreListeItem;
import tr.edu.aybu.iamavolunteer.util.Utils;

/*
 * @author: bh 
 * @date: 10.03.2023
 * @time: 23:25
 * 
 * */
@Service
public class MobilAnasayfaService implements IMobilAnasayfaService {

	@Autowired
	private IMobilAnasayfaRepository mobilAnasayfaRepository;
	

// 	@Autowired
//	private MessageSource messageSource;
	
	@Autowired	private Utils utils;

	
	@Override
	public String favoriDoktorDetayListe(Long oidDoktor, String dilKodu) {
		
		//Mesajlar:
		//String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.hata.kayityok",null, LocaleUtils.toLocale(dilKodu) )).toString();
		//String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.hata.kayityok",dilKodu) ).toString();
		
		JSONArray jListe = new JSONArray();

		List<IFavoriDoktorDetayListeItem> liste = mobilAnasayfaRepository.favoriDoktorDetayListe(oidDoktor);
		
		//if (liste.size()==0)
		//	throw new ApiRequestException(hataMesaj0);
		

		if (!liste.isEmpty()) {
		   
			IFavoriDoktorDetayListeItem firstItem = liste.get(0);
		
			liste.forEach((obj) -> { 
					JSONObject jObj = new JSONObject(); 
					jObj.put("oidDoktor", obj.getOidDoktor());
					jObj.put("doktorAdi", obj.getDoktorAdi());
					jObj.put("doktorSoyadi", obj.getDoktorSoyadi());
					jObj.put("brans", utils.parametreTopluDegerGetir("doktorbrans", obj.getBrans(), dilKodu)); 
					jObj.put("baktigiHastaSayisi", obj.getBaktigiHastaSayisi());
					
					//String ortalama= "0";
					//if (obj.getYildizOrtalamasi()!=null)
						//ortalama = obj.getYildizOrtalamasi();
					if (Integer.parseInt(firstItem.getPerformansPuan())!=0)
						jObj.put("yildizOrtalamasi", Integer.toString( Integer.parseInt(obj.getPerformansPuan()) * 5 / Integer.parseInt(firstItem.getPerformansPuan()) ) );
					else
						jObj.put("yildizOrtalamasi", 0 );
						
					
					jObj.put("performansPuan", obj.getPerformansPuan());
					jObj.put("eposta", obj.getEposta());
					jObj.put("calismaYeri", (obj.getCalismaYeri()==null)?"-": obj.getCalismaYeri());
					jObj.put("mezuniyet", (obj.getMezuniyet()==null)?"-": obj.getMezuniyet());
					jObj.put("cinsiyet", utils.parametreDegerGetir("cinsiyet", Integer.parseInt( obj.getCinsiyet() ), dilKodu)); 
					jObj.put("ulke", obj.getUlke());
					jObj.put("ili", obj.getIli());
					jObj.put("ilcesi", obj.getIlcesi());
					jObj.put("web", obj.getWeb());
					jObj.put("linkedin", obj.getLinkedin());
					jListe.put(jObj);
				});
		
		}
		return jListe.toString();		
	
	
	}
	
	@Override
	public String doktorPerformansPuanGetir( Long oidDoktor, String dilKodu) {
		
		int performansPuan  = mobilAnasayfaRepository.doktorPerformansPuanGetir(oidDoktor);
		
		JSONObject jObj = new JSONObject(); 
		jObj.put("performansPuan", performansPuan);
		
		return jObj.toString();		
	
	}
	
	@Override
	public String zegocloudBilgileriGetir( String dilKodu) {
		
		JSONArray jListe = new JSONArray();

		List<IParametreListeItem> liste = mobilAnasayfaRepository.zegocloudBilgileriGetir();		

		if (!liste.isEmpty()) {
		
			liste.forEach((obj) -> { 
					JSONObject jObj = new JSONObject(); 
					jObj.put("parametreAdi", obj.getParametreAdi());
					jObj.put("parametreDeger", obj.getParametreDeger());
					jListe.put(jObj);
				});
		
		}
		return jListe.toString();		
	
	}
	
	
	
	
	
}
