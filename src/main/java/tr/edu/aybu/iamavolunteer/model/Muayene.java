package tr.edu.aybu.iamavolunteer.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Data;

/*
 * @author: bh 
 * @date: 15.08.2022
 * @time: 20:23
 * 
 * */
@Data
@Entity(name="t_muayene")
@Table(name="t_muayene" )

public class Muayene {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long oid;
	
	@Column(name="kayit_durum",  nullable = false)
	private byte kayitDurum;
	
	@Column(name="oid_randevu",  nullable = false)
	private Long oidRandevu;
	
	@Column(name="oid_doktor",  nullable = false)
	private Long oidDoktor;
	
	@Column(name="oid_hasta",  nullable = false)
	private Long oidHasta;
		
	@Column(name="muayene_tarih",  nullable = false)
	private LocalDate muayeneTarih;
	
	@Column(name="doktor_giris_saat",  nullable = true)
	private LocalTime doktorGirisSaat;
	
	@Column(name="doktor_cikis_saat",  nullable = true)
	private LocalTime doktorCikisSaat;
	
	@Column(name="hasta_giris_saat",  nullable = true)
	private LocalTime hastaGirisSaat;
	
	@Column(name="hasta_cikis_saat",  nullable = true)
	private LocalTime hastaCikisSaat;
		
	@Column(name="hasta_yorum",  nullable = true, length = 500)
	private String hastaYorum ;
	
	@Column(name="doktor_yildiz",  nullable = true)
	private int doktorYildiz ;
	
	@Column(name="doktor_ozel_notu",  nullable = true, length = 500)
	private String doktorOzelNotu ;
	
	@Column(name="doktor_acik_notu",  nullable = true, length = 500)
	private String doktorAcikNotu ;
	
	@Column(name="kayit_zaman",  nullable = false)
	private LocalDateTime kayitZaman;

	@Column(name="muayene_durum",  nullable = false)
	private byte muayeneDurum;

	@Column(name="oid_iptal_eden",  nullable = true)
	private Long oidiptalEden;
	
	
}
