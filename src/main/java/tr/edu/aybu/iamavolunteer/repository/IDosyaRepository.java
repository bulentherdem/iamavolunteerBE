package tr.edu.aybu.iamavolunteer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import tr.edu.aybu.iamavolunteer.config.Consts;
import tr.edu.aybu.iamavolunteer.model.Dosya;



/*
 * @author: bh 
 * @date: 26.02.2023
 * @time: 12:59
 * 
 * */
@Repository
public interface IDosyaRepository extends JpaRepository<Dosya,Long>{

	@Query(value="  "
	+ " select dosya_adi as dosyaAdi "
	+ "	from t_dosya"
	+ " where oid_yukleyen_kullanici = :oidKullanici "
	+ "   ", nativeQuery = true)
	String profilDosyaAdiGetir(@Param("oidKullanici") Long oidKullanici);

	@Modifying	
	@Query("delete from t_dosya where oid_yukleyen_kullanici = :oidKullanici ")
	void kullaniciDosyaSil(@Param("oidKullanici") Long oidKullanici ) ;
	
	 
}
