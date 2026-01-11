package tr.edu.aybu.iamavolunteer.repository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import tr.edu.aybu.iamavolunteer.config.Consts;
import tr.edu.aybu.iamavolunteer.config.Consts.KayitDurum;
import tr.edu.aybu.iamavolunteer.config.Consts.MuayeneDurum;
import tr.edu.aybu.iamavolunteer.config.Consts.RandevuDurum;
import tr.edu.aybu.iamavolunteer.model.Randevu;
import tr.edu.aybu.iamavolunteer.repository.querylist.IRandevuAramaItem;
import tr.edu.aybu.iamavolunteer.repository.querylist.IRandevularimListeItem;



/*
 * @author: bh 
 * @date: 02.09.2022
 * @time: 15:52
 * 
 * */

public interface IRandevuRepository extends JpaRepository<Randevu,Long>{

	
	@Query(value=" select count(1) as randevuAdet  "
            +" from  t_randevu r " 
		    +" where oid_randevu_veren = :oidKullanici "
		    + "  and kayit_durum = " + Consts.KayitDurum.aktif
		    + "  and randevu_tarih = :randevuTarih "
		    + "  and ( ( :baslamaSaat >= baslama_saat and :baslamaSaat <= bitis_saat ) or ( :bitisSaat >= baslama_saat and :bitisSaat <= bitis_saat )   ) ", nativeQuery = true)
	int verilenRandevuKesisti(  @Param("oidKullanici") Long oidKullanici, 
								@Param("randevuTarih") LocalDate randevuTarih, 
								@Param("baslamaSaat") LocalTime baslamaSaat, 
								@Param("bitisSaat") LocalTime bitisSaat) ;
    
	
	@Query(value=" select r.oid as oidRandevu, "
			+ "	   coalesce( (select m.oid from t_muayene m where m.oid_randevu = r.oid and m.muayene_durum NOT IN ("+MuayeneDurum.bekleniyor+", "+MuayeneDurum.kullaniciIptal+" ) ), '-1') as oidMuayene, "
			+ "	   r.randevu_tarih as randevuTarih, "
			+ "	   r.baslama_Saat as baslamaSaat, "
			+ "	   r.bitis_Saat as bitisSaat "
			+ " from t_randevu r  "
			+ " where r.kayit_durum = " + Consts.KayitDurum.aktif
			+ "   and r.oid_randevu_veren = :oidkullanici "
			+ "	  and r.randevu_durum IN (" + RandevuDurum.bosta+","+RandevuDurum.alindi+") "
			+ " ORDER BY r.randevu_tarih DESC, r.baslama_Saat ASC", nativeQuery = true)
	List<IRandevularimListeItem> randevularimListe(@Param("oidkullanici") Long oidkullanici) ;
	
	@Modifying	
	@Query("update t_randevu set randevuDurum = " + RandevuDurum.kullaniciIptal + " where oid = :oidRandevu")
	int randevuIptalEt(@Param("oidRandevu") Long oidRandevu) ;
	
	@Modifying	
	@Query("update t_randevu set kayitDurum = "+KayitDurum.silindi+" where oid = :oidRandevu")
	int randevuSil(@Param("oidRandevu") Long oidRandevu) ;
	
	/*
	@Modifying	
 	@Query(value = "UPDATE  t_randevu SET randevu_durum = "+ RandevuDurum.sistemIptal + " WHERE randevu_durum = "+ RandevuDurum.acik+ " and randevu_tarih < now()  ", nativeQuery = true)
 	void randevuSistemIptal() ;
*/
	/*
	@Transactional
	@Modifying(clearAutomatically = true)
	@Query(value = "call public.proc_randevusistemiptal()",nativeQuery = true)
	void randevuSistemIptal() ;
	*/
	
	@Modifying	
 	@Query(value = " update t_randevu set randevu_durum = "+ RandevuDurum.sistemIptal + " "
 			     + " where TO_TIMESTAMP( CAST(randevu_tarih AS TEXT)||' '||CAST(bitis_saat AS TEXT), 'YYYY-MM-DD HH24:MI:SS') < now() "
			     + "   and randevu_durum = "+RandevuDurum.bosta, nativeQuery = true)
 	void doktorRandevuSistemIptal() ;

	


	@Query(value=" select r.oid as oidRandevu, kdb.brans as brans, kd.oid as oidDoktor, kd.adi as doktorAdi, kd.soyadi as doktorSoyadi,  "
			+ "	   r.randevu_tarih as randevuTarihi, r.baslama_saat as baslamaSaat, "
			+ "	   r.bitis_saat as bitisSaat, kd.ulkesi as ulkesi , kd.ili as ili "
			+ " from  t_randevu r, t_kullanici_brans kdb, t_kullanici kd  "
			+ " where r.oid_randevu_veren = kd.oid "
			+ "	 and kd.oid = kdb.oid_kullanici  "
			+ "     and r.randevu_durum = " + Consts.RandevuDurum.bosta
			+ "     and r.kayit_durum = " + Consts.KayitDurum.aktif
			+ "     and (r.randevu_tarih >= TO_DATE(:tarih1, 'YYYY-mm-dd')  or :tarih1 = '' ) "
			+ "     and (r.randevu_tarih <= TO_DATE(:tarih2, 'YYYY-mm-dd') or :tarih2 = '' ) "
			+ "     and (r.oid_randevu_veren  = :oidRandevuVeren or :oidRandevuVeren = -1 ) "
			+ "     and (kd.ulkesi = :ulkesi or :ulkesi = -1 ) "
			+ "     and (kd.ili = :ili or :ili = -1 )"
			+ "     and kdb.brans = :brans "
			+ "   ORDER BY  r.randevu_tarih DESC, r.baslama_Saat ASC ", nativeQuery = true)			
	List<IRandevuAramaItem> randevuAramaListe(
			@Param("tarih1") String tarih1, 
			@Param("tarih2") String tarih2, 
			@Param("ulkesi") short ulkesi, 
			@Param("ili") short ili, 
			@Param("oidRandevuVeren") Long oidRandevuVeren, 
			@Param("brans") short brans ) ;	
	 
	 
}
