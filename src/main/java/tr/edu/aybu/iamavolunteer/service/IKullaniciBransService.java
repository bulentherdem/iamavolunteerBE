package tr.edu.aybu.iamavolunteer.service;

import tr.edu.aybu.iamavolunteer.model.KullaniciBrans;

public interface IKullaniciBransService {

	
	String bransEkle(KullaniciBrans kullaniciBrans, String dilKodu);

	String kullaniciBransListe(Long oidKullanici, String bransPrm, String dilKodu);

	String bransSil(Long oidKullanici, Long oidBrans, String dilKodu);


	

}
