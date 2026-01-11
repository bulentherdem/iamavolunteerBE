package tr.edu.aybu.iamavolunteer.model;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Data;

/*
 * @author: bh 
 * @date: 27.07.2022
 * @time: 00:12
 * 
 * */
@Data
@Entity(name="t_dosya")
@Table(name="t_dosya")
public class Dosya {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long oid;
	

	@Column(name="kayit_durum",  nullable = false)
	private byte kayitDurum;

	@Column(name="oid_yukleyen_kullanici",  nullable = false)
	private Long oidYukleyenKullanici;

	@Column(name="dosya_adi",  nullable = false)
	private String dosyaAdi;

	@Column(name="dosya_buyukluk",  nullable = false)
	private Long dosyaBuyukluk;

	@Column(name="dosya_turu",  nullable = false)
	private String dosyaTuru;
			
	@Column(name="kayit_zaman",  nullable = false)
	private LocalDateTime kayitZaman;
	
}
