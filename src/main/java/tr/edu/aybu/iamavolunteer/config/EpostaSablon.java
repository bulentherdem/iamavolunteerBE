package tr.edu.aybu.iamavolunteer.config;

import java.io.UnsupportedEncodingException;
import java.net.InetAddress;
import java.net.URLEncoder;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;

import tr.edu.aybu.iamavolunteer.config.Consts.KullaniciTur;
import tr.edu.aybu.iamavolunteer.exception.ApiRequestException;
import tr.edu.aybu.iamavolunteer.model.Kullanici;
import tr.edu.aybu.iamavolunteer.util.Utils;



public class EpostaSablon {
	
	
	@Autowired
	private MessageSource messageSource;
	
	@Autowired	
	private Utils utils;	
	
	public JSONObject yeniKullaniciEpostaHazirla(Kullanici kullanici, String dilKodu) throws UnsupportedEncodingException  { 
		
		JSONObject epostaJson = new JSONObject();
		
//		epostaJson.put("konu", utils.successResponse(messageSource.getMessage("eposta.yeniKullaniciAktivasyon.konu",null,  LocaleUtils.toLocale(dilKodu) )).get("messageTxt").toString() );
		epostaJson.put("konu", utils.successResponse(utils.languageDegerGetir("messages","eposta.yeniKullaniciAktivasyon.konu",dilKodu) ).get("messageTxt").toString() );
		epostaJson.put("kime", kullanici.getEposta() );

		/*TODO foto yüklemesi varsa maile getirilebilir? */
		
		String cinsiyeteGoreIcon = "";
		if ( kullanici.getCinsiyet() == Consts.Cinsiyet.belirtilmedi ) 
		{
			cinsiyeteGoreIcon = "https://freesvg.org/img/1488994641.png";				
		}
		else if ( kullanici.getCinsiyet() == Consts.Cinsiyet.erkek ) { 
			
			if  (kullanici.getKullaniciTur() == KullaniciTur.doktor || kullanici.getKullaniciTur() == KullaniciTur.diyetisyen)
					cinsiyeteGoreIcon = "https://freesvg.org/img/doctor_white_coat.png";				
			else
				cinsiyeteGoreIcon = "https://freesvg.org/storage/img/thumb/acspike_male_user_icon.png";				
		
		}else if ( kullanici.getCinsiyet() == Consts.Cinsiyet.kadın ) {

			if (kullanici.getKullaniciTur() == KullaniciTur.doktor || kullanici.getKullaniciTur() == KullaniciTur.diyetisyen)
					cinsiyeteGoreIcon = "https://freesvg.org/img/first_responder_06_doctor.png";				
			else
				cinsiyeteGoreIcon = "https://freesvg.org/storage/img/thumb/1459344336.png";				
		}
		
		try {
			/*
			String hosgeldiniz = utils.successResponse(messageSource.getMessage("eposta.yeniKullaniciAktivasyon.hosGeldiniz",null,  LocaleUtils.toLocale(dilKodu) )).get("messageTxt").toString();
			String bilgilendirme = utils.successResponse(messageSource.getMessage("eposta.yeniKullaniciAktivasyon.bilgilendirme",null,  LocaleUtils.toLocale(dilKodu) )).get("messageTxt").toString();
			String aktifEtDugme = utils.successResponse(messageSource.getMessage("eposta.yeniKullaniciAktivasyon.aktifEtDugme",null,  LocaleUtils.toLocale(dilKodu) )).get("messageTxt").toString();
			*/
			String hosgeldiniz =  utils.successResponse( utils.languageDegerGetir("messages","eposta.yeniKullaniciAktivasyon.hosGeldiniz",dilKodu) ).get("messageTxt").toString();
			String bilgilendirme =  utils.successResponse( utils.languageDegerGetir("messages","eposta.yeniKullaniciAktivasyon.bilgilendirme",dilKodu) ).get("messageTxt").toString();
			String aktifEtDugme =  utils.successResponse( utils.languageDegerGetir("messages","eposta.yeniKullaniciAktivasyon.aktifEtDugme",dilKodu) ).get("messageTxt").toString();
			
			
			String hostIp[] = InetAddress.getLocalHost().toString().split("/");
			String IP = hostIp[1];

			
		    String encodedStr = URLEncoder.encode( kullanici.getOid()+"_"+kullanici.getPassword() , StandardCharsets.UTF_8.toString());   
			String icerik = 
					 "<html>"
					+ "<head> "
					+ "  <meta charset='utf-8'> "
					+ "  <meta http-equiv='Content-type' content='text/html; charset=UTF-8'>"
					+ "  <meta name='viewport' content='width=device-width, initial-scale=1'> "
					+ "  <link rel='stylesheet' href='https://www.w3schools.com/w3css/4/w3.css'> "
					+ "</head> "
					+ "<body> "
					+ " "
					+ "<div class='w3-container'> "
					+ " "
					+ "  <div class='w3-card-4' style='width:70%'> "
					+ "    <header class='w3-container w3-light-grey'> "
					+ "      <h3>"+kullanici.getAdi()+" "+kullanici.getSoyadi()+", "+hosgeldiniz+"</h3> "
					+ "    </header> "
					+ "    <div class='w3-container'> "
					+ "      <br> "
					+ "      <hr> "					
					+ "	 <img src='"+cinsiyeteGoreIcon+"' alt='photo' class='w3-left w3-circle w3-margin-right' style='width:60px'>   "
					+ "	   "
					+ "	   "
					+ "      <p>"+bilgilendirme+" <a href=\"http://"+IP+":8080/kullaniciHesapAktivasyon?key="+encodedStr+"&dilKodu="+dilKodu+" \"><b>"+aktifEtDugme+"</b></a> </p> "
					+ "      <br> "
					+ "      <hr> "
					+ "      <br> "
					+ "    </div> "
					+ "  </div> "
					+ "</div> "
					+ " "
					+ "</body> "
					+ "</html>";
			
					epostaJson.put("icerik", icerik );
			
			
				} catch (UnknownHostException e) {
					e.printStackTrace();
				}
		
		return epostaJson;
	}
	

	public JSONObject bilgilendirmeEpostaHazirla(Kullanici kullanici, String bildirimIkon, String bildirimBaslik, String bildirim, String dilKodu) throws UnsupportedEncodingException  { 

		//String hatamesaj0 = utils.failureResponse(messageSource.getMessage("apiresp.hata.beklenmeyenSistemHatasi",null,  LocaleUtils.toLocale(dilKodu) )).get("messageTxt").toString();
		String hatamesaj0 =  utils.failureResponse( utils.languageDegerGetir("messages","apiresp.hata.beklenmeyenSistemHatasi",dilKodu) ).toString();;

		JSONObject epostaJson = new JSONObject();
		
		String hitap = "";
		if (kullanici!=null) {
			epostaJson.put("konu", bildirimBaslik );
			epostaJson.put("kime", kullanici.getEposta() );
			hitap = kullanici.getAdi()+ " "+kullanici.getSoyadi();
		}
		
		
		String hostIp[];
		String IP=""; 
		try {
			hostIp = InetAddress.getLocalHost().toString().split("/");
			IP = hostIp[1];
		} catch (UnknownHostException e1) {
			e1.printStackTrace();
			throw new ApiRequestException(hatamesaj0);
		}
		
		try {
			
			String icerik =" <!DOCTYPE html>"
					+ "<html>"
					+ "<head>"
					+ "<title>CSS Template</title>"
					+ "<meta charset=\"utf-8\">"
					+ "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">"
					+ "<style>"
					+ "* {"
					+ "  box-sizing: border-box;"
					+ "}"
					+ ""
					+ "body {"
					+ "  font-family: Arial, Helvetica, sans-serif;"
					+ "}"
					+ ""
					+ "/* Style the header */"
					+ "header {"
					+ "  background-color: #506CC1;"
					+ "  padding: 1px;"
					+ "  text-align: left;"
					+ "  font-size: 16px;"
					+ "  color: white;"
					+ "}"
					+ ""
					+ "/* Create two columns/boxes that floats next to each other */"
					+ "nav {"
					+ "  float: left;"
					+ "  width: 8%;"
					+ "  height: 200px; /* only for demonstration, should be removed */"
					+ "  background: #ccc;"
					+ "  padding: 20px;"
					+ "}"
					+ ""
					+ "/* Style the list inside the menu */"
					+ "nav ul {"
					+ "  list-style-type: none;"
					+ "  padding: 0;"
					+ "}"
					+ ""
					+ "article {"
					+ "  float: left;"
					+ "  padding: 12px;"
					+ "  width: 92%;"
					+ "  background-color: #f1f1f1;"
					+ "  height: 200px; /* only for demonstration, should be removed */"
					+ "}"
					+ ""
					+ "/* Clear floats after the columns */"
					+ "section::after {"
					+ "  content: \"\";"
					+ "  display: table;"
					+ "  clear: both;"
					+ "}"
					+ ""
					+ "/* Style the footer */"
					+ "footer {"
					+ "  background-color: #506CC1;"
					+ "  padding: 0px;"
					+ "  text-align: right;"
					+ "  color: white;"
					+ "	  height: 25px;  "
					+ "}"
					+ ""
					+ "/* Responsive layout - makes the two columns/boxes stack on top of each other instead of next to each other, on small screens */"
					+ "@media (max-width: 600px) {"
					+ "  nav, article {"
					+ "    width: 100%;"
					+ "    height: auto;"
					+ "  }"
					+ "}"
					+ "</style>"
					+ "</head>"
					+ "<body>"
					+ ""
					+ ""
					+ "<header>"
					+ "  <h2>&nbsp; <img align=center style=\"width:75px;height:75px;\" src=\"http://"+IP+":8080/api/mobil/logodhp.png\" >&nbsp;&nbsp;"+bildirimBaslik+"</h2>"
					+ "</header>"
					+ ""
					+ "<section>"
					+ "  <nav>"
					+ bildirimIkon 
					+ "  </nav>"
					+ "  "
					+ "  <article>"
					+ "    <h1>"+hitap+" </h1>"
					+ "    <p>"+bildirim +" </p>"
					+ "  </article>"
					+ "</section>"
					+ ""
					+ "<footer>"
					+ "  <p align=right class=footer> "  
					+ "    <font color=white><b>Copyright © DYLHP 2023</b></font> "
					+ "  </p>"
					+ "</footer>"
					+ ""
					+ "</body>"
					+ "</html>"
					+ "";
			
					epostaJson.put("icerik", icerik );
			
			
				} catch (Exception e) {
					e.printStackTrace();
				}
		
		return epostaJson;
	}
	
	
	
}

