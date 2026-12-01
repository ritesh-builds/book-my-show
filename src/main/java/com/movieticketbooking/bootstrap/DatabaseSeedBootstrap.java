package com.movieticketbooking.bootstrap;

import com.movieticketbooking.model.Cinema;
import com.movieticketbooking.model.City;
import com.movieticketbooking.model.Show;
import com.movieticketbooking.model.User;
import com.movieticketbooking.repository.impl.InMemorySeedStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Initializes the repository data store before serving traffic.
 */
@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class DatabaseSeedBootstrap implements CommandLineRunner {

    private final InMemorySeedStore store;

    @Override
    public void run(String... args) {
        seedCities(store.getCities());
        seedCinemas(store.getCinemas());
        seedShows(store.getShows());
        seedUsers(store.getUsersByEmail());

        log.info("[Bootstrap:DB] Seeded {} Indian Cities, {} Multiplexes, {} Distinct Shows",
                store.getCities().size(), store.getCinemas().size(), store.getShows().size());
    }

    private void seedCities(List<City> cities) {
        cities.add(City.builder().id("c_hr_karnal").name("Karnal").state("Haryana").lat(29.6857).lng(76.9905).build());
        cities.add(City.builder().id("c_hr_gurugram").name("Gurugram").state("Haryana").lat(28.4595).lng(77.0266).build());
        cities.add(City.builder().id("c_hr_faridabad").name("Faridabad").state("Haryana").lat(28.4089).lng(77.3178).build());
        cities.add(City.builder().id("c_hr_panipat").name("Panipat").state("Haryana").lat(29.3909).lng(76.9635).build());
        cities.add(City.builder().id("c_hr_ambala").name("Ambala").state("Haryana").lat(30.3782).lng(76.7767).build());
        cities.add(City.builder().id("c_hr_rohtak").name("Rohtak").state("Haryana").lat(28.8955).lng(76.6066).build());
        cities.add(City.builder().id("c_hr_hisar").name("Hisar").state("Haryana").lat(29.1492).lng(75.7217).build());
        cities.add(City.builder().id("c_hr_sonipat").name("Sonipat").state("Haryana").lat(28.9931).lng(77.0151).build());
        cities.add(City.builder().id("c_hr_panchkula").name("Panchkula").state("Haryana").lat(30.6942).lng(76.8606).build());
        cities.add(City.builder().id("c_hr_kurukshetra").name("Kurukshetra").state("Haryana").lat(29.9695).lng(76.8783).build());
        cities.add(City.builder().id("c_hr_yamunanagar").name("Yamunanagar").state("Haryana").lat(30.1290).lng(77.2674).build());
        cities.add(City.builder().id("c1").name("Mumbai").state("Maharashtra").lat(19.0760).lng(72.8777).build());
        cities.add(City.builder().id("c2").name("Delhi NCR").state("Delhi").lat(28.6139).lng(77.2090).build());
        cities.add(City.builder().id("c3").name("Bengaluru").state("Karnataka").lat(12.9716).lng(77.5946).build());
        cities.add(City.builder().id("c4").name("Pune").state("Maharashtra").lat(18.5204).lng(73.8567).build());
        cities.add(City.builder().id("c5").name("Chennai").state("Tamil Nadu").lat(13.0827).lng(80.2707).build());
        cities.add(City.builder().id("c6").name("Hyderabad").state("Telangana").lat(17.3850).lng(78.4867).build());
        cities.add(City.builder().id("c7").name("Kolkata").state("West Bengal").lat(22.5726).lng(88.3639).build());
        cities.add(City.builder().id("c8").name("Ahmedabad").state("Gujarat").lat(23.0225).lng(72.5714).build());
        cities.add(City.builder().id("c_ut_ch").name("Chandigarh").state("Chandigarh").lat(30.7333).lng(76.7794).build());
        cities.add(City.builder().id("c_cap_rj").name("Jaipur").state("Rajasthan").lat(26.9124).lng(75.7873).build());
        cities.add(City.builder().id("c_cap_up").name("Lucknow").state("Uttar Pradesh").lat(26.8467).lng(80.9462).build());
        cities.add(City.builder().id("c_cap_br").name("Patna").state("Bihar").lat(25.5941).lng(85.1376).build());
        cities.add(City.builder().id("c_cap_mp").name("Bhopal").state("Madhya Pradesh").lat(23.2599).lng(77.4126).build());
        cities.add(City.builder().id("c_koc").name("Kochi").state("Kerala").lat(9.9312).lng(76.2673).build());
    }

    private void seedCinemas(List<Cinema> cinemas) {
        cinemas.add(Cinema.builder().id("cn_knl_1").name("MovieMax Kessel Mall").cityId("c_hr_karnal").address("Sector 12, Karnal").totalScreens(4).build());
        cinemas.add(Cinema.builder().id("cn_knl_2").name("Superplex Cinemas").cityId("c_hr_karnal").address("Mall Road, Karnal").totalScreens(3).build());
        cinemas.add(Cinema.builder().id("cn_ggn_1").name("PVR Ambience Mall").cityId("c_hr_gurugram").address("NH-8, Gurugram").totalScreens(11).build());
        cinemas.add(Cinema.builder().id("cn_ggn_2").name("Cinepolis DLF Mega Mall").cityId("c_hr_gurugram").address("Golf Course Road, Gurugram").totalScreens(7).build());
        cinemas.add(Cinema.builder().id("cn_fbd_1").name("INOX Crown Interiorz").cityId("c_hr_faridabad").address("Sector 35, Faridabad").totalScreens(5).build());
        cinemas.add(Cinema.builder().id("cn_chd_1").name("PVR Elante Mall").cityId("c_ut_ch").address("Phase 1, Chandigarh").totalScreens(8).build());
        cinemas.add(Cinema.builder().id("cn1").name("PVR Juhu").cityId("c1").address("Juhu, Mumbai").totalScreens(8).build());
        cinemas.add(Cinema.builder().id("cn2").name("INOX Nariman Point").cityId("c1").address("Nariman Point, Mumbai").totalScreens(6).build());
        cinemas.add(Cinema.builder().id("cn3").name("PVR Select Citywalk").cityId("c2").address("Saket, Delhi").totalScreens(10).build());
        cinemas.add(Cinema.builder().id("cn4").name("Cinepolis Ambience Mall").cityId("c2").address("Vasant Kunj, Delhi").totalScreens(7).build());
        cinemas.add(Cinema.builder().id("cn5").name("PVR Orion Mall").cityId("c3").address("Rajajinagar, Bengaluru").totalScreens(9).build());
        cinemas.add(Cinema.builder().id("cn6").name("INOX Garuda Mall").cityId("c3").address("Magrath Road, Bengaluru").totalScreens(5).build());
        cinemas.add(Cinema.builder().id("cn7").name("PVR Seasons Mall").cityId("c4").address("Magarpatta, Pune").totalScreens(7).build());
        cinemas.add(Cinema.builder().id("cn8").name("Cinepolis Westend Mall").cityId("c4").address("Aundh, Pune").totalScreens(5).build());
        cinemas.add(Cinema.builder().id("cn9").name("Sathyam Cinemas").cityId("c5").address("Royapettah, Chennai").totalScreens(10).build());
        cinemas.add(Cinema.builder().id("cn10").name("PVR VR Mall").cityId("c5").address("Anna Nagar, Chennai").totalScreens(6).build());
        cinemas.add(Cinema.builder().id("cn11").name("Prasads IMAX").cityId("c6").address("Necklace Road, Hyderabad").totalScreens(7).build());
        cinemas.add(Cinema.builder().id("cn12").name("PVR Inorbit Mall").cityId("c6").address("HITEC City, Hyderabad").totalScreens(8).build());
        cinemas.add(Cinema.builder().id("cn13").name("INOX Quest Mall").cityId("c7").address("Park Circus, Kolkata").totalScreens(6).build());
        cinemas.add(Cinema.builder().id("cn14").name("PVR Mani Square").cityId("c7").address("EM Bypass, Kolkata").totalScreens(7).build());
        cinemas.add(Cinema.builder().id("cn15").name("PVR Acropolis Mall").cityId("c8").address("Thaltej, Ahmedabad").totalScreens(6).build());
        cinemas.add(Cinema.builder().id("cn_koc_1").name("PVR Lulu Mall").cityId("c_koc").address("Edappally, Kochi").totalScreens(9).build());
    }

    private void seedShows(List<Show> shows) {
        shows.add(Show.builder().id("s_knl_1").movie("Kalki 2898 AD").cinemaId("cn_knl_1").screenNo(1).startTime("11:00").endTime("14:15").date("2024-12-20").language("Hindi").format("3D").price(320).availableSeats(150).totalSeats(180).isActive(true).isHot(true).build());
        shows.add(Show.builder().id("s_knl_2").movie("Pushpa 2").cinemaId("cn_knl_1").screenNo(2).startTime("15:30").endTime("18:30").date("2024-12-20").language("Hindi").format("2D").price(260).availableSeats(140).totalSeats(160).isActive(true).isHot(true).build());
        shows.add(Show.builder().id("s_knl_3").movie("Animal").cinemaId("cn_knl_1").screenNo(3).startTime("19:45").endTime("23:15").date("2024-12-20").language("Hindi").format("2D").price(280).availableSeats(160).totalSeats(180).isActive(true).isHot(true).build());
        shows.add(Show.builder().id("s_knl_4").movie("Dunki").cinemaId("cn_knl_2").screenNo(1).startTime("13:15").endTime("16:15").date("2024-12-20").language("Hindi").format("2D").price(240).availableSeats(120).totalSeats(140).isActive(true).isHot(true).build());
        shows.add(Show.builder().id("s_knl_5").movie("Salaar").cinemaId("cn_knl_2").screenNo(2).startTime("18:00").endTime("21:00").date("2024-12-20").language("Hindi").format("2D").price(250).availableSeats(130).totalSeats(150).isActive(true).isHot(true).build());
        shows.add(Show.builder().id("s_knl_6").movie("Stree 2").cinemaId("cn_knl_1").screenNo(4).startTime("21:15").endTime("23:45").date("2024-12-20").language("Hindi").format("2D").price(290).availableSeats(170).totalSeats(180).isActive(true).isHot(true).build());
        shows.add(Show.builder().id("s_knl_7").movie("Shaitaan").cinemaId("cn_knl_2").screenNo(3).startTime("21:00").endTime("23:15").date("2024-12-20").language("Hindi").format("2D").price(260).availableSeats(110).totalSeats(140).isActive(true).isHot(true).build());
        shows.add(Show.builder().id("s_knl_8").movie("Carry on Jatta 3").cinemaId("cn_knl_1").screenNo(1).startTime("17:30").endTime("20:00").date("2024-12-20").language("Punjabi").format("2D").price(250).availableSeats(140).totalSeats(160).isActive(true).isHot(true).build());
        shows.add(Show.builder().id("s1").movie("Oppenheimer").cinemaId("cn1").screenNo(2).startTime("17:00").endTime("20:00").date("2024-12-20").language("English").format("IMAX").price(550).availableSeats(190).totalSeats(220).isActive(true).isHot(true).build());
        shows.add(Show.builder().id("s2").movie("Dune: Part Two").cinemaId("cn5").screenNo(1).startTime("14:30").endTime("17:15").date("2024-12-20").language("English").format("IMAX").price(500).availableSeats(210).totalSeats(240).isActive(true).isHot(true).build());
        shows.add(Show.builder().id("s3").movie("Deadpool & Wolverine").cinemaId("cn_ggn_2").screenNo(1).startTime("18:15").endTime("20:30").date("2024-12-20").language("English").format("3D IMAX").price(520).availableSeats(160).totalSeats(180).isActive(true).isHot(true).build());
        shows.add(Show.builder().id("s4").movie("Jawan").cinemaId("cn2").screenNo(3).startTime("20:15").endTime("23:15").date("2024-12-20").language("Hindi").format("2D").price(340).availableSeats(180).totalSeats(200).isActive(true).isHot(true).build());
        shows.add(Show.builder().id("s5").movie("Interstellar").cinemaId("cn1").screenNo(1).startTime("21:30").endTime("00:30").date("2024-12-20").language("English").format("IMAX").price(650).availableSeats(180).totalSeats(200).isActive(true).isHot(true).build());
        shows.add(Show.builder().id("s6").movie("Fighter").cinemaId("cn_fbd_1").screenNo(3).startTime("19:00").endTime("21:45").date("2024-12-20").language("Hindi").format("3D").price(320).availableSeats(140).totalSeats(160).isActive(true).isHot(true).build());
        shows.add(Show.builder().id("s7").movie("Manjummel Boys").cinemaId("cn_koc_1").screenNo(1).startTime("11:15").endTime("13:45").date("2024-12-20").language("Malayalam").format("2D").price(220).availableSeats(190).totalSeats(200).isActive(true).isHot(true).build());
        shows.add(Show.builder().id("s8").movie("Kantara").cinemaId("cn5").screenNo(3).startTime("17:45").endTime("20:15").date("2024-12-20").language("Kannada").format("2D").price(300).availableSeats(160).totalSeats(180).isActive(true).isHot(true).build());
        shows.add(Show.builder().id("s9").movie("K.G.F: Chapter 2").cinemaId("cn6").screenNo(2).startTime("19:30").endTime("22:30").date("2024-12-20").language("Kannada").format("IMAX").price(450).availableSeats(220).totalSeats(250).isActive(true).isHot(true).build());
        shows.add(Show.builder().id("s10").movie("Aavesham").cinemaId("cn_koc_1").screenNo(2).startTime("15:00").endTime("17:30").date("2024-12-20").language("Malayalam").format("2D").price(240).availableSeats(150).totalSeats(180).isActive(true).isHot(true).build());
        shows.add(Show.builder().id("s11").movie("Leo").cinemaId("cn9").screenNo(2).startTime("18:45").endTime("21:45").date("2024-12-20").language("Tamil").format("IMAX").price(420).availableSeats(260).totalSeats(300).isActive(true).isHot(true).build());
        shows.add(Show.builder().id("s12").movie("Bramayugam").cinemaId("cn_koc_1").screenNo(3).startTime("20:30").endTime("22:45").date("2024-12-20").language("Malayalam").format("2D").price(200).availableSeats(130).totalSeats(160).isActive(true).isHot(true).build());
        shows.add(Show.builder().id("s13").movie("Vettaiyan").cinemaId("cn9").screenNo(1).startTime("10:30").endTime("13:30").date("2024-12-20").language("Tamil").format("2D").price(220).availableSeats(250).totalSeats(300).isActive(true).isHot(true).build());
        shows.add(Show.builder().id("s14").movie("Warning 2").cinemaId("cn_chd_1").screenNo(1).startTime("16:00").endTime("18:30").date("2024-12-20").language("Punjabi").format("2D").price(240).availableSeats(150).totalSeats(180).isActive(true).isHot(true).build());
        shows.add(Show.builder().id("s15").movie("Chandu Champion").cinemaId("cn3").screenNo(1).startTime("15:15").endTime("17:45").date("2024-12-20").language("Hindi").format("2D").price(250).availableSeats(120).totalSeats(150).isActive(true).isHot(true).build());
        shows.add(Show.builder().id("s16").movie("Article 370").cinemaId("cn3").screenNo(3).startTime("13:00").endTime("15:45").date("2024-12-20").language("Hindi").format("2D").price(300).availableSeats(190).totalSeats(220).isActive(true).isHot(true).build());
        shows.add(Show.builder().id("s17").movie("Spider-Man: Across the Spider-Verse").cinemaId("cn11").screenNo(3).startTime("17:15").endTime("19:45").date("2024-12-20").language("English").format("3D IMAX").price(460).availableSeats(210).totalSeats(250).isActive(true).isHot(true).build());
        shows.add(Show.builder().id("s26").movie("RRR").cinemaId("cn11").screenNo(1).startTime("21:00").endTime("00:15").date("2024-12-20").language("Telugu").format("IMAX").price(450).availableSeats(280).totalSeats(300).isActive(true).build());
        shows.add(Show.builder().id("s27").movie("Baahubali 2").cinemaId("cn12").screenNo(1).startTime("12:00").endTime("15:15").date("2024-12-20").language("Telugu").format("2D").price(300).availableSeats(180).totalSeats(200).isActive(true).build());
        shows.add(Show.builder().id("s28").movie("Dangal").cinemaId("cn_chd_1").screenNo(1).startTime("13:30").endTime("16:30").date("2024-12-20").language("Hindi").format("2D").price(240).availableSeats(140).totalSeats(160).isActive(true).build());
        shows.add(Show.builder().id("s29").movie("Pathaan").cinemaId("cn3").screenNo(1).startTime("18:00").endTime("20:45").date("2024-12-20").language("Hindi").format("IMAX").price(480).availableSeats(230).totalSeats(260).isActive(true).build());
        shows.add(Show.builder().id("s30").movie("Gadar 2").cinemaId("cn_fbd_1").screenNo(1).startTime("15:00").endTime("17:45").date("2024-12-20").language("Hindi").format("2D").price(220).availableSeats(130).totalSeats(150).isActive(true).build());
        shows.add(Show.builder().id("s31").movie("Vikram").cinemaId("cn10").screenNo(1).startTime("19:30").endTime("22:30").date("2024-12-20").language("Tamil").format("2D").price(260).availableSeats(190).totalSeats(220).isActive(true).build());
        shows.add(Show.builder().id("s32").movie("Jailer").cinemaId("cn9").screenNo(3).startTime("14:00").endTime("16:45").date("2024-12-20").language("Tamil").format("2D").price(250).availableSeats(220).totalSeats(250).isActive(true).build());
        shows.add(Show.builder().id("s33").movie("The Dark Knight").cinemaId("cn4").screenNo(1).startTime("21:00").endTime("23:45").date("2024-12-20").language("English").format("IMAX").price(500).availableSeats(200).totalSeats(220).isActive(true).build());
        shows.add(Show.builder().id("s34").movie("Inception").cinemaId("cn7").screenNo(1).startTime("16:15").endTime("19:00").date("2024-12-20").language("English").format("IMAX").price(480).availableSeats(170).totalSeats(200).isActive(true).build());
        shows.add(Show.builder().id("s35").movie("Avatar: The Way of Water").cinemaId("cn15").screenNo(1).startTime("11:00").endTime("14:30").date("2024-12-20").language("English").format("3D IMAX").price(520).availableSeats(220).totalSeats(250).isActive(true).build());
        shows.add(Show.builder().id("s36").movie("Top Gun: Maverick").cinemaId("cn8").screenNo(1).startTime("17:30").endTime("19:45").date("2024-12-20").language("English").format("4DX").price(420).availableSeats(150).totalSeats(170).isActive(true).build());
        shows.add(Show.builder().id("s37").movie("The Batman").cinemaId("cn13").screenNo(1).startTime("19:00").endTime("22:00").date("2024-12-20").language("English").format("IMAX").price(460).availableSeats(190).totalSeats(220).isActive(true).build());
        shows.add(Show.builder().id("s38").movie("Avengers: Endgame").cinemaId("cn2").screenNo(2).startTime("12:30").endTime("15:45").date("2024-12-20").language("English").format("3D").price(380).availableSeats(180).totalSeats(200).isActive(true).build());
        shows.add(Show.builder().id("s39").movie("Avengers: Infinity War").cinemaId("cn8").screenNo(1).startTime("18:15").endTime("21:00").date("2024-12-20").language("English").format("2D").price(320).availableSeats(140).totalSeats(160).isActive(true).build());
        shows.add(Show.builder().id("s40").movie("John Wick: Chapter 4").cinemaId("cn_ggn_1").screenNo(1).startTime("19:15").endTime("22:15").date("2024-12-20").language("English").format("2D").price(260).availableSeats(130).totalSeats(150).isActive(true).build());
    }

    private void seedUsers(Map<String, User> usersByEmail) {
        usersByEmail.put("customer@movieticketbooking.com", User.builder()
                .id("u_demo_customer")
                .name("Demo Customer")
                .email("customer@movieticketbooking.com")
                .passwordHash("password123")
                .phone("+91 98765 43210")
                .role("CUSTOMER")
                .createdAt(LocalDateTime.now())
                .build());

        usersByEmail.put("admin@movieticketbooking.com", User.builder()
                .id("u_demo_admin")
                .name("Platform Admin")
                .email("admin@movieticketbooking.com")
                .passwordHash("admin123")
                .phone("+91 98000 00000")
                .role("ADMIN")
                .createdAt(LocalDateTime.now())
                .build());
    }
}
