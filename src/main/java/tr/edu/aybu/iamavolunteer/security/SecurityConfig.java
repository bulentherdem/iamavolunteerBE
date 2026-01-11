package tr.edu.aybu.iamavolunteer.security;

import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.BeanIds;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import tr.edu.aybu.iamavolunteer.security.JWT.JwtAuthorizationFilter;

/*
 * @author: B.H. 
 * @date: 26.06.2022
 * @time: 21:40
 * 
 * */

@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter
{
    @Value("${authentication.internal-api-key}")
    private String internalApiKey;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception
    {
        auth.userDetailsService(userDetailsService)
                .passwordEncoder(passwordEncoder());
    }

    @Override
    @Bean(BeanIds.AUTHENTICATION_MANAGER)
    public AuthenticationManager authenticationManagerBean() throws Exception
    {
        return super.authenticationManagerBean();
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception
    {
        // Enable CORS and disable CSRF
        http = http.cors().and().csrf().disable();

        // Set session management to stateless
        http = http
            .sessionManagement()
            .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and();        
        
        // Set unauthorized requests exception handler
        http = http
            .exceptionHandling()
            .authenticationEntryPoint(
                (request, response, ex) -> {
                    response.sendError(
                        HttpServletResponse.SC_UNAUTHORIZED,
                        ex.getMessage()
                    );
                }
            )
            .and();
        
        http.authorizeRequests()
        .antMatchers("/api/authentication/**").permitAll()
        .antMatchers("/api/internal/**").hasRole(Role.SYSTEM_MANAGER.name())

        //.antMatchers("/api/kullanici/profilGetirOid").permitAll() //kullanılmıyor
        .antMatchers("/api/kullanici/sifreGuncelle").authenticated()
        .antMatchers("/api/kullanici/sifremiUnuttumSifreGuncelle").permitAll()
        .antMatchers("/api/kullanici/sifremiUnuttumEpostaKodGonder").permitAll()
        .antMatchers("/api/kullanici/sifremiUnuttumKodKontrol").permitAll()
        .antMatchers("/api/kullanici/kullaniciBilgileriKaydet").authenticated()
        .antMatchers("/api/kullanici/kullaniciBilgileriGuncelle").authenticated()
        .antMatchers("/api/kullanici/kullaniciBilgileriGetir").permitAll()
        .antMatchers("/api/kullanici/bransEkle").authenticated()
        .antMatchers("/api/kullanici/bransSil").authenticated()
        .antMatchers("/api/kullanici/kullaniciBransListe").permitAll()
        .antMatchers("/api/kullanici/kullaniciBransListeStr").permitAll()
        
        
        
        .antMatchers("/api/muayene/muayeneKaydet").authenticated()
        .antMatchers("/api/muayene/hastaMuayeneListe").permitAll()
        .antMatchers("/api/muayene/doktorMuayeneListe").permitAll()
        .antMatchers("/api/muayene/muayeneIptalEt").authenticated()
        .antMatchers("/api/muayene/hastayaAcikDoktorGorusleriListe").permitAll()
        .antMatchers("/api/muayene/doktoraOzelDoktorGorusleriListe").permitAll()
        .antMatchers("/api/muayene/doktorYildizBilgileriListe").permitAll()
        .antMatchers("/api/muayene/doktorMuayeneKapat").authenticated()
        .antMatchers("/api/muayene/hastaMuayeneKapat").authenticated()
        .antMatchers("/api/muayene/hastaMuayeneGirisSaatGuncelle").authenticated()
        .antMatchers("/api/muayene/doktorMuayeneGirisSaatGuncelle").authenticated()
        
        
        .antMatchers("/api/mobil/favoriDoktorDetayListe").permitAll()
        .antMatchers("/api/mobil/doktorPerformansPuanGetir").permitAll()
        .antMatchers("/api/mobil/zegocloudBilgileriGetir").permitAll()

        .antMatchers("/kullaniciHesapAktivasyon").permitAll()
        .antMatchers("/profilResimGetir").permitAll()

        .antMatchers("/dosyaKaydet").authenticated()
        .antMatchers("/dosyaGetir").permitAll()
        //.antMatchers("/apkGetir/*").permitAll()
        .antMatchers("/apkGetir").permitAll()
        .antMatchers("/nasilCalisirPdfGetir/*").permitAll()
        
        
        
        .antMatchers("/api/prm/parametreListe").permitAll()
        .antMatchers("/api/prm/frontendDegerGetir").permitAll()
        .antMatchers("/api/prm/frontendEkranEtiketListe").permitAll()

        .antMatchers("/api/randevu/randevuKaydet").authenticated()
        .antMatchers("/api/randevu/randevularimListe").authenticated()
        .antMatchers("/api/randevu/doktorRandevuListe").permitAll()
        .antMatchers("/api/randevu/randevuAramaListe").permitAll()
        .antMatchers("/api/randevu/randevuIptalEt").authenticated()
        .antMatchers("/api/randevu/randevuSil").authenticated()
        
        
        
        .antMatchers("/api/mobil/**").permitAll()
        .antMatchers("/api/prm/**").permitAll()   // bu satır eklendiğinde token sormuyor
        .antMatchers("/api/randevu/**").authenticated()
        
        
        //.antMatchers(HttpMethod.POST, "/api/kullanici").permitAll()
        //.antMatchers(HttpMethod.DELETE, "/api/kullanici").permitAll()
         // .antMatchers(HttpMethod.GET, "/api/book").permitAll()
         // .antMatchers("/api/book/**").hasRole(Role.ADMIN.name())
         // .antMatchers("/api/internal/**").hasRole(Role.SYSTEM_MANAGER.name())
         .anyRequest()
         .authenticated();
        

        //jwt filter
        //internal > jwt > authentication
        http.addFilterBefore(jwtAuthorizationFilter(), UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(internalApiAuthenticationFilter(), JwtAuthorizationFilter.class);
    }

    @Bean
    public InternalApiAuthenticationFilter internalApiAuthenticationFilter()
    {
        return new InternalApiAuthenticationFilter(internalApiKey);
    }

    @Bean
    public JwtAuthorizationFilter jwtAuthorizationFilter()
    {
        return new JwtAuthorizationFilter();
    }

    @Bean
    public PasswordEncoder passwordEncoder()
    {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public WebMvcConfigurer corsConfigurer()
    {
        return new WebMvcConfigurer()
        {
            @Override
            public void addCorsMappings(CorsRegistry registry)
            {
                registry.addMapping("/**")
                        .allowedOrigins("*")
                        .allowedMethods("*");
            }
        };
    }
  
    /*
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
      return http
        .requiresChannel(channel -> 
            channel.anyRequest().requiresSecure())
        .authorizeRequests(authorize ->
            authorize.anyRequest().permitAll())
        .build();
      }
    */
    
}