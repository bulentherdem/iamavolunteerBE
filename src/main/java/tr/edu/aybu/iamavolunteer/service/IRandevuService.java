package tr.edu.aybu.iamavolunteer.service;

import tr.edu.aybu.iamavolunteer.model.Randevu;

public interface IRandevuService {

	String randevuKaydet(Randevu randevu, String dilKodu);
	
	String randevularimListe(Long oidDoktor, String dilKodu);

	String doktorRandevuListe(Long oidDoktor, String dilKodu);
	
	String randevuAramaListe(String tarih1, String tarih2, short ulkesi, short ili, Long oidRandevuVeren, short brans, String dilKodu);

	String randevuIptalEt(Long oidRandevu, String dilKodu);

	String randevuSil(Long oidRandevu, String dilKodu);


	}
