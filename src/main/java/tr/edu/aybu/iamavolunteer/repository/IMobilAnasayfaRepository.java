package tr.edu.aybu.iamavolunteer.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tr.edu.aybu.iamavolunteer.config.Consts;
import tr.edu.aybu.iamavolunteer.config.Consts.KayitDurum;
import tr.edu.aybu.iamavolunteer.config.Consts.KullaniciDurum;
import tr.edu.aybu.iamavolunteer.config.Consts.MuayeneDurum;
import tr.edu.aybu.iamavolunteer.config.Consts.RandevuDurum;
import tr.edu.aybu.iamavolunteer.model.Muayene;
import tr.edu.aybu.iamavolunteer.repository.querylist.IFavoriDoktorDetayListeItem;
import tr.edu.aybu.iamavolunteer.repository.querylist.IParametreListeItem;

/*
 * @author: bh 
 * @date: 25.02.2023
 * @time: 15:52
 * 
 * */

public interface IMobilAnasayfaRepository extends JpaRepository<Muayene,Long>{

	@Query(value="  "
			+ "   SELECT k.oid AS oiddoktor, "
			+ "    k.adi AS doktoradi, "
			+ "    k.soyadi AS doktorsoyadi, "
			+ "    k.eposta, "
			+ "    k.calisma_yeri AS calismayeri, "
			+ "    k.mezuniyet_bilgisi AS mezuniyet, "
			+ "    k.cinsiyet, "
			+ "    k.ulkesi, "
			+ "    k.ili, COALESCE(k.web,'') as web, COALESCE(k.linkedin,'') as linkedin, "
			+ "    ROUND( ( "
			+ "			select sum(puan)+20 as performansPuan from (			 "
			+ "			select count(1)*0.1 as puan from t_muayene where oid_doktor = k.oid and muayene_durum = "+MuayeneDurum.tamamlandi+" "
			+ "			UNION ALL "
			+ "			select count(1)*0.1 as puan from t_randevu where oid_randevu_veren = k.oid and randevu_durum IN ("+RandevuDurum.bosta+","+RandevuDurum.alindi+") "
			+ "			UNION ALL "
			+ "			select sum(doktor_yildiz)*4 as puan from t_muayene where oid_doktor = k.oid and muayene_durum = "+MuayeneDurum.tamamlandi+" group by oid_doktor "
			+ "			UNION ALL "
			+ "			select count(1)*0.1 as puan from t_muayene where oid_doktor = k.oid and muayene_durum = "+MuayeneDurum.tamamlandi+" and doktor_ozel_notu is not null "
			+ "			UNION ALL "
			+ "			select count(1)*0.1 as puan from t_muayene where oid_doktor = k.oid and muayene_durum = "+MuayeneDurum.tamamlandi+" and doktor_acik_notu is not null "
			+ "			UNION ALL "
			+ "			select count(1)*(-0.1) as puan from t_muayene where oid_doktor = k.oid and muayene_durum = "+MuayeneDurum.kullaniciIptal+" and oid_iptal_eden = k.oid "
			+ "			UNION ALL "
			+ "			select count(1)*(-0.2) as puan from t_muayene where oid_doktor = k.oid and muayene_durum = "+MuayeneDurum.sistemIptal+" and doktor_giris_saat IS NULL "
			+ "		) T"
			+ "   ),0) as  performansPuan, "
			+ " "
			+ "    k.ilce AS ilcesi, "
			+ "    ( select coalesce( ROUND(avg(doktor_yildiz)/2,2), 0) from t_muayene where oid_doktor=k.oid and muayene_durum="+MuayeneDurum.tamamlandi+" and kayit_durum="+KayitDurum.aktif+" ) AS yildizortalamasi, "
			+ "    ( select coalesce( count(1), 0) from t_muayene where oid_doktor=k.oid and muayene_durum="+MuayeneDurum.tamamlandi+" and kayit_durum="+KayitDurum.aktif+" ) AS baktigihastasayisi, "
			+ "    coalesce( ( SELECT array_to_string(array_agg(DISTINCT kb.brans), ',') AS array_to_string "
			+ "           FROM t_kullanici_brans kb "
			+ "          WHERE kb.oid_kullanici = k.oid "
			+ "          GROUP BY kb.oid_kullanici), '' ) AS brans "
			+ "   FROM t_kullanici k "
			+ "   FULL OUTER JOIN t_randevu r on r.oid_randevu_veren = k.oid  "
			+ "   FULL OUTER JOIN t_muayene m on m.oid_randevu = r.oid"
			+ "   WHERE k.kullanici_tur IN( "+Consts.KullaniciTur.doktor+", "+Consts.KullaniciTur.diyetisyen+" ) "
			+ "    AND ( (:oidDoktor is null or :oidDoktor = -1) OR ( :oidDoktor is not null and k.oid = :oidDoktor ) )"
			+ "    AND k.kullanici_durum="+KullaniciDurum.aktif
			+ "  GROUP BY k.oid"
			+ "  ORDER BY performansPuan DESC"
			+ "  LIMIT 100 "
			+ "  ", nativeQuery = true)
	List<IFavoriDoktorDetayListeItem> favoriDoktorDetayListe(@Param("oidDoktor") Long oidDoktor);


	
	/* Performans Puan hesaplama
	 * 
	 *  Tammlanan muayene sayısı * 1
	 *  verdiği randevu sayısı *1
	 *  aldığı hasta yıldızı * 4
	 *  girdiği doktor özel notu * 1
	 *  girdiği doktor açık notu * 1 
	 *  doktor randevu iptal sayısı * -1
	 *  doktor randevuya katılmadığı sayı * -2
	 *  
	 *  */
	@Query(value="  "
			+ " select sum(puan)+20 as performansPuan from (			 "
			+ "		select count(1)*0.1 as puan from t_muayene where oid_doktor = :oidDoktor and muayene_durum = "+MuayeneDurum.tamamlandi+" "
			+ "		UNION ALL "
			+ "		select count(1)*0.1 as puan from t_randevu where oid_randevu_veren = :oidDoktor and randevu_durum IN ("+RandevuDurum.bosta+","+RandevuDurum.alindi+") "
			+ "		UNION ALL "
			+ "		select sum(doktor_yildiz)*4 as puan from t_muayene where oid_doktor = :oidDoktor and muayene_durum = "+MuayeneDurum.tamamlandi+" group by oid_doktor "
			+ "		UNION ALL "
			+ "		select count(1)*0.1 as puan from t_muayene where oid_doktor = :oidDoktor and muayene_durum = "+MuayeneDurum.tamamlandi+" and doktor_ozel_notu is not null "
			+ "		UNION ALL "
			+ "		select count(1)*0.1 as puan from t_muayene where oid_doktor = :oidDoktor and muayene_durum = "+MuayeneDurum.tamamlandi+" and doktor_acik_notu is not null "
			+ "		UNION ALL "
			+ "		select count(1)*(-0.1) as puan from t_muayene where oid_doktor = :oidDoktor and muayene_durum = "+MuayeneDurum.kullaniciIptal+" and oid_iptal_eden = :oidDoktor"
			+ "		UNION ALL "
			+ "		select count(1)*(-0.2) as puan from t_muayene where oid_doktor = :oidDoktor and muayene_durum = "+MuayeneDurum.sistemIptal+" and doktor_giris_saat IS NULL"
			+ ") T"
			+ ""
			+ "   ", nativeQuery = true)
	int doktorPerformansPuanGetir(@Param("oidDoktor") Long oidDoktor);


	@Query(value="  "
			+ " select parametre_adi as parametreAdi, parametre_deger as parametreDeger"
			+ " from t_parametre "
			+ " where parametre_adi='appId' OR parametre_adi='appSign' "
			+ "   ", nativeQuery = true)
	List<IParametreListeItem> zegocloudBilgileriGetir();



 
	
	
	
	
}

