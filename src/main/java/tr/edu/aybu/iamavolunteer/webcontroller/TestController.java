package tr.edu.aybu.iamavolunteer.webcontroller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/*
 * @author: bh 
 * @date: 30.06.2022
 * @time: 00:44
 * 
 * */

@Controller
public class TestController {
	
	/* örnek controller
	@GetMapping("/greeting")
	public String greeting(@RequestParam(name="name", required=false, defaultValue="World") String name, Model model) {
		model.addAttribute("name", name);
		return "greeting";
	}	
	*/
	
	
	@GetMapping("/index")
	public String index() {
	    
		return "index";
	}

	
}
