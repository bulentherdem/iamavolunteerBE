package tr.edu.aybu.iamavolunteer.service;

import java.util.Optional;

import tr.edu.aybu.iamavolunteer.model.Kullanici;


public interface IKullaniciService {

	String kullaniciBilgileriKaydet(Kullanici kullanici, short bransKod, String dilKodu);

	void makeAdmin(String username);

	Optional<Kullanici> findByUsername(String username);

	Kullanici findByOid(Long oid);

	String profilGetirOid(Long Oid, String dilKodu);

	String sifreGuncelle(String eskiSifre, String yeniSifre, String yeniSifre2, String dilKodu);

	String kullaniciHesapAktivasyon(String encodedStr, String dilKodu);

	String bransAckGetir(Long oidKullanici, String bransPrm, String dilKodu);

	String kullaniciBilgileriGuncelle(Kullanici user, String dilKodu);

	String sifremiUnuttumEpostaKodGonder(String eposta, String dilKodu);

	Optional<Kullanici> findByEposta(String eposta);

	String sifremiUnuttumKodKontrol(String eposta, String dilKodu, String kod);

	String sifremiUnuttumSifreGuncelle(String eposta, String kod, String yeniSifre, String yeniSifre2, String dilKodu);

	String kullaniciBilgileriGetir(Long oid, String dilKodu);



	
	
}
