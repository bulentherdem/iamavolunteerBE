package tr.edu.aybu.iamavolunteer.model;

import java.sql.Date;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import org.springframework.data.annotation.Transient;

import lombok.Data;
import tr.edu.aybu.iamavolunteer.security.Role;

/*
 * @author: bh 
 * @date: 27.07.2022
 * @time: 00:12
 * 
 * */
@Data
@Entity(name="t_kullanici")
@Table(name="t_kullanici")
public class Kullanici {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long oid;
	
	@Column(name="kayit_durum",  nullable = false)
	private byte kayitDurum;

	@Column(name="kullanici_durum",  nullable = false)
	private byte kullaniciDurum;
	
	@Column(name="kullanici_tur",  nullable = false)
	private byte kullaniciTur;
	
	@Column(name="username", nullable = false , length = 100, unique = true )
	private String username;

	@Column(name="password", nullable = false, length = 100)
	private String password;
					
	@Column(name="adi", nullable = false, length = 30)
	private String adi;
	
	@Column(name="soyadi",  nullable = false, length = 30)
	private String soyadi;

	@Column(name="dogum_tarihi",  nullable = false)
	private Date dogumTarihi;
	
	@Column(name="cinsiyet",  nullable = false)
	private byte cinsiyet;
	
	@Column(name="ilce",  nullable = true)
	private short ilce;
	
	@Column(name="ili",  nullable = false)
	private short ili;

	@Column(name="ulkesi",  nullable = false)
	private short ulkesi;
		
	@Column(name="linkedin", nullable = true, length = 300)
	private String linkedin;
			
	@Column(name="eposta", nullable = false , length = 100, unique = true)
	private String eposta;
	
	@Column(name="web", nullable = true , length = 300)
	private String web;
	
	@Column(name="tel", nullable = true , length = 50)
	private String tel;
		
	@Column(name="kan_grubu", nullable = true , length = 10)
	private byte kanGrubu;
		
	@Column(name="calisma_yeri", nullable = true , length = 200)
	private String calismaYeri;
		
	@Column(name="mezuniyet_bilgisi", nullable = true , length = 200)
	private String mezuniyetBilgisi;
		
	@Column(name="kronik_rahatsizliklar", nullable = true , length = 500)
	private String kronikRahatsizliklar;
	
	@Column(name="doktor_tescil_no", nullable = true , length = 50)
	private String doktorTescilNo;
	
	@Column(name="oidFoto", nullable = true , length = 50)
	private Long oidFoto;
	
	@Column(name="sifremi_unuttum_kod", nullable = true , length = 4)
	private String sifremiUnuttumKod;
	
			
	@Column(name="kayit_zaman",  nullable = false)
	private LocalDateTime kayitZaman;
	
	@Enumerated(EnumType.STRING)
	@Column(name="role",  nullable = false)
	private Role role;
	
	@Transient
	private String token;	
	
	@Column(name="dil_kodu",  nullable = true)
	private String dilKodu;	
	
	
	
}
