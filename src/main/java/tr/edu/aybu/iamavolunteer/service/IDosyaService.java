package tr.edu.aybu.iamavolunteer.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/*
 * @author: bh 
 * @date: 29.06.2022
 * @time: 23:53
 * 
 * */

public interface IDosyaService {

	Long dosyaKaydet(MultipartFile dosya, String dilKodu);

//	List<Dosya> getAllFiles();

	Resource dosyaGetir(String dosyaAdi, String dilKodu);

	Resource profilResimGetir(Long oidKullanici, String dilKodu);

	
	
}
