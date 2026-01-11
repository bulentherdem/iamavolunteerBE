package tr.edu.aybu.iamavolunteer.controller;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

import javax.servlet.http.HttpServletResponse;

import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import tr.edu.aybu.iamavolunteer.service.IDosyaService;
import tr.edu.aybu.iamavolunteer.service.IKullaniciService;

/*
 * @author: bh 
 * @date: 07.04.2023
 * @time: 00:04
 * 
 * */

@Controller
public class HtmlController {
	
	@Autowired
	private IKullaniciService userService;	
	
	@Autowired
	private IDosyaService dosyaService;	
	
    @GetMapping(value = "/kullaniciHesapAktivasyon", produces = "text/html;charset=UTF-8")
    @ResponseBody
    public String kullaniciHesapAktivasyon(
    		@RequestParam(value = "key", required = false) String key, String dilKodu
    		) {
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

		return userService.kullaniciHesapAktivasyon(key, dilKoduSecilen);
 	}
  
    @GetMapping(value = "/profilResimGetir", produces = "text/html;charset=UTF-8")
    @ResponseBody
    public ResponseEntity<?> profilResimGetir(
    		@RequestParam(value = "oidKullanici", required = false) Long oidKullanici, String dilKodu
    		) {

    	  String contentType = "application/octet-stream";

    	  
    	 String dilKoduSecilen = "en";
  		 if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
  			dilKoduSecilen = dilKodu;
		 
		  return ResponseEntity.ok()
	                .contentType(MediaType.parseMediaType(contentType))
//	                .header(HttpHeaders.CONTENT_DISPOSITION, headerValue)
	                .body( dosyaService.profilResimGetir(oidKullanici, dilKoduSecilen) );		
		
		
 	}
  

    @GetMapping(value = "/dosyaGetir", produces = "text/html;charset=UTF-8")
    @ResponseBody
    public ResponseEntity<?> dosyaGetir(
    		@RequestParam(value = "dosyaAdi", required = true) String dosyaAdi, String dilKodu) {

    	  String contentType = "application/octet-stream";
  		String dilKoduSecilen = "en";
  		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
  			dilKoduSecilen = dilKodu;
		 
		  return ResponseEntity.ok()
	                .contentType(MediaType.parseMediaType(contentType))
	                .body( dosyaService.dosyaGetir(dosyaAdi, dilKoduSecilen) );		
		
		
 	}
    
    /*
    @RequestMapping(value = "/apkGetir/{dosyaAdi}", method = RequestMethod.GET)
    @ResponseBody
    public FileSystemResource apkGetir(@PathVariable("dosyaAdi") String dosyaAdi, HttpServletResponse response) {
    	Path root = Paths.get("c:\\dosyalar\\DYLHP\\APK");
    	response.setContentType("application/octet-stream");      
        response.setHeader("Content-Disposition", "attachment; "+dosyaAdi); 
        Path file = root.resolve(dosyaAdi);
        return new FileSystemResource( file ); 
    }
  */
    @RequestMapping(value = "/apkGetir", method = RequestMethod.GET, produces="application/apk")
    public ResponseEntity<InputStreamResource> download() throws IOException {

        File file = new File("c:/dosyalar/DYLHP/APK/dylhp.apk");
        if (!file.exists()) {
            file = new File("D:/test.apk");
            if(!file.exists()) {
                throw new FileNotFoundException("Oops! File not found");
            }
        }

        InputStreamResource isResource = new InputStreamResource(new FileInputStream(file));
        FileSystemResource fileSystemResource = new FileSystemResource(file);
        String fileName = FilenameUtils.getName(file.getAbsolutePath());
       // fileName=new String(fileName.getBytes("UTF-8"),"iso-8859-1");
        fileName=new String(fileName.getBytes("UTF-8"));
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.add("Cache-Control", "no-cache, no-store, must-revalidate");
        headers.add("Pragma", "no-cache");
        headers.add("Expires", "0");
        headers.setContentLength(fileSystemResource.contentLength());
        headers.setContentDispositionFormData("attachment", fileName);
        return new ResponseEntity<InputStreamResource>(isResource, headers, HttpStatus.OK);
    }
  
  
  
    @RequestMapping(value = "/nasilCalisirPdfGetir/{dosyaAdi}", method = RequestMethod.GET)
    @ResponseBody
    public FileSystemResource dosyaGetir(@PathVariable("dosyaAdi") String dosyaAdi, HttpServletResponse response) {
    	Path root = Paths.get("c:\\dosyalar\\DYLHP\\HIW");
    	response.setContentType("application/pdf");      
        response.setHeader("Content-Disposition", "attachment; "+dosyaAdi); 
        Path file = root.resolve(dosyaAdi);
        return new FileSystemResource( file ); 
    }
  

    
}
