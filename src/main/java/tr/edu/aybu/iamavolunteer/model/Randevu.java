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
@Entity(name="t_randevu")
@Table(name="t_randevu")
public class Randevu {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long oid;
	
	@Column(name="kayit_durum",  nullable = false)
	private byte kayitDurum;
	
	@Column(name="randevu_durum",  nullable = false)
	private byte randevuDurum;
	
	@Column(name="oid_randevu_veren",  nullable = false)
	private Long oidRandevuVeren;
			
	@Column(name="randevu_tarih",  nullable = false)
	private LocalDate randevuTarih;
	
	@Column(name="baslama_saat",  nullable = false)
	private LocalTime baslamaSaat;
	
	@Column(name="bitis_saat",  nullable = false)
	private LocalTime bitisSaat;
	
	@Column(name="kayit_zaman",  nullable = false)
	private LocalDateTime kayitZaman;
			
	
	
}
