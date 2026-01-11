package tr.edu.aybu.iamavolunteer;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;

import tr.edu.aybu.iamavolunteer.controller.KullaniciController;
import tr.edu.aybu.iamavolunteer.model.Kullanici;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class IamavolunteerApplicationTests {

    @Autowired
    private KullaniciController controller;
    
    
    @Autowired
    TestRestTemplate testRestTemplate;
    
	@Test
	void contextLoads() {
		 assertThat(controller).isNotNull();
	}
    
    public void profilGetirOidTest() {
    	
        ResponseEntity<Kullanici> response = testRestTemplate.getForEntity("/api/kullanici/profilGetirOid", Kullanici.class);

        System.out.println(response);
        
    }
    
    
    
    		
    
    
		
	
}
