package tr.edu.aybu.iamavolunteer.service;
 

import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import tr.edu.aybu.iamavolunteer.config.Consts;
import tr.edu.aybu.iamavolunteer.config.Consts.KayitDurum;
import tr.edu.aybu.iamavolunteer.exception.ApiRequestException;
import tr.edu.aybu.iamavolunteer.model.Dosya;
import tr.edu.aybu.iamavolunteer.model.Kullanici;
import tr.edu.aybu.iamavolunteer.repository.IDosyaRepository;
import tr.edu.aybu.iamavolunteer.repository.IKullaniciRepository;
import tr.edu.aybu.iamavolunteer.util.Utils;


/*
 * @author: bh 
 * @date: 27.02.2023
 * @time: 19:40
 * 
 * */
@Service
public class DosyaService implements IDosyaService
{
	private final Path root = Paths.get("c:\\dosyalar");
	
	 @Autowired
	  private IDosyaRepository dosyaRepository;

	 @Autowired
	  private IKullaniciRepository kullaniciRepository;
	 
	 	
	 
	 @Autowired	
	 private Utils utils;

//	 @Autowired
//	 private MessageSource messageSource;	 

	 
	 @Override
	 @Transactional
	 public Long dosyaKaydet(MultipartFile prmDosya, String dilKodu)  {
		
		//Mesajlar
//		String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.hata.kayitEdilemedi",null, LocaleUtils.toLocale(dilKodu) )).toString();
    	String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.hata.kayitEdilemedi",dilKodu) ).toString();

        Dosya dosya = new Dosya();
        String yeniDosyaAdi = "";
        dosya.setDosyaTuru(prmDosya.getContentType());
        dosya.setDosyaBuyukluk(prmDosya.getSize());
        dosya.setKayitZaman(LocalDateTime.now());
        dosya.setKayitDurum(KayitDurum.aktif);
        try {        	
    		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    		String oturumKullaniciAdi= authentication.getName();
    		Optional<Kullanici> vtKullanici = kullaniciRepository.findByUsername(oturumKullaniciAdi);
            dosya.setOidYukleyenKullanici( vtKullanici.get().getOid() );

            LocalDateTime zaman = LocalDateTime.now();
            DateTimeFormatter zamanFormat = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
            
            String dosyaUzanti = prmDosya.getOriginalFilename().split("\\.")[1]; 
            yeniDosyaAdi = vtKullanici.get().getOid()+"_"+zaman.format(zamanFormat)+"."+dosyaUzanti;
            dosya.setDosyaAdi(yeniDosyaAdi);
		} 
        catch (Exception e) {
			e.printStackTrace();
			throw new ApiRequestException(hataMesaj0);
		}
       
        
        try {        	
            dosyaRepository.kullaniciDosyaSil(dosya.getOidYukleyenKullanici());
		} 
        catch (Exception e) {
			//e.printStackTrace();
		}
        
    
        try {
        	
            Long oid = dosyaRepository.save(dosya).getOid(); 
            Files.copy(prmDosya.getInputStream(), this.root.resolve(dosya.getDosyaAdi()));	
            return oid;
            
          } catch (Exception e) {
        	  e.printStackTrace();
        	  throw new ApiRequestException(hataMesaj0);
          }
        
	
     
	 }
	 
		@Override
		 public Resource dosyaGetir(String dosyaAdi, String dilKodu) { 

			//Mesajlar
			//String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.DosyaService.dosyaGetir.hata.dosyaOkunamadi", null,  LocaleUtils.toLocale(dilKodu) )).toString();
			String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.DosyaService.dosyaGetir.hata.dosyaOkunamadi",dilKodu) ).toString();
			
			  try {
				  
				  
				  Path file = root.resolve(dosyaAdi);
			      Resource resource = new UrlResource(file.toUri());
		
			      if (resource.exists() || resource.isReadable()) {

			    	  
			    	  return resource;
			      } 
			      else 
			    	  throw new ApiRequestException(hataMesaj0);
			        
			    } catch (MalformedURLException e) {
			      
			    	throw new RuntimeException("Error: " + e.getMessage());
			    }
				
		 }
		 
		 
		
		@Override
		 public Resource profilResimGetir(Long oidKullanici, String dilKodu) { 

			//Mesajlar
			//String hataMesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.DosyaService.dosyaGetir.hata.dosyaOkunamadi", null,  LocaleUtils.toLocale(dilKodu) )).toString();
			String hataMesaj0 = utils.failureResponse( utils.languageDegerGetir("messages","apiresp.DosyaService.dosyaGetir.hata.dosyaOkunamadi",dilKodu) ).toString();
			
			String dosyaAdi = "";
				  
			Path file = root.resolve(dosyaAdi);
			Resource resource;

			Kullanici kullanici = kullaniciRepository.getById(oidKullanici);
			
			String defaultDosyaAdi = "";
			
			if (kullanici.getKullaniciTur() == Consts.KullaniciTur.doktor)
				defaultDosyaAdi = "default_doktor.jpg";
			else if (kullanici.getKullaniciTur() == Consts.KullaniciTur.hasta)
				defaultDosyaAdi = "default_H"+kullanici.getCinsiyet()+".jpg";
			
			
			try {
				dosyaAdi = dosyaRepository.profilDosyaAdiGetir(oidKullanici); 
				if (dosyaAdi==null)
					dosyaAdi = defaultDosyaAdi;			
			}
			catch(Exception e){
				dosyaAdi = defaultDosyaAdi;
			}
			
			
			try {
				resource = new UrlResource(file.toUri()+dosyaAdi);
			    if (resource.exists() || resource.isReadable()) {

			    	return resource;
			    } 
			    else 
			    	throw new ApiRequestException(hataMesaj0);
	
			} catch (MalformedURLException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
			return null;
			
		 }
		
	/*
	@Override
	  public Stream<Path> loadAll() {
	    try {
	      return Files.walk(this.root, 1).filter(path -> !path.equals(this.root)).map(this.root::relativize);
	    } catch (IOException e) {
	      throw new RuntimeException("Could not load the files!");
	    }
	  }
	 */
	 
	 
	 
	 
	 
}