package tr.edu.aybu.iamavolunteer.repository.querylist;

/*
 * @author: bh 
 * @date: 13.03.2023
 * @time: 19:51
 * 
 * */

public interface IHastaMuayeneListeItem {

	String getOidMuayene();
	String getOidDoktor();
	String getRandevuTarih();
	String getRandevuBaslamaSaat();
	String getRandevuBitisSaat();
	String getDoktorAdi();	
	String getDoktorSoyadi();	
	String getDoktorBrans();	
	String getDoktorCinsiyet();	
	String getDoktorYas();	
	String getMuayeneDurum();
	String getOidiptalEden();
	String getOidHasta();
}
