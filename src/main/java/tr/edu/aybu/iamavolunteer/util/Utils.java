package tr.edu.aybu.iamavolunteer.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.json.JSONArray;
import org.json.JSONObject;

import tr.edu.aybu.iamavolunteer.config.Consts;

/*
 * @author: bh 
 * @date: 29.08.2022
 * @time: 23:37
 * 
 * */

public class Utils
{

	
	public JSONObject successResponse(String apiMessage) {
	    JSONObject success = new JSONObject();
	    success.put("responseType", "success");
	    success.put("messageTxt", apiMessage);
	    return success;
	}

	public JSONObject failureResponse(String apiMessage) {
	    JSONObject failure= new JSONObject();
	    failure.put("responseType", "failure");
	    failure.put("messageTxt", apiMessage);
	    return failure;
	}

	public JSONObject infoResponse(String apiMessage) {
	    JSONObject failure= new JSONObject();
	    failure.put("responseType", "info");
	    failure.put("messageTxt", apiMessage);
	    return failure;
	}
	
	
	
	
	public String languageDegerGetir(String dosyaAdi, String degisken, String dilKodu) {
		
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;
		
		String frontendDosyaYolu = Consts.i18nDosyaYolu+dosyaAdi+"_"+dilKoduSecilen.substring(0,2)+".properties";
				
		try {
			    File fileDir = new File(frontendDosyaYolu);
	
			    BufferedReader in = new BufferedReader( new InputStreamReader(new FileInputStream(fileDir), "UTF-8"));
	
			    String str;
	
			    while ((str = in.readLine()) != null) {
			        
			        String[] parca = str.split(" = ");
			        if (parca[0].equals(degisken)) {
			        	in.close();	
			        	return parca[1];
					}		        		        
			    }
		        in.close();		        	
		    } 
		    catch (UnsupportedEncodingException e) 
		    {
		        System.out.println(e.getMessage());
		    } 
		    catch (IOException e) 
		    {
		        System.out.println(e.getMessage());
		    }
		    catch (Exception e)
		    {
		        System.out.println(e.getMessage());
		    }			
		
		return "---";	
	}
	
	public String frontendEkranEtiketListe(String sayfaAdi, String dilKodu) {
		

		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

		
		
		JSONArray liste = new JSONArray();
		
		String frontendDosyaYolu = Consts.i18nDosyaYolu+"frontend_"+dilKoduSecilen.substring(0,2)+".properties";
				
		try {
			    File fileDir = new File(frontendDosyaYolu);
	
			    BufferedReader in = new BufferedReader( new InputStreamReader(new FileInputStream(fileDir), "UTF-8"));
	
			    String str;
	
			    while ((str = in.readLine()) != null) {
			        
					JSONObject prm = new JSONObject();
					
					String[] parca = str.split(" = ");
					String[] degisken = parca[0].split("\\.");
					
					if (degisken[0].equals(sayfaAdi) || degisken[0].equals("ortak") ) {
						prm.put("degisken", parca[0] );
						prm.put("icerik", parca[1] );
						liste.put(prm);
					}		        
			    }
		        in.close();		        	
			    return liste.toString();
		    } 
		    catch (UnsupportedEncodingException e) 
		    {
		        System.out.println(e.getMessage());
		    } 
		    catch (IOException e) 
		    {
		        System.out.println(e.getMessage());
		    }
		    catch (Exception e)
		    {
		        System.out.println(e.getMessage());
		    }			
		
		return "---";	
	}
	
	  public static JSONArray moveToFront(JSONArray jsonArray, String key, String valueToMoveToFront) {
	        // JSON dizisini List'e çeviriyoruz
	        List<JSONObject> jsonList = new ArrayList<>();
	        for (int i = 0; i < jsonArray.length(); i++) {
	            jsonList.add(jsonArray.getJSONObject(i));
	        }

	        // Belirli bir öğeyi buluyoruz
	        JSONObject itemToMoveToFront = null;
	        for (JSONObject obj : jsonList) {
	            if (obj.getString(key).equals(valueToMoveToFront)) {
	                itemToMoveToFront = obj;
	                break;
	            }
	        }

	        // Öğeyi başa almak için önce listeden çıkarıp, ardından başa ekliyoruz
	        if (itemToMoveToFront != null) {
	            jsonList.remove(itemToMoveToFront);
	            jsonList.add(0, itemToMoveToFront);
	        }

	        // Güncellenmiş JSON nesnelerini yeni bir JSONArray'e ekliyoruz
	        JSONArray sortedJsonArray = new JSONArray();
	        for (JSONObject obj : jsonList) {
	            sortedJsonArray.put(obj);
	        }

	        return sortedJsonArray; // Güncellenmiş JSONArray'i geri döndürüyoruz
	    }	
	
	public String parametreListe(String parametre, String dilKodu) {
		
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;

		JSONArray liste = new JSONArray();
		
		String parametreDosyaYolu = Consts.i18nDosyaYolu+"parameters_"+dilKoduSecilen.substring(0,2)+".properties";
				
		try {
			    File fileDir = new File(parametreDosyaYolu);
	
			    BufferedReader in = new BufferedReader(
			       new InputStreamReader(new FileInputStream(fileDir), "UTF-8"));
	
			    String str;
	
			    while ((str = in.readLine()) != null) {
			        
			        JSONObject prm = new JSONObject();

			        String[] parca = str.split(" = ");
			        
			        if (parca[0].equals(parametre)) {
			        	String[] deger = parca[1].split("_");
			        	
			        	if (!parametre.equals("diller"))
			        		prm.put("kod", Integer.parseInt(deger[0]) );
			        	else
			        		prm.put("kod", deger[0] );
			        		
			        	prm.put("icerik", deger[1] );
			        	liste.put(prm);
			        }
			        
			    }
	            in.close();
		    } 
		    catch (UnsupportedEncodingException e) 
		    {
		        System.out.println(e.getMessage());
		    } 
		    catch (IOException e) 
		    {
		        System.out.println(e.getMessage());
		    }
		    catch (Exception e)
		    {
		        System.out.println(e.getMessage());
		    }			

		List<JSONObject> jsonListe = new ArrayList<>();
		
        for (int i = 0; i < liste.length(); i++) {
        	jsonListe.add(liste.getJSONObject(i));
        }
	
        
        Locale locale = new Locale.Builder().setLanguage(dilKodu).setRegion(dilKodu).build();
        Collator collator = Collator.getInstance(locale);
        
        Collections.sort(jsonListe, Comparator.comparing(obj -> obj.getString("icerik"), collator));     
        
        
        JSONArray sortedJsonArray = new JSONArray();
        for (JSONObject obj : jsonListe) {
            sortedJsonArray.put(obj);
        }
        //[{"kod":"en","icerik":"Arabic"},{"kod":"en","icerik":"Chinese"},{"kod":"nl","icerik":"Dutch"},{"kod":"en","icerik":"English"},{"kod":"en","icerik":"French"},{"kod":"en","icerik":"German"},{"kod":"en","icerik":"Greek"},{"kod":"en","icerik":"Italian"},{"kod":"en","icerik":"Japanese"},{"kod":"en","icerik":"Korean"},{"kod":"pl","icerik":"Polish"},{"kod":"en","icerik":"Russian"},{"kod":"en","icerik":"Spanish"},{"kod":"tr","icerik":"Turkish"}]		

        if (parametre.equals("diller")) {

	       	 String key = "kod";
	         String valueToMoveToFront = "pl";
	         sortedJsonArray = moveToFront(sortedJsonArray, key, valueToMoveToFront);      
	    
	         valueToMoveToFront = "nl";
	         sortedJsonArray = moveToFront(sortedJsonArray, key, valueToMoveToFront);      
	    
	         valueToMoveToFront = "en";
	         sortedJsonArray = moveToFront(sortedJsonArray, key, valueToMoveToFront);      
	    
	         valueToMoveToFront = "tr";
	         sortedJsonArray = moveToFront(sortedJsonArray, key, valueToMoveToFront);      
	    	    
        }
        
        
        
		return sortedJsonArray.toString();	
	}
	
	
	public String parametreDegerGetir(String parametre, int kod, String dilKodu) {
		
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;
		
		String parametreDosyaYolu = Consts.i18nDosyaYolu+"parameters_"+dilKoduSecilen.substring(0,2)+".properties";
				
		try {
			    File fileDir = new File(parametreDosyaYolu);
	
			    BufferedReader in = new BufferedReader(
			       new InputStreamReader(new FileInputStream(fileDir), "UTF-8"));
	
			    String str;
	
			    while ((str = in.readLine()) != null) {
			        
			        String[] parca = str.split(" = ");
			        
			        if (parca[0].equals(parametre)) {
			        	String[] deger = parca[1].split("_");
			        	
			        	if ( Integer.parseInt(deger[0]) ==  kod ) {
			        		in.close();
			        		return deger[1];
			        	}
			        }
			        
			    }
	            in.close();
		    } 
		    catch (UnsupportedEncodingException e) 
		    {
		        System.out.println(e.getMessage());
		    } 
		    catch (IOException e) 
		    {
		        System.out.println(e.getMessage());
		    }
		    catch (Exception e)
		    {
		        System.out.println(e.getMessage());
		    }			
		
		return "---";	
	}
	
	
	public String parametreTopluDegerGetir(String parametre, String degerListe, String dilKodu) {
		
		String dilKoduSecilen = "en";
		if (!dilKodu.isEmpty() && !dilKodu.equals("us"))
			dilKoduSecilen = dilKodu;
		
		if (degerListe == null || degerListe.equals("0")  || degerListe.equals("") )
			return ""; 
		
		String degerler[] = degerListe.split(",");
		String degerStr = "";
		String ayirac = ""; 
		
		for(String deger : degerler) {
			degerStr += ayirac + parametreDegerGetir(parametre, Integer.parseInt( deger ), dilKoduSecilen);
			ayirac = ",";
		}
		
		
		return degerStr;
	}
	
	 public static String capitalizeFirstLetter(String str) {
	        if (str == null || str.isEmpty()) {
	            return str;  // Boş veya null stringleri olduğu gibi döndür
	        }
	        // İlk harfi büyük yap, geri kalanı olduğu gibi bırak
	        return str.substring(0, 1).toUpperCase() + str.substring(1);
	    }
	

}
