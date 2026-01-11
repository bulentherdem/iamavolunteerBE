package tr.edu.aybu.iamavolunteer.repository;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import tr.edu.aybu.iamavolunteer.config.Consts;
import tr.edu.aybu.iamavolunteer.model.Kullanici;
import tr.edu.aybu.iamavolunteer.security.Role;



/*
 * @author: bh 
 * @date: 27.07.2022
 * @time: 23:08
 * 
 * */

public interface IKullaniciRepository extends JpaRepository<Kullanici,Long>{

	Optional<Kullanici> findByUsername(String username);

	Optional<Kullanici> findByEposta(String eposta);


	Kullanici findByOid(Long id);
	
	
	@Modifying	
	@Query("update t_kullanici set role = :role where username = :username ")
	void updateUserRole(@Param("username") String username, @Param("role") Role role ) ;

	
	@Modifying	
	@Query("update t_kullanici set oidFoto = :oidFoto where oid = :oidKullanici ")
	void kullaniciFotoOidGuncelle(@Param("oidFoto") Long oidFoto, @Param("oidKullanici") Long oidKullanici ) ;

	
	@Modifying	
	@Query("update t_kullanici set kullanici_durum = "+Consts.KullaniciDurum.aktif+" where oid = :oidKullanici ")
	void kullaniciaktifEt(@Param("oidKullanici") Long oidKullanici ) ;
	
	

	

	
}
