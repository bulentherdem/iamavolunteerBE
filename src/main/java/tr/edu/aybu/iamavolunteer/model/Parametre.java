package tr.edu.aybu.iamavolunteer.model;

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
@Entity(name="t_parametre")
@Table(name="t_parametre")
public class Parametre {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long oid;
	
	@Column(name="parametre_adi",  nullable = false, unique = true, length = 30)
	private String parametreAdi;

	@Column(name="parametre_deger",  nullable = false, unique = true, length = 150)
	private Long parametreDeger;
	
}
