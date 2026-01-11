package tr.edu.aybu.iamavolunteer.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import tr.edu.aybu.iamavolunteer.config.Consts.KayitDurum;
import tr.edu.aybu.iamavolunteer.config.Consts.RandevuDurum;
import tr.edu.aybu.iamavolunteer.model.KullaniciBrans;
import tr.edu.aybu.iamavolunteer.repository.querylist.IKullaniciBransListeItem;



/*
 * @author: bh 
 * @date: 23.09.2022
 * @time: 17:39
 * 
 * */

public interface IKullaniciBransRepository extends JpaRepository<KullaniciBrans,Long>{


	@Query(value ="  select count(1) as bransAdet  "
			  +" from t_kullanici_brans kb " 
			  +" where kb.oid_kullanici = :oidKullanici and kb.brans = :bransKod and kb.kayit_durum = "+ KayitDurum.aktif, nativeQuery = true)
	int kullaniciBransVarmi(Long oidKullanici, short bransKod) ;

	@Query(value ="  select count(1) as bransAdet  "
			  +" from t_kullanici_brans kb " 
			  +" where kb.oid_kullanici = :oidKullanici and kb.kayit_durum = "+ KayitDurum.aktif, nativeQuery = true)
	int kullaniciBransAdet(Long oidKullanici) ;


	@Query(value =" select count(1) as randevuAdet  "
		 + " from  t_kullanici_brans kb, t_randevu r "
	 	 + " where r.oid_randevu_veren = kb.oid_kullanici "
		+ "   and kb.oid = :oidBrans"
		+ "   and kb.kayit_durum = " + KayitDurum.aktif
	 	+ "   and r.randevu_durum = " + RandevuDurum.bosta, nativeQuery = true)
	int acikRandevuVarmi(Long oidBrans) ;

	@Query(value =" select kb.oid as oidBrans, kb.brans as bransKod "
				+ " from t_kullanici_brans kb  "
				+ " where kb.kayit_durum = " + KayitDurum.aktif
				+ "   and kb.oid_kullanici = :oidKullanici ", nativeQuery = true)
	List<IKullaniciBransListeItem> kullaniciBransListe(Long oidKullanici) ;


}
