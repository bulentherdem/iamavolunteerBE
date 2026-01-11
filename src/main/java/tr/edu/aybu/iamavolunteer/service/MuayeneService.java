package tr.edu.aybu.iamavolunteer.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import javax.transaction.Transactional;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import tr.edu.aybu.iamavolunteer.config.Consts;
import tr.edu.aybu.iamavolunteer.config.EpostaSablon;
import tr.edu.aybu.iamavolunteer.config.Consts.Eposta;
import tr.edu.aybu.iamavolunteer.config.Consts.MuayeneDurum;
import tr.edu.aybu.iamavolunteer.exception.ApiRequestException;
import tr.edu.aybu.iamavolunteer.model.Kullanici;
import tr.edu.aybu.iamavolunteer.model.Muayene;
import tr.edu.aybu.iamavolunteer.model.Randevu;
import tr.edu.aybu.iamavolunteer.repository.IKullaniciRepository;
import tr.edu.aybu.iamavolunteer.repository.IMuayeneRepository;
import tr.edu.aybu.iamavolunteer.repository.IRandevuRepository;
import tr.edu.aybu.iamavolunteer.repository.querylist.IDoktorMuayeneListeItem;
import tr.edu.aybu.iamavolunteer.repository.querylist.IDoktorYildizBilgileriListeItem;
import tr.edu.aybu.iamavolunteer.repository.querylist.IDoktoraOzelDoktorGorusleriItem;
import tr.edu.aybu.iamavolunteer.repository.querylist.IHastaMuayeneListeItem;
import tr.edu.aybu.iamavolunteer.repository.querylist.IHastayaAcikDoktorGorusleriItem;
import tr.edu.aybu.iamavolunteer.util.Utils;

/*
 * @author: bh 
 * @date: 03.09.2022
 * @time: 18:07
 * 
 * */
@Service
public class MuayeneService implements IMuayeneService {

	@Autowired
	private IMuayeneRepository muayeneRepository;

	@Autowired
	private IRandevuRepository randevuRepository;

	@Autowired
	private IKullaniciRepository kullaniciRepository;

	@Autowired
	private KullaniciService kullaniciService;

	@Autowired
	private Utils utils;
	
	@Autowired
	private EpostaSablon epostaSablon;
	
	@Autowired
	private EpostaService epostaServis;
	

	public JSONObject muayeneToJSON(Optional<Muayene> muayene) {

		JSONObject obj = new JSONObject();

		obj.put("oid", muayene.get().getOid());
		obj.put("kayitDurum", muayene.get().getKayitDurum());
		obj.put("oidRandevu", muayene.get().getOidRandevu());
		obj.put("oidDoktor", muayene.get().getOidDoktor());
		obj.put("oidHasta", muayene.get().getOidHasta());
		obj.put("doktorGirisSaat", muayene.get().getDoktorGirisSaat());
		obj.put("doktorCikisSaat", muayene.get().getDoktorCikisSaat());
		obj.put("hastaGirisSaat", muayene.get().getHastaGirisSaat());
		obj.put("hastaCikisSaat", muayene.get().getHastaCikisSaat());
		obj.put("hastaYorum", muayene.get().getHastaYorum());
		obj.put("doktorYildiz", muayene.get().getDoktorYildiz());
		obj.put("doktorOzelNotu", muayene.get().getDoktorOzelNotu());
		obj.put("doktorAcikNotu", muayene.get().getDoktorAcikNotu());
		obj.put("kayitZaman", muayene.get().getKayitZaman());
		obj.put("muayeneDurum", muayene.get().getMuayeneDurum());
		obj.put("oidIptalEden", muayene.get().getOidiptalEden());

		return obj;
	}

	private void muayeneKayitZorunlulukKontrolu(Muayene muayene, String dilKodu) {

		// String hataMesaj0 =
		// utils.failureResponse(messageSource.getMessage("apiresp.hata.zorunluAlanEksik",null,
		// LocaleUtils.toLocale(dilKodu) )).toString();
		String hataMesaj0 = utils
				.failureResponse(utils.languageDegerGetir("messages", "apiresp.hata.zorunluAlanEksik", dilKodu))
				.toString();

		if (muayene.getOidDoktor() == 0L || muayene.getOidHasta() == 0L || muayene.getOidRandevu() == 0L
				|| muayene.getMuayeneTarih() == null)
			throw new ApiRequestException(hataMesaj0);
	}

	private void muayeneAyniRandevuyaZatenVerilmismiKontrolu(Long oidRandevu, String dilKodu) {

		// String hataMesaj0 =
		// utils.failureResponse(messageSource.getMessage("apiresp.MuayeneService.muayeneKaydet.hata.muayeneAyniRandevuyaZatenVerilmis",null,
		// LocaleUtils.toLocale(dilKodu) )).toString();
		String hataMesaj0 = utils
				.failureResponse(utils.languageDegerGetir("messages",
						"apiresp.MuayeneService.muayeneKaydet.hata.muayeneAyniRandevuyaZatenVerilmis", dilKodu))
				.toString();

		// bir randevu için aktif olan aynı muayene varsa içeri alınmasın!
		if (muayeneRepository.beklenenMuayeneAdetGetir(oidRandevu) > 0)
			throw new ApiRequestException(hataMesaj0);

	}

	private void muayeneIcinSecilenRandevuGecerlimi(Long oidRandevu, String dilKodu) {

		// String hataMesaj0 =
		// utils.failureResponse(messageSource.getMessage("apiresp.MuayeneService.muayeneKaydet.hata.gecersizRandevu",null,
		// LocaleUtils.toLocale(dilKodu) )).toString();
		String hataMesaj0 = utils.failureResponse(utils.languageDegerGetir("messages",
				"apiresp.MuayeneService.muayeneKaydet.hata.gecersizRandevu", dilKodu)).toString();

		if (muayeneRepository.secilenRandevuGecerlimi(oidRandevu) == 0)
			throw new ApiRequestException(hataMesaj0);
	}

	@Override
	@Transactional // Sadece yeni kayıt yapılır
	public String muayeneKaydet(Muayene muayene, String dilKodu) {
		// Mesajlar:
		// String basariMesaj =
		// utils.successResponse(messageSource.getMessage("apiresp.basari.kayitEdildi",null,
		// LocaleUtils.toLocale(dilKodu) )).toString();
		// String hataMesaj0 =
		// utils.failureResponse(messageSource.getMessage("apiresp.hata.kayitEdilemedi",null,
		// LocaleUtils.toLocale(dilKodu) )).toString();
		String basariMesaj = utils
				.successResponse(utils.languageDegerGetir("messages", "apiresp.basari.kayitEdildi", dilKodu))
				.toString();
		String hataMesaj0 = utils
				.failureResponse(utils.languageDegerGetir("messages", "apiresp.hata.kayitEdilemedi", dilKodu))
				.toString();

		// Hasta muayene sistem iptalleri:
		muayeneRepository.hastaRandevuSistemIptal();

		try {
			muayeneKayitZorunlulukKontrolu(muayene, dilKodu);
			muayeneAyniRandevuyaZatenVerilmismiKontrolu(muayene.getOidRandevu(), dilKodu);
			muayeneIcinSecilenRandevuGecerlimi(muayene.getOidRandevu(), dilKodu);
		} catch (ApiRequestException exApi) {
			throw exApi;
		}

		if (muayene.getOid() != null)
			throw new ApiRequestException(hataMesaj0);

		try {

			muayene.setMuayeneDurum(Consts.MuayeneDurum.bekleniyor);
			muayene.setKayitDurum(Consts.KayitDurum.aktif);
			muayene.setKayitZaman(LocalDateTime.now());
			muayeneRepository.save(muayene);

			Randevu randevu = randevuRepository.getById(muayene.getOidRandevu());
			randevu.setRandevuDurum(Consts.RandevuDurum.alindi);
			randevuRepository.save(randevu);

		} catch (Exception ex) {
			throw new ApiRequestException(hataMesaj0);
		}

		return basariMesaj;
	}

	@Override
	@Transactional
	public String hastaMuayeneListe(Long oidHasta, String dilKodu) {
		// Mesajlar:
		// String hataMesaj0 =
		// utils.failureResponse(messageSource.getMessage("apiresp.hata.kayityok",null,
		// LocaleUtils.toLocale(dilKodu) )).toString();
		// String hataMesaj1 =
		// utils.failureResponse(messageSource.getMessage("apiresp.hata.beklenmeyenSistemHatasi",null,
		// LocaleUtils.toLocale(dilKodu) )).toString();
		// String hataMesaj0 = utils.failureResponse(
		// utils.languageDegerGetir("messages","apiresp.hata.kayityok",dilKodu)
		// ).toString();
		String hataMesaj1 = utils
				.failureResponse(utils.languageDegerGetir("messages", "apiresp.hata.beklenmeyenSistemHatasi", dilKodu))
				.toString();

		// Hasta muayene sistem iptalleri:
		muayeneRepository.hastaMuayeneSistemIptal();
		muayeneRepository.hastaRandevuSistemIptal();

		List<IHastaMuayeneListeItem> liste = muayeneRepository.hastaMuayeneListe(oidHasta);

		// if (liste.isEmpty())
		// throw new ApiRequestException(hataMesaj0);

		JSONArray jListe = new JSONArray();

		liste.forEach((obj) -> {
			JSONObject jObj = new JSONObject();
			jObj.put("oidMuayene", obj.getOidMuayene());

			jObj.put("oidDoktor", obj.getOidDoktor());
			jObj.put("doktorAdi", obj.getDoktorAdi());
			jObj.put("doktorSoyadi", obj.getDoktorSoyadi());
			jObj.put("randevuTarih", obj.getRandevuTarih());
			jObj.put("randevuBaslamaSaat", obj.getRandevuBaslamaSaat());
			jObj.put("randevuBitisSaat", obj.getRandevuBitisSaat());
			jObj.put("oidIptalEden", obj.getOidiptalEden());

			jObj.put("doktorCinsiyet",
					utils.parametreDegerGetir("cinsiyet", Integer.parseInt(obj.getDoktorCinsiyet()), dilKodu));

			if (obj.getDoktorBrans() != null)
				jObj.put("doktorBrans",
						kullaniciService.bransAckGetir(Long.valueOf(obj.getOidDoktor()), "doktorbrans", dilKodu));
			else
				jObj.put("doktorBrans", "");

			String doktorYas = obj.getDoktorYas();
			if (doktorYas.contains(".")) {
				jObj.put("hastaYas", ((int) Float.parseFloat(obj.getDoktorYas())) + "");
			}

			if (obj.getOidiptalEden() == null && obj.getMuayeneDurum().equals(Consts.MuayeneDurum.kullaniciIptal + ""))
				throw new ApiRequestException(hataMesaj1);

			jObj.put("status", "");
			jObj.put("canceledBy", "");

			if (Integer.parseInt(obj.getMuayeneDurum()) == MuayeneDurum.bekleniyor)
				jObj.put("status", "upcoming");
			else if (Integer.parseInt(obj.getMuayeneDurum()) == MuayeneDurum.tamamlandi)
				jObj.put("status", "completed");
			else if (Integer.parseInt(obj.getMuayeneDurum()) == MuayeneDurum.kullaniciIptal) {
				jObj.put("status", "canceled");
				jObj.put("canceledBy", "other");

				if (obj.getOidiptalEden().equals(oidHasta + ""))
					jObj.put("canceledBy", "me");
				else
					jObj.put("canceledBy", "other");
			} else if (Integer.parseInt(obj.getMuayeneDurum()) == MuayeneDurum.sistemIptal) {
				jObj.put("status", "canceled");
				jObj.put("canceledBy", "system");
			}

			jListe.put(jObj);
		});

		return jListe.toString();
	}

	@Override
	@Transactional
	public String doktorMuayeneListe(Long oidDoktor, String dilKodu) {
		// Mesajlar:
		// String hataMesaj0 =
		// utils.failureResponse(messageSource.getMessage("apiresp.hata.kayityok",null,
		// LocaleUtils.toLocale(dilKodu) )).toString();
		// String hataMesaj1 =
		// utils.failureResponse(messageSource.getMessage("apiresp.hata.beklenmeyenSistemHatasi",null,
		// LocaleUtils.toLocale(dilKodu) )).toString();
		// String hataMesaj0 = utils.failureResponse(
		// utils.languageDegerGetir("messages","apiresp.hata.kayityok",dilKodu)
		// ).toString();
		String hataMesaj1 = utils
				.failureResponse(utils.languageDegerGetir("messages", "apiresp.hata.beklenmeyenSistemHatasi", dilKodu))
				.toString();

		// Doktor randevu ve muayene sistem iptalleri:
		randevuRepository.doktorRandevuSistemIptal();
		muayeneRepository.doktorMuayeneSistemIptal();

		List<IDoktorMuayeneListeItem> liste = muayeneRepository.doktorMuayeneListe(oidDoktor);

		// if (liste.isEmpty())
		// throw new ApiRequestException(hataMesaj0);

		JSONArray jListe = new JSONArray();

		liste.forEach((obj) -> {
			JSONObject jObj = new JSONObject();
			jObj.put("oidMuayene", obj.getOidMuayene());
			jObj.put("oidRandevu", obj.getOidRandevu());
			jObj.put("oidHasta", obj.getOidHasta());
			jObj.put("hastaAdi", obj.getHastaAdi());
			jObj.put("hastaSoyadi", obj.getHastaSoyadi());
			jObj.put("hastaCinsiyet",
					utils.parametreDegerGetir("cinsiyet", Integer.parseInt(obj.getHastaCinsiyet()), dilKodu));
			jObj.put("randevuTarih", obj.getRandevuTarih());
			jObj.put("randevuBaslamaSaat", obj.getRandevuBaslamaSaat());
			jObj.put("randevuBitisSaat", obj.getRandevuBitisSaat());
			jObj.put("oidIptalEden", obj.getOidiptalEden());

			String hastaYas = obj.getHastaYas();
			if (hastaYas.contains(".")) {
				jObj.put("hastaYas", ((int) Float.parseFloat(obj.getHastaYas())) + "");

			}

			if (obj.getOidiptalEden() == null && obj.getMuayeneDurum().equals(Consts.MuayeneDurum.kullaniciIptal + ""))
				throw new ApiRequestException(hataMesaj1);

			jObj.put("status", "");
			jObj.put("canceledBy", "");

			if (Integer.parseInt(obj.getMuayeneDurum()) == MuayeneDurum.bekleniyor)
				jObj.put("status", "upcoming");
			else if (Integer.parseInt(obj.getMuayeneDurum()) == MuayeneDurum.tamamlandi)
				jObj.put("status", "completed");
			else if (Integer.parseInt(obj.getMuayeneDurum()) == MuayeneDurum.kullaniciIptal) {
				jObj.put("status", "canceled");
				jObj.put("canceledBy", "other");

				if (obj.getOidiptalEden().equals(oidDoktor + ""))
					jObj.put("canceledBy", "me");
				else
					jObj.put("canceledBy", "other");
			} else if (Integer.parseInt(obj.getMuayeneDurum()) == MuayeneDurum.sistemIptal) {
				jObj.put("status", "canceled");
				jObj.put("canceledBy", "system");
			}

			jListe.put(jObj);

		});

		return jListe.toString();
	}

	@Override
	@Transactional
	public String muayeneIptalEt(Long oidMuayene, Long oidIptalEden, String dilKodu) {

		// Mesajlar:
		String muayeneHastaIptalKonu = utils.languageDegerGetir("messages","eposta.muayeneHastaIptal.konu",dilKodu) ;
		String muayeneHastaIptalBildirim = utils.languageDegerGetir("messages","eposta.muayeneHastaIptal.bilgilendirme",dilKodu) ;
		
		String basariMesaj = utils
				.successResponse(utils.languageDegerGetir("messages", "apiresp.basari.kayitEdildi", dilKodu))
				.toString();
		String hataMesaj0 = utils
				.failureResponse(utils.languageDegerGetir("messages", "apiresp.hata.kayitEdilemedi", dilKodu))
				.toString();

		if (oidMuayene == null)
			throw new ApiRequestException(hataMesaj0);

		try {

			Muayene muayene = muayeneRepository.getById(oidMuayene);

			muayeneRepository.muayeneIptalEt(oidMuayene, oidIptalEden);

			Randevu randevu = randevuRepository.getById(muayene.getOidRandevu());
			randevu.setRandevuDurum(Consts.RandevuDurum.bosta);
			randevuRepository.save(randevu);
			
			Kullanici kullaniciDoktor = kullaniciRepository.findByOid( randevu.getOidRandevuVeren()  );
			
			// hasta randevu iptali yaptı, mail at:
			String bildirim = randevu.getRandevuTarih()+" "+randevu.getBaslamaSaat() + muayeneHastaIptalBildirim;
    		JSONObject epostaBilgileri =  epostaSablon.bilgilendirmeEpostaHazirla(kullaniciDoktor, Eposta.bilgiResim, muayeneHastaIptalKonu ,bildirim,  dilKodu); 
    		String kime = epostaBilgileri.get("kime").toString();
    		String konu = epostaBilgileri.get("konu").toString();
    		String icerik = epostaBilgileri.get("icerik").toString();
    		epostaServis.sendHtmlEmail( kime, konu, icerik );			            

 			
		} catch (Exception ex) {
			System.out.println(ex.getLocalizedMessage());
			throw new ApiRequestException(hataMesaj0);
		}

		return basariMesaj;
	}

	@Override
	public String doktorYildizBilgileriListe(Long oidDoktor, String dilKodu) {
		// Mesajlar:
		// String hataMesaj0 =
		// utils.failureResponse(messageSource.getMessage("apiresp.hata.kayityok",null,
		// LocaleUtils.toLocale(dilKodu) )).toString();
//		String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.hata.kayityok",dilKodu) ).toString();

		JSONArray jListe = new JSONArray();

		List<IDoktorYildizBilgileriListeItem> liste = muayeneRepository.doktorYildizBilgileriListe(oidDoktor);

		// if (liste.size()==0)
		// throw new ApiRequestException(hataMesaj0);

		liste.forEach((obj) -> {
			JSONObject jObj = new JSONObject();
			jObj.put("oidMuayene", obj.getOidMuayene());
			jObj.put("randevuTarih", obj.getRandevuTarih());
			jObj.put("hastaAdi", obj.getHastaAdi());
			jObj.put("hastaSoyadi", obj.getHastaSoyadi());
			jObj.put("yildiz", obj.getYildiz());
			jObj.put("hastaCinsiyet", obj.getHastaCinsiyet());
			jObj.put("oidHasta", obj.getOidHasta());
			jObj.put("hastaYorum", obj.getHastaYorum());

			jListe.put(jObj);
		});

		return jListe.toString();

	}

	@Override
	public String hastayaAcikDoktorGorusleriListe(Long oidHasta, String dilKodu) {
		// Mesajlar:
		// String hataMesaj0 =
		// utils.failureResponse(messageSource.getMessage("apiresp.hata.kayityok",null,
		// LocaleUtils.toLocale(dilKodu) )).toString();
		// String hataMesaj0 = utils.failureResponse(
		// utils.languageDegerGetir("messages","apiresp.hata.kayityok",dilKodu)
		// ).toString();

		JSONArray jListe = new JSONArray();

		List<IHastayaAcikDoktorGorusleriItem> liste = muayeneRepository.hastayaAcikDoktorGorusleriListe(oidHasta);

		// if (liste.size()==0)
		// throw new ApiRequestException(hataMesaj0);

		liste.forEach((obj) -> {
			JSONObject jObj = new JSONObject();
			jObj.put("oidRandevu", obj.getOidRandevu());
			jObj.put("randevuTarih", obj.getRandevuTarih());
			jObj.put("oidMuayene", obj.getOidMuayene());
			jObj.put("oidDoktor", obj.getOidDoktor());
			jObj.put("doktorAdi", obj.getDoktorAdi());
			jObj.put("doktorSoyadi", obj.getDoktorSoyadi());
			jObj.put("doktorIli", obj.getDoktorIli());
			jObj.put("doktorUlkesi", obj.getDoktorUlkesi());
			jObj.put("doktorAcikNotu", obj.getDoktorAcikNotu());
			jListe.put(jObj);
		});

		return jListe.toString();

	}

	@Override
	public String doktoraOzelDoktorGorusleriListe(Long oidHasta, String dilKodu) {
		// Mesajlar:
		// String hataMesaj0 =
		// utils.failureResponse(messageSource.getMessage("apiresp.hata.kayityok",null,
		// LocaleUtils.toLocale(dilKodu) )).toString();
		// String hataMesaj0 = utils.failureResponse(
		// utils.languageDegerGetir("messages","apiresp.hata.kayityok",dilKodu)
		// ).toString();

		JSONArray jListe = new JSONArray();

		List<IDoktoraOzelDoktorGorusleriItem> liste = muayeneRepository.doktoraOzelDoktorGorusleriListe(oidHasta);

		// if (liste.size()==0)
		// throw new ApiRequestException(hataMesaj0);

		liste.forEach((obj) -> {
			JSONObject jObj = new JSONObject();
			jObj.put("oidRandevu", obj.getOidRandevu());
			jObj.put("randevuTarih", obj.getRandevuTarih());
			jObj.put("oidMuayene", obj.getOidMuayene());
			jObj.put("oidDoktor", obj.getOidDoktor());
			jObj.put("doktorAdi", obj.getDoktorAdi());
			jObj.put("doktorSoyadi", obj.getDoktorSoyadi());
			jObj.put("doktorIli", obj.getDoktorIli());
			jObj.put("hastaAdi", obj.getHastaAdi());
			jObj.put("hastaSoyadi", obj.getHastaSoyadi());
			jObj.put("hastaIli", obj.getHastaIli());
			jObj.put("hastaUlkesi", obj.getHastaUlkesi());
			jObj.put("doktorOzelNotu", obj.getDoktorOzelNotu());
			jListe.put(jObj);
		});

		return jListe.toString();

	}

	@Override
	@Transactional
	public String hastaMuayeneKapat(Long oidMuayene, String hastaYorum, byte verilenYildiz, String dilKodu) {

		// Mesajlar:
		// String basariMesaj =
		// utils.successResponse(messageSource.getMessage("apiresp.basari.kayitEdildi",null,
		// LocaleUtils.toLocale(dilKodu) )).toString();
		// String hataMesaj0 =
		// utils.failureResponse(messageSource.getMessage("apiresp.hata.kayitEdilemedi",null,
		// LocaleUtils.toLocale(dilKodu) )).toString();
		String basariMesaj = utils
				.successResponse(utils.languageDegerGetir("messages", "apiresp.basari.kayitEdildi", dilKodu))
				.toString();
		String hataMesaj0 = utils
				.failureResponse(utils.languageDegerGetir("messages", "apiresp.hata.kayitEdilemedi", dilKodu))
				.toString();

		if (oidMuayene == null)
			throw new ApiRequestException(hataMesaj0);

		try {
			muayeneRepository.hastaMuayeneKapat(oidMuayene, hastaYorum, verilenYildiz);
		} catch (Exception ex) {
			System.out.println(ex.getLocalizedMessage());
			throw new ApiRequestException(hataMesaj0);
		}

		return basariMesaj;

	}

	@Override
	@Transactional
	public String doktorMuayeneKapat(Long oidMuayene, String doktorOzelNotu, String doktorAcikNotu, String dilKodu) {
		// Mesajlar:
		// String basariMesaj =
		// utils.successResponse(messageSource.getMessage("apiresp.basari.kayitEdildi",null,
		// LocaleUtils.toLocale(dilKodu) )).toString();
		// String hataMesaj0 =
		// utils.failureResponse(messageSource.getMessage("apiresp.hata.kayitEdilemedi",null,
		// LocaleUtils.toLocale(dilKodu) )).toString();
		String basariMesaj = utils
				.successResponse(utils.languageDegerGetir("messages", "apiresp.basari.kayitEdildi", dilKodu))
				.toString();
		String hataMesaj0 = utils
				.failureResponse(utils.languageDegerGetir("messages", "apiresp.hata.kayitEdilemedi", dilKodu))
				.toString();

		if (oidMuayene == null)
			throw new ApiRequestException(hataMesaj0);

		try {
			muayeneRepository.doktorMuayeneKapat(oidMuayene, doktorOzelNotu, doktorAcikNotu);
		} catch (Exception ex) {
			System.out.println(ex.getLocalizedMessage());
			throw new ApiRequestException(hataMesaj0);
		}

		return basariMesaj;
	}

	public void randevuZamanikontrolleri(Long oidRandevu, String dilKodu) {
		// String hataMesaj0 =
		// utils.failureResponse(messageSource.getMessage("apiresp.hata.beklenmeyenSistemHatasi",
		// null, LocaleUtils.toLocale(dilKodu) )).toString();
		// String hataMesaj1 =
		// utils.failureResponse(messageSource.getMessage("apiresp.hata.randevuZamaniGelmedi",
		// null, LocaleUtils.toLocale(dilKodu) )).toString();
		// String hataMesaj2 =
		// utils.failureResponse(messageSource.getMessage("apiresp.hata.randevuZamaniGecti",
		// null, LocaleUtils.toLocale(dilKodu) )).toString();
		String hataMesaj0 = utils
				.failureResponse(utils.languageDegerGetir("messages", "apiresp.hata.beklenmeyenSistemHatasi", dilKodu))
				.toString();
		String hataMesaj1 = utils
				.failureResponse(utils.languageDegerGetir("messages", "apiresp.hata.randevuZamaniGelmedi", dilKodu))
				.toString();
		String hataMesaj2 = utils
				.failureResponse(utils.languageDegerGetir("messages", "apiresp.hata.randevuZamaniGecti", dilKodu))
				.toString();

		try {
			Optional<Randevu> optRandevu = randevuRepository.findById(oidRandevu);
			LocalDateTime suan = LocalDateTime.now();

			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
			LocalDateTime randevuBaslamaZamani = LocalDateTime
					.parse(optRandevu.get().getRandevuTarih() + " " + optRandevu.get().getBaslamaSaat(), formatter);
			LocalDateTime randevuBitisZamani = LocalDateTime
					.parse(optRandevu.get().getRandevuTarih() + " " + optRandevu.get().getBitisSaat(), formatter);

			if (suan.isAfter(randevuBitisZamani)) {

				muayeneRepository.hastaMuayeneSistemIptal();
				muayeneRepository.hastaRandevuSistemIptal();
				muayeneRepository.doktorMuayeneSistemIptal();

				throw new ApiRequestException(hataMesaj2);
			}

			if (randevuBaslamaZamani.isAfter(suan.plusMinutes(6)))
				throw new ApiRequestException(hataMesaj1);
			
			
		} catch (ApiRequestException ex) {
			throw ex;
		} catch (Exception ex) {
			System.out.println(ex.getLocalizedMessage());
			throw new ApiRequestException(hataMesaj0);
		}

	}

	@Override
	@Transactional
	public String doktorMuayeneGirisSaatGuncelle(Long oidMuayene, String dilKodu) {
		// Mesajlar:
		// String basariMesaj =
		// utils.successResponse(messageSource.getMessage("apiresp.basari.kayitEdildi",null,
		// LocaleUtils.toLocale(dilKodu) )).toString();
		// String hataMesaj0 =
		// utils.failureResponse(messageSource.getMessage("apiresp.hata.beklenmeyenSistemHatasi",null,
		// LocaleUtils.toLocale(dilKodu) )).toString();
		String basariMesaj = utils
				.successResponse(utils.languageDegerGetir("messages", "apiresp.basari.kayitEdildi", dilKodu))
				.toString();
		String hataMesaj0 = utils
				.failureResponse(utils.languageDegerGetir("messages", "apiresp.hata.beklenmeyenSistemHatasi", dilKodu))
				.toString();

		if (oidMuayene == null)
			throw new ApiRequestException(hataMesaj0);

		Muayene muayene = muayeneRepository.getById(oidMuayene);
		Kullanici  kullanici =  kullaniciService.findByOid(muayene.getOidHasta());

		randevuZamanikontrolleri(muayene.getOidRandevu(), dilKodu);

		JSONObject epostaBilgileri;
		try {
			muayeneRepository.doktorMuayeneGirisSaatGuncelle(oidMuayene);
			
			epostaBilgileri = epostaSablon.bilgilendirmeEpostaHazirla( kullanici, Eposta.bilgiResim, 
					utils.languageDegerGetir("messages","eposta.muayeneDoktorBaslatmabildirimBaslik",dilKodu), 
					utils.languageDegerGetir("messages","eposta.muayeneDoktorBaslatmaBildirim",dilKodu), 
					dilKodu);
			
    		String kime = epostaBilgileri.get("kime").toString();
    		String konu = epostaBilgileri.get("konu").toString();
    		String icerik = epostaBilgileri.get("icerik").toString();
    		epostaServis.sendHtmlEmail( kime, konu, icerik );			            
			
		} catch (Exception ex) {
			System.out.println(ex.getLocalizedMessage());
			throw new ApiRequestException(hataMesaj0);
		}

		return basariMesaj;
	}

	@Override
	@Transactional
	public String hastaMuayeneGirisSaatGuncelle(Long oidMuayene, String dilKodu) {
		// Mesajlar:
		// String basariMesaj =
		// utils.successResponse(messageSource.getMessage("apiresp.basari.kayitEdildi",null,
		// LocaleUtils.toLocale(dilKodu) )).toString();
		// String hataMesaj0 =
		// utils.failureResponse(messageSource.getMessage("apiresp.hata.beklenmeyenSistemHatasi",null,
		// LocaleUtils.toLocale(dilKodu) )).toString();
		String basariMesaj = utils
				.successResponse(utils.languageDegerGetir("messages", "apiresp.basari.kayitEdildi", dilKodu))
				.toString();
		String hataMesaj0 = utils
				.failureResponse(utils.languageDegerGetir("messages", "apiresp.hata.beklenmeyenSistemHatasi", dilKodu))
				.toString();

		if (oidMuayene == null)
			throw new ApiRequestException(hataMesaj0);

		Muayene muayene = muayeneRepository.getById(oidMuayene);
		Kullanici  kullanici =  kullaniciService.findByOid(muayene.getOidDoktor());
		
		randevuZamanikontrolleri(muayene.getOidRandevu(), dilKodu);

		JSONObject epostaBilgileri;
		try {
			muayeneRepository.hastaMuayeneGirisSaatGuncelle(oidMuayene);
			
			epostaBilgileri = epostaSablon.bilgilendirmeEpostaHazirla( kullanici, Eposta.bilgiResim, 
					utils.languageDegerGetir("messages","eposta.muayeneHastaBaslatmabildirimBaslik",dilKodu), 
					utils.languageDegerGetir("messages","eposta.muayeneHastaBaslatmaBildirim",dilKodu), 
					dilKodu);
			
    		String kime = epostaBilgileri.get("kime").toString();
    		String konu = epostaBilgileri.get("konu").toString();
    		String icerik = epostaBilgileri.get("icerik").toString();
    		epostaServis.sendHtmlEmail( kime, konu, icerik );			            
			
			
		} catch (Exception ex) {
			System.out.println(ex.getLocalizedMessage());
			throw new ApiRequestException(hataMesaj0);
		}

		return basariMesaj;
	}

}
