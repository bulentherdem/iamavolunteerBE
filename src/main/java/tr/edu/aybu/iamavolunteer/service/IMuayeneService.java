package tr.edu.aybu.iamavolunteer.service;

import tr.edu.aybu.iamavolunteer.model.Muayene;

public interface IMuayeneService {


	String muayeneKaydet(Muayene muayene, String dilKodu);

	String doktorMuayeneListe(Long oidDoktor, String dilKodu);

	String hastaMuayeneListe(Long oidHasta, String dilKodu);

	String muayeneIptalEt(Long oidMuayene, Long oidIptalEden, String dilKodu);

	String hastayaAcikDoktorGorusleriListe(Long oidHasta, String dilKodu);

	String hastaMuayeneKapat(Long oidMuayene, String hastaYorum, byte verilenYildiz, String dilKodu);

	String doktorMuayeneKapat(Long oidMuayene, String doktorOzelNotu, String doktorAcikNotu, String dilKodu);

	Object doktoraOzelDoktorGorusleriListe(Long oidHasta, String dilKodu);

	String doktorMuayeneGirisSaatGuncelle(Long oidMuayene, String dilKodu);

	String hastaMuayeneGirisSaatGuncelle(Long oidMuayene, String dilKodu);

	String doktorYildizBilgileriListe(Long oidDoktor, String dilKodu);
	
	
}
