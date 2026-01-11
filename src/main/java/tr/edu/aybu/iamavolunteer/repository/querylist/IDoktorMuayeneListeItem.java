package tr.edu.aybu.iamavolunteer.repository.querylist;

/*
 * @author: bh 
 * @date: 13.03.2023
 * @time: 19:51
 * 
 * */

public interface IDoktorMuayeneListeItem {

	String getOidMuayene();
	String getOidRandevu();
	String getOidHasta();
	String getRandevuTarih();
	String getRandevuBaslamaSaat();
	String getRandevuBitisSaat();
	String getHastaAdi();	
	String getHastaSoyadi();	
	String getHastaCinsiyet();	
	String getHastaYas();	
	String getOidiptalEden();
	String getMuayeneDurum();
}
