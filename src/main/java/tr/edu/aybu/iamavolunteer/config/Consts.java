package tr.edu.aybu.iamavolunteer.config;

public final class Consts {
	
	public static final String defaultLanguage = "us";

	public static final String i18nDosyaYolu = "C:\\eclipse-workspace\\iamavolunteer\\src\\main\\resources\\languages\\";
	

	public static final String imagesPath = "C:\\eclipse-workspace\\iamavolunteer\\src\\main\\resources\\images\\";
	
	
	public static final int maxFileSize = 5242880; //5MB
	
	public class Eposta{
	
		public static final String host = "smtp.gmail.com";
		public static final String port = "587";
		public static final String userName = "dylhp01@gmail.com";
		public static final String mailFrom = "noreplay@dylhp.org";
		public static final String password = "qnwvbkxzrbmwugln";
		
		public static final String uyariResim = "   <img style=\"width:100px;height:100px;\" src=\"https://freesvg.org/storage/img/thumb/warningSmall.png\" >";
		public static final String bilgiResim = "   <img style=\"width:100px;height:100px;\" src=\"https://freesvg.org/storage/img/thumb/info.png\" >";
		public static final String hataResim = "   <img style=\"width:100px;height:100px;\" src=\"https://freesvg.org/img/pippo.png\" >";
	
	}	
	
	
	
	public class KayitDurum{
		
		public static final byte silindi = -1;  
		public static final byte aktif = 1;  
	}
	
					
	public class KanGrubu{
		
		public static final byte ArhP = 1;  
		public static final byte ArhN = 2;  
		public static final byte BrhP = 3;  
		public static final byte BrhN = 4;  
		public static final byte ABrhP = 5;  
		public static final byte ABrhN = 6;  
		public static final byte SifirRhP = 7;  
		public static final byte SifirRhN = 8; 
		
	}
			
	public class Cinsiyet{
		
		public static final byte erkek = 1;  
		public static final byte kadın = 2;  
		public static final byte belirtilmedi = 3;  
	}
	
	
	public class RandevuDurum{
		
		public static final byte bosta = 1;  
		public static final byte alindi = 2;  
		public static final byte kullaniciIptal = 3;  
		public static final byte sistemIptal = 4;  
	}
	
	public class MuayeneDurum{
		
		public static final byte bekleniyor = 1;  
		public static final byte tamamlandi = 2;  
		public static final byte kullaniciIptal = 3;  
		public static final byte sistemIptal = 4;  
	}
	
	public class KullaniciTur{
		
		public static final byte hasta = 1;  
		public static final byte fitnesKatilimci = 2;  
		public static final byte doktor = 100;  
		public static final byte diyetisyen = 101;  
		public static final byte egitmen = 102;  
		

		public static final String kt1 = "hasta";  
		public static final String kt2 = "fitnesKatilimci";  
		public static final String kt100 = "doktor";  
		public static final String kt101 = "diyetisyen";  
		public static final String kt102 = "egitmen";     
		
	}
	
	public class KullaniciDurum{
		
		public static final byte aktif = 1;  
		public static final byte pasif = 2;  
		public static final byte askida = 3;  
	}
	
}

