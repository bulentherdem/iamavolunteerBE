package tr.edu.aybu.iamavolunteer.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tr.edu.aybu.iamavolunteer.service.IKullaniciService;




/*
 * @author: bh 
 * @date: 02.07.2022
 * @time: 21:10
 * 
 * */

@RestController
@RequestMapping(value="/api/internal",
				produces = "text/plain;charset=UTF-8") //prepath
public class InternalApiController {
	
	@Autowired
	private IKullaniciService userService;

		
	
	@PutMapping("make-admin/{username}") //api/internal/make-admin/{username}
	public ResponseEntity<?> makeAdmin(@PathVariable String username ){
		
		userService.makeAdmin(username);
		
		return new ResponseEntity<>(HttpStatus.OK);
		
	}
	
	
}
