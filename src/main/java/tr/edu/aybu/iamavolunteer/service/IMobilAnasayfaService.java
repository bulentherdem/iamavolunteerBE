package tr.edu.aybu.iamavolunteer.service;

public interface IMobilAnasayfaService {


	String doktorPerformansPuanGetir(Long oidDoktor, String dilKodu);

	String favoriDoktorDetayListe(Long oidDoktor, String dilKodu);

	String zegocloudBilgileriGetir(String dilKodu);
	
}
