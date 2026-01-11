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
@Entity(name="t_kullanici_brans")
@Table(name="t_kullanici_brans")
public class KullaniciBrans {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long oid;
	
	@Column(name="kayit_durum",  nullable = false)
	private byte kayitDurum;
	
	@Column(name="oid_kullanici", nullable = false, length = 100)
	private Long oidKullanici;
		
	@Column(name="brans", nullable = false, length = 100)
	private short brans;
		
	@Column(name="kayit_zaman",  nullable = false)
	private LocalDateTime kayitZaman;
	
}
