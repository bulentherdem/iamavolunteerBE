package tr.edu.aybu.iamavolunteer.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import tr.edu.aybu.iamavolunteer.config.Consts.MuayeneDurum;
import tr.edu.aybu.iamavolunteer.config.Consts.RandevuDurum;
import tr.edu.aybu.iamavolunteer.model.Muayene;
import tr.edu.aybu.iamavolunteer.repository.querylist.IDoktorMuayeneItem;
import tr.edu.aybu.iamavolunteer.repository.querylist.IDoktorMuayeneListeItem;
import tr.edu.aybu.iamavolunteer.repository.querylist.IDoktorYildizBilgileriListeItem;
import tr.edu.aybu.iamavolunteer.repository.querylist.IDoktoraHastaYorumlariListeItem;
import tr.edu.aybu.iamavolunteer.repository.querylist.IDoktoraOzelDoktorGorusleriItem;
import tr.edu.aybu.iamavolunteer.repository.querylist.IHastaMuayeneListeItem;
import tr.edu.aybu.iamavolunteer.repository.querylist.IHastayaAcikDoktorGorusleriItem;

/*
 * @author: bh 
 * @date: 02.09.2022
 * @time: 15:52
 * 
 * */

public interface IMuayeneRepository extends JpaRepository<Muayene,Long>{

		
	@Query(" select m.oid as oidMuayene, m.oidRandevu as oidRandevu, kHst.adi as hastaAdi, kHst.soyadi as hastaSoyadi, m.hastaYorum as hastaYorum, m.doktorYildiz as doktorYildiz"
	          +" from t_muayene m, t_kullanici kHst" 
	          +" where kHst.oid = m.oidHasta and m.oidDoktor = :oidDoktor "
	          + " ORDER BY muayene_tarih DESC ")
		List<IDoktoraHastaYorumlariListeItem> doktoraHastaYorumlari(Long oidDoktor);
		
	@Query(value = 
			" 	select m.oid as oidMuayene, m.oid_hasta as oidHasta, r.randevu_tarih as randevuTarih,  "
			+ "	    kh.adi as hastaAdi, kh.soyadi as hastaSoyadi, coalesce(m.hasta_yorum,'-') as hastaYorum,  "
			+ "	    kh.cinsiyet as hastaCinsiyet, coalesce(doktor_yildiz,0) as yildiz "
			+ " from t_randevu r, t_kullanici kh, t_muayene m "
			+ " where m.oid_hasta = kh.oid and m.oid_randevu = r.oid and m.oid_doktor = :oidDoktor and m.doktor_yildiz is not null "
			+ " ORDER BY  r.randevu_tarih DESC, r.baslama_Saat DESC ", nativeQuery = true)
		List<IDoktorYildizBilgileriListeItem> doktorYildizBilgileriListe(Long oidDoktor);
		
		
	@Query(" select count(1) as kayitAdet"
	          +" from t_muayene " 
	          +" where oid_randevu = :oidRandevu and muayene_durum = " + MuayeneDurum.bekleniyor)
		byte beklenenMuayeneAdetGetir(Long oidRandevu);
		
	@Query(" select count(1) as kayitAdet"
	          +" from t_randevu " 
	          +" where oid = :oidRandevu "
	          + "  and randevu_durum = " + RandevuDurum.bosta+" "
	          + "   ")
		byte secilenRandevuGecerlimi(Long oidRandevu);
		
		
	/*@Query(value = " update t_randevu set randevu_durum = "+ RandevuDurum.sistemIptal+ " "
		     + " where oid IN ( select oid_randevu from t_muayene where oid_hasta = :oidHasta ) "
		     + "   and randevu_durum = "+RandevuDurum.bosta
		     + "   and TO_TIMESTAMP( CAST(randevu_tarih AS TEXT)||' '||CAST(bitis_saat AS TEXT), 'YYYY-MM-DD HH24:MI:SS') < now() ", nativeQuery = true)
	*/
	
	
	@Query(value = " select m.oid as oidMuayene, kd.oid as oidDoktor, r.randevu_tarih as randevuTarih, r.baslama_saat as randevuBaslamaSaat, r.bitis_saat as randevuBitisSaat, "
			+ "	    kd.adi as doktorAdi, kd.soyadi as doktorSoyadi, m.oid_iptal_eden as oidiptalEden,  "
			+ "	    kd.cinsiyet as doktorCinsiyet, m.muayene_durum as muayeneDurum, m.oid_hasta as oidHasta, "
			+ "	    ( SELECT DATE_PART('year', now()) - DATE_PART('year', kd.dogum_tarihi) ) as doktorYas, "
			+ "	    ( SELECT array_to_string(array_agg(DISTINCT kb.brans), ',') AS doktorBrans  "
			+ "	 	  FROM t_kullanici_brans kb  "
			+ "		  WHERE kb.oid_kullanici = kd.oid  "
			+ "	 	  GROUP BY kb.oid_kullanici ) AS doktorBrans  "
			+ " from t_randevu r, t_kullanici kd, t_muayene m "
			+ " where m.oid_doktor = kd.oid and m.oid_randevu = r.oid and m.oid_hasta = :oidHasta " 
			+ "  ORDER BY  r.randevu_tarih DESC, r.baslama_Saat ASC ", nativeQuery = true)
		List<IHastaMuayeneListeItem> hastaMuayeneListe(Long oidHasta);
	
	
	 @Query(value = " select m.oid as oidMuayene, r.oid as oidRandevu, kh.oid as oidHasta, r.randevu_tarih as randevuTarih, r.baslama_saat as randevuBaslamaSaat, r.bitis_saat as randevuBitisSaat, "
	 	 		+ "	   kh.adi as hastaAdi, kh.soyadi as hastaSoyadi, m.oid_iptal_eden as oidiptalEden, "
	 	 		+ "	   kh.cinsiyet as hastaCinsiyet, "
	 	 		+ "	   ( SELECT DATE_PART('year', now()) - DATE_PART('year', kh.dogum_tarihi) ) as hastaYas,"
	 	 		+ "		m.muayene_durum as muayeneDurum "
	 	 		+ " from t_randevu r, t_kullanici kh, t_muayene m "
	 	 		+ " where m.oid_hasta = kh.oid and m.oid_randevu = r.oid and m.oid_doktor = :oidDoktor " 
				+ "  ORDER BY  r.randevu_tarih DESC, r.baslama_Saat ASC ", nativeQuery = true)
			List<IDoktorMuayeneListeItem> doktorMuayeneListe(Long oidDoktor);

 	 @Query(value = " select m.oid as oidMuayene, m.hasta_giris_saat as hastaGirisSaat,  m.hasta_cikis_saat as hastaCikisSaat,  m.doktor_giris_saat as doktorGirisSaat,  m.doktor_cikis_saat as doktorCikisSaat, "
 	 		+ "				 m.doktor_acik_notu as doktorAcikNotu, m.doktor_ozel_notu as doktorOzelNotu, m.doktor_yildiz as doktorYildiz,"
 	 		+ "				 m.hasta_yorum as hastaYorum, m.kayit_durum as kayitDurum, m.muayene_durum as muayeneDurum, m.muayene_tarih as muayeneTarih, "
 	 		+ "				 m.oid_doktor as oidDoktor, m.oid_hasta as oidHasta, m.oid_iptal_eden as oidiptalEden  "
  	 		+ " from t_muayene m "
  	 		+ " where  m.oid_randevu = :oidRandevu and m.muayene_durum = "+ MuayeneDurum.bekleniyor    
 			+ "   ORDER BY m.muayene_tarih DESC  ", nativeQuery = true)
 		IDoktorMuayeneItem doktorMuayeneGetir(Long oidRandevu);

 	
 	 
 	@Query(value = 
			"   SELECT r.oid as oidRandevu, m.oid as oidMuayene, kd.oid as oidDoktor,  "
			+ "		 r.randevu_tarih as randevuTarih, r.baslama_saat as randevuBaslamaSaat, r.bitis_saat as randevuBitisSaat,  "
			+ "        kd.adi as doktorAdi, kd.soyadi as doktorSoyadi,  "
			+ "		kd.ili as doktorIli, kd.ulkesi as doktorUlkesi, "
			+ "	 coalesce(m.doktor_acik_notu,'') as doktorAcikNotu   "
			+ " FROM t_muayene m "
			+ " LEFT JOIN t_randevu r on m.oid_randevu = r.oid  "
			+ " LEFT JOIN t_kullanici kd on m.oid_doktor = kd.oid "
			+ " LEFT JOIN t_kullanici kh on m.oid_hasta = kh.oid "
			+ " WHERE m.doktor_ozel_notu is not null  "
			+ "   and m.oid_hasta = :oidHasta "
			+ " ORDER BY  r.randevu_tarih DESC, r.baslama_Saat ASC ", nativeQuery = true)
		List<IHastayaAcikDoktorGorusleriItem> hastayaAcikDoktorGorusleriListe(Long oidHasta);
 	
 	 
	@Query(value = 
			"   SELECT r.oid as oidRandevu, m.oid as oidMuayene, kd.oid as oidDoktor,  "
			+ "		 r.randevu_tarih as randevuTarih, r.baslama_saat as randevuBaslamaSaat, r.bitis_saat as randevuBitisSaat,  "
			+ "        kd.adi as doktorAdi, kd.soyadi as doktorSoyadi,  "
			+ "		kd.ili as doktorIli, kd.ulkesi as doktorUlkesi, "
			+ "        kh.adi as hastaAdi, kh.soyadi as hastaSoyadi,  "
			+ "		kh.ili as hastaIli, kh.ulkesi as hastaUlkesi, "
			+ "	 m.doktor_ozel_notu as doktorOzelNotu   "
			+ " FROM t_muayene m "
			+ " LEFT JOIN t_randevu r on m.oid_randevu = r.oid  "
			+ " LEFT JOIN t_kullanici kd on m.oid_doktor = kd.oid "
			+ " LEFT JOIN t_kullanici kh on m.oid_hasta = kh.oid "
			+ " WHERE m.doktor_ozel_notu is not null  "
			+ "   and m.oid_hasta = :oidHasta "
			+ "  ORDER BY  r.randevu_tarih DESC, r.baslama_Saat ASC ", nativeQuery = true)
		List<IDoktoraOzelDoktorGorusleriItem> doktoraOzelDoktorGorusleriListe(Long oidHasta);
 	
 	 
 	 
	@Transactional 
	@Modifying	
 	@Query(value = "update t_muayene set oid_iptal_eden = :oidIptalEden, muayene_durum = "+ MuayeneDurum.kullaniciIptal + " where oid = :oidMuayene", nativeQuery = true)
 	int muayeneIptalEt(Long oidMuayene, Long oidIptalEden) ;

	@Transactional 
	@Modifying	
 	@Query(value = "update t_muayene set oid_iptal_eden = :oidIptalEden, muayene_durum = "+ MuayeneDurum.kullaniciIptal + " where oid_randevu = :oidRandevu ", nativeQuery = true)
 	int doktorMmuayeneIptalEt(Long oidRandevu, Long oidIptalEden) ;

/* şimdilik gerek kalmadı, daha sonra değerlendirilecek 
	@Transactional 
	@Modifying(clearAutomatically = true)
	@Query(value = "call public.proc_muayeneSistemIptal()",nativeQuery = true)
	void muayeneSistemIptal() ;
*/
	@Modifying	
 	@Query(value = " update t_muayene set muayene_durum = "+ MuayeneDurum.sistemIptal + " "
 			     + " where oid_randevu IN ( select oid from t_randevu where TO_TIMESTAMP( CAST(randevu_tarih AS TEXT)||' '||CAST(baslama_saat AS TEXT), 'YYYY-MM-DD HH24:MI:SS') < now()  - interval '5 min' )"
 			     + "   and muayene_durum = "+MuayeneDurum.bekleniyor, nativeQuery = true)
 	void hastaMuayeneSistemIptal() ;
	
	@Modifying	
 	@Query(value = " update t_muayene set muayene_durum = "+ MuayeneDurum.sistemIptal + " "
			     + " where oid_randevu IN ( select oid from t_randevu where TO_TIMESTAMP( CAST(randevu_tarih AS TEXT)||' '||CAST(baslama_saat AS TEXT), 'YYYY-MM-DD HH24:MI:SS') < now() - interval '5 min' )"
			     + "   and muayene_durum = "+MuayeneDurum.bekleniyor, nativeQuery = true)
 	void doktorMuayeneSistemIptal() ;

	
	@Modifying	
 	@Query(value = " update t_randevu set randevu_durum = "+ RandevuDurum.sistemIptal+ " "
			     + " where randevu_durum = "+RandevuDurum.bosta
			     + "   and TO_TIMESTAMP( CAST(randevu_tarih AS TEXT)||' '||CAST(baslama_saat AS TEXT), 'YYYY-MM-DD HH24:MI:SS') < now() - interval '5 min' ", nativeQuery = true)
 	void hastaRandevuSistemIptal() ;
	
	@Modifying	
 	@Query(value = "update t_muayene set hasta_cikis_saat = CURRENT_TIME(0), hasta_yorum = :hastaYorum, doktor_yildiz = :verilenYildiz, muayene_durum = "+ MuayeneDurum.tamamlandi+ " where oid = :oidMuayene ", nativeQuery = true)
 	void hastaMuayeneKapat(Long oidMuayene, String hastaYorum, byte verilenYildiz) ;

	@Modifying	
 	@Query(value = "update t_muayene set doktor_cikis_saat = CURRENT_TIME(0), doktor_ozel_notu = :doktorOzelNotu, doktor_acik_notu = :doktorAcikNotu, muayene_durum = "+ MuayeneDurum.tamamlandi+ " where oid = :oidMuayene ", nativeQuery = true)
 	void doktorMuayeneKapat(Long oidMuayene, String doktorOzelNotu, String doktorAcikNotu ) ;

	@Modifying	
 	@Query(value = "update t_muayene set hasta_giris_saat = CURRENT_TIME(0) where oid = :oidMuayene ", nativeQuery = true)
 	void hastaMuayeneGirisSaatGuncelle(Long oidMuayene) ;

	@Modifying	
 	@Query(value = "update t_muayene set doktor_giris_saat = CURRENT_TIME(0) where oid = :oidMuayene ", nativeQuery = true)
 	void doktorMuayeneGirisSaatGuncelle(Long oidMuayene) ;

}


