package com.movieticketbooking.bootstrap;

import com.movieticketbooking.model.Cinema;
import com.movieticketbooking.model.City;
import com.movieticketbooking.model.Show;
import com.movieticketbooking.model.User;
import com.movieticketbooking.repository.impl.InMemorySeedStore;
import com.movieticketbooking.repository.impl.MongoResilienceSupport;
import com.movieticketbooking.service.impl.AuthServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Initializes the repository data store before serving traffic.
 * Seeds MongoDB collections when connected and keeps InMemorySeedStore warm for fallback.
 */
@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class DatabaseSeedBootstrap implements CommandLineRunner {

    private final InMemorySeedStore store;
    private final MongoResilienceSupport mongoSupport;

    @Override
    public void run(String... args) {
        seedCities(store.getCities());
        seedCinemas(store.getCinemas());
        seedShows(store.getShows());
        seedUsers(store.getUsersByEmail());

        log.info("[Bootstrap:Memory] Seeded {} Indian Cities, {} Multiplexes, {} Distinct Shows",
                store.getCities().size(), store.getCinemas().size(), store.getShows().size());

        seedMongoIfHealthy();
    }

    private void seedMongoIfHealthy() {
        if (!mongoSupport.isHealthy()) {
            log.warn("[Bootstrap:MongoDB] Offline; serving catalog and bookings via InMemorySeedStore fallback.");
            return;
        }
        MongoTemplate template = mongoSupport.getIfHealthy();
        if (template == null) {
            return;
        }

        if (template.count(new Query(), City.class) == 0) {
            template.insertAll(store.getCities());
        }
        if (template.count(new Query(), Cinema.class) == 0) {
            template.insertAll(store.getCinemas());
        }
        if (template.count(new Query(), Show.class) == 0) {
            template.insertAll(store.getShows());
        }
        if (template.count(new Query(), User.class) == 0) {
            template.insertAll(store.getUsersByEmail().values());
        }
        log.info("[Bootstrap:MongoDB] Connected and verified catalog collections (cities={}, cinemas={}, shows={})",
                template.count(new Query(), City.class),
                template.count(new Query(), Cinema.class),
                template.count(new Query(), Show.class));
    }

    private void seedCities(List<City> cities) {
        // 1. Haryana (All 22 Districts & Major Commercial Cities)
        cities.add(city("c_hr_karnal", "Karnal", "Haryana", 29.6857, 76.9905));
        cities.add(city("c_hr_gurugram", "Gurugram", "Haryana", 28.4595, 77.0266));
        cities.add(city("c_hr_faridabad", "Faridabad", "Haryana", 28.4089, 77.3178));
        cities.add(city("c_hr_panipat", "Panipat", "Haryana", 29.3909, 76.9635));
        cities.add(city("c_hr_ambala", "Ambala", "Haryana", 30.3782, 76.7767));
        cities.add(city("c_hr_rohtak", "Rohtak", "Haryana", 28.8955, 76.6066));
        cities.add(city("c_hr_hisar", "Hisar", "Haryana", 29.1492, 75.7217));
        cities.add(city("c_hr_sonipat", "Sonipat", "Haryana", 28.9931, 77.0151));
        cities.add(city("c_hr_panchkula", "Panchkula", "Haryana", 30.6942, 76.8606));
        cities.add(city("c_hr_kurukshetra", "Kurukshetra", "Haryana", 29.9695, 76.8783));
        cities.add(city("c_hr_yamunanagar", "Yamunanagar", "Haryana", 30.1290, 77.2674));
        cities.add(city("c_hr_sirsa", "Sirsa", "Haryana", 29.5349, 75.0280));
        cities.add(city("c_hr_bhiwani", "Bhiwani", "Haryana", 28.7975, 76.1322));
        cities.add(city("c_hr_bahadurgarh", "Bahadurgarh", "Haryana", 28.6929, 76.9355));
        cities.add(city("c_hr_rewari", "Rewari", "Haryana", 28.1928, 76.6191));
        cities.add(city("c_hr_jind", "Jind", "Haryana", 29.3161, 76.3149));
        cities.add(city("c_hr_kaithal", "Kaithal", "Haryana", 29.8015, 76.3998));
        cities.add(city("c_hr_palwal", "Palwal", "Haryana", 28.1487, 77.3320));
        cities.add(city("c_hr_fatehabad", "Fatehabad", "Haryana", 29.5152, 75.4555));
        cities.add(city("c_hr_jhajjar", "Jhajjar", "Haryana", 28.6063, 76.6565));
        cities.add(city("c_hr_narnaul", "Narnaul", "Haryana", 28.0449, 76.1083));
        cities.add(city("c_hr_dadri", "Charkhi Dadri", "Haryana", 28.5921, 76.2653));

        // 2. Tier-1 Metros
        cities.add(city("c1", "Mumbai", "Maharashtra", 19.0760, 72.8777));
        cities.add(city("c2", "Delhi NCR", "Delhi", 28.6139, 77.2090));
        cities.add(city("c3", "Bengaluru", "Karnataka", 12.9716, 77.5946));
        cities.add(city("c4", "Pune", "Maharashtra", 18.5204, 73.8567));
        cities.add(city("c5", "Chennai", "Tamil Nadu", 13.0827, 80.2707));
        cities.add(city("c6", "Hyderabad", "Telangana", 17.3850, 78.4867));
        cities.add(city("c7", "Kolkata", "West Bengal", 22.5726, 88.3639));
        cities.add(city("c8", "Ahmedabad", "Gujarat", 23.0225, 72.5714));

        // 3. State Capitals
        cities.add(city("c_cap_ap", "Amaravati", "Andhra Pradesh", 16.5062, 80.6480));
        cities.add(city("c_cap_ar", "Itanagar", "Arunachal Pradesh", 27.0844, 93.6053));
        cities.add(city("c_cap_as", "Guwahati / Dispur", "Assam", 26.1433, 91.7898));
        cities.add(city("c_cap_br", "Patna", "Bihar", 25.5941, 85.1376));
        cities.add(city("c_cap_cg", "Raipur", "Chhattisgarh", 21.2514, 81.6296));
        cities.add(city("c_cap_ga", "Panaji", "Goa", 15.4909, 73.8278));
        cities.add(city("c_cap_gj", "Gandhinagar", "Gujarat", 23.2156, 72.6369));
        cities.add(city("c_cap_hp", "Shimla", "Himachal Pradesh", 31.1048, 77.1734));
        cities.add(city("c_cap_jh", "Ranchi", "Jharkhand", 23.3441, 85.3096));
        cities.add(city("c_cap_kl", "Thiruvananthapuram", "Kerala", 8.5241, 76.9366));
        cities.add(city("c_cap_mp", "Bhopal", "Madhya Pradesh", 23.2599, 77.4126));
        cities.add(city("c_cap_mn", "Imphal", "Manipur", 24.8170, 93.9368));
        cities.add(city("c_cap_ml", "Shillong", "Meghalaya", 25.5788, 91.8933));
        cities.add(city("c_cap_mz", "Aizawl", "Mizoram", 23.7271, 92.7176));
        cities.add(city("c_cap_nl", "Kohima", "Nagaland", 25.6751, 94.1086));
        cities.add(city("c_cap_or", "Bhubaneswar", "Odisha", 20.2961, 85.8245));
        cities.add(city("c_cap_rj", "Jaipur", "Rajasthan", 26.9124, 75.7873));
        cities.add(city("c_cap_sk", "Gangtok", "Sikkim", 27.3314, 88.6138));
        cities.add(city("c_cap_tr", "Agartala", "Tripura", 23.8315, 91.2868));
        cities.add(city("c_cap_up", "Lucknow", "Uttar Pradesh", 26.8467, 80.9462));
        cities.add(city("c_cap_uk", "Dehradun", "Uttarakhand", 30.3165, 78.0322));

        // 4. All 8 Union Territories
        cities.add(city("c_ut_ch", "Chandigarh", "Chandigarh", 30.7333, 76.7794));
        cities.add(city("c_ut_jk_s", "Srinagar", "Jammu & Kashmir", 34.0837, 74.7973));
        cities.add(city("c_ut_jk_j", "Jammu", "Jammu & Kashmir", 32.7266, 74.8570));
        cities.add(city("c_ut_la", "Leh", "Ladakh", 34.1526, 77.5771));
        cities.add(city("c_ut_py", "Puducherry", "Puducherry", 11.9416, 79.8083));
        cities.add(city("c_ut_an", "Port Blair", "Andaman & Nicobar", 11.6234, 92.7265));
        cities.add(city("c_ut_dd", "Daman", "Daman & Diu", 20.3974, 72.8328));
        cities.add(city("c_ut_ld", "Kavaratti", "Lakshadweep", 10.5593, 72.6358));

        // 5. Major Commercial & Entertainment Metros
        cities.add(city("c_hub_kochi", "Kochi", "Kerala", 9.9312, 76.2673));
        cities.add(city("c_hub_indore", "Indore", "Madhya Pradesh", 22.7196, 75.8577));
        cities.add(city("c_hub_surat", "Surat", "Gujarat", 21.1702, 72.8311));
        cities.add(city("c_hub_vizag", "Visakhapatnam", "Andhra Pradesh", 17.6868, 83.2185));
        cities.add(city("c_hub_noida", "Noida", "Uttar Pradesh", 28.5355, 77.3910));
        cities.add(city("c_hub_kanpur", "Kanpur", "Uttar Pradesh", 26.4499, 80.3319));
        cities.add(city("c_hub_varanasi", "Varanasi", "Uttar Pradesh", 25.3176, 82.9739));
        cities.add(city("c_hub_agra", "Agra", "Uttar Pradesh", 27.1767, 78.0081));
        cities.add(city("c_hub_nagpur", "Nagpur", "Maharashtra", 21.1458, 79.0882));
        cities.add(city("c_hub_coimbatore", "Coimbatore", "Tamil Nadu", 11.0168, 76.9558));
        cities.add(city("c_hub_amritsar", "Amritsar", "Punjab", 31.6340, 74.8723));
        cities.add(city("c_hub_ludhiana", "Ludhiana", "Punjab", 30.9010, 75.8573));
        cities.add(city("c_hub_jodhpur", "Jodhpur", "Rajasthan", 26.2389, 73.0243));
        cities.add(city("c_hub_udaipur", "Udaipur", "Rajasthan", 24.5854, 73.7125));
    }

    private void seedCinemas(List<Cinema> cinemas) {
        // 1. Karnal (Home City)
        cinemas.add(cinema("cn_knl_1", "MovieMax Kessel Mall", "c_hr_karnal", "Sector 12, Urban Estate, Karnal", 4));
        cinemas.add(cinema("cn_knl_2", "Superplex Cinemas", "c_hr_karnal", "Mall Road, Karnal", 3));

        // 2. Haryana - Gurugram & Faridabad
        cinemas.add(cinema("cn_ggn_1", "PVR Ambience Mall", "c_hr_gurugram", "NH-8, Gurugram", 11));
        cinemas.add(cinema("cn_ggn_2", "Cinepolis DLF Mega Mall", "c_hr_gurugram", "Golf Course Road, Gurugram", 7));
        cinemas.add(cinema("cn_fbd_1", "INOX Crown Interiorz", "c_hr_faridabad", "Sector 35, Faridabad", 5));
        cinemas.add(cinema("cn_fbd_2", "PVR SRS Cinemas", "c_hr_faridabad", "Sector 12, Faridabad", 4));

        // 3. Haryana - Panipat, Ambala, Rohtak, Sonipat, Panchkula, Kurukshetra, Yamunanagar, Hisar, Rewari
        cinemas.add(cinema("cn_pnp_1", "Cinepolis Mittal Mega Mall", "c_hr_panipat", "Sector 25, Panipat", 4));
        cinemas.add(cinema("cn_amb_1", "PVR Galaxy Mall", "c_hr_ambala", "Sector 7, Ambala", 4));
        cinemas.add(cinema("cn_rtk_1", "PVR Sheetal Mall", "c_hr_rohtak", "Delhi Road, Rohtak", 3));
        cinemas.add(cinema("cn_snp_1", "Miraj Cinemas", "c_hr_sonipat", "Subhash Chowk, Sonipat", 3));
        cinemas.add(cinema("cn_pkl_1", "PVR Shalimar Mega Mall", "c_hr_panchkula", "Sector 5, Panchkula", 4));
        cinemas.add(cinema("cn_kkr_1", "Glitz Cinemas", "c_hr_kurukshetra", "Kessel Grand Mall, Kurukshetra", 3));
        cinemas.add(cinema("cn_ymn_1", "PVR City Center", "c_hr_yamunanagar", "Jagadhri Road, Yamunanagar", 3));
        cinemas.add(cinema("cn_hsr_1", "INOX Sun City Mall", "c_hr_hisar", "Delhi Road, Hisar", 4));
        cinemas.add(cinema("cn_rew_1", "BMG Multiplex", "c_hr_rewari", "Circular Road, Rewari", 3));

        // 4. Chandigarh
        cinemas.add(cinema("cn_chd_1", "PVR Elante Mall", "c_ut_ch", "Industrial Area Phase 1, Chandigarh", 8));
        cinemas.add(cinema("cn_chd_2", "Cinepolis Jagat Mall", "c_ut_ch", "Sector 17, Chandigarh", 4));

        // 5. Tier-1 Metros
        cinemas.add(cinema("cn1", "PVR Juhu", "c1", "Juhu, Mumbai", 8));
        cinemas.add(cinema("cn2", "INOX Nariman Point", "c1", "Nariman Point, Mumbai", 6));
        cinemas.add(cinema("cn3", "PVR Select Citywalk", "c2", "Saket, Delhi", 10));
        cinemas.add(cinema("cn4", "Cinepolis Ambience Mall", "c2", "Vasant Kunj, Delhi", 7));
        cinemas.add(cinema("cn5", "PVR Orion Mall", "c3", "Rajajinagar, Bengaluru", 9));
        cinemas.add(cinema("cn6", "INOX Garuda Mall", "c3", "Magrath Road, Bengaluru", 5));
        cinemas.add(cinema("cn7", "PVR Seasons Mall", "c4", "Magarpatta, Pune", 7));
        cinemas.add(cinema("cn8", "Cinepolis Westend Mall", "c4", "Aundh, Pune", 5));
        cinemas.add(cinema("cn9", "Sathyam Cinemas", "c5", "Royapettah, Chennai", 10));
        cinemas.add(cinema("cn10", "PVR VR Mall", "c5", "Anna Nagar, Chennai", 6));
        cinemas.add(cinema("cn11", "Prasads IMAX", "c6", "Necklace Road, Hyderabad", 7));
        cinemas.add(cinema("cn12", "PVR Inorbit Mall", "c6", "HITEC City, Hyderabad", 8));
        cinemas.add(cinema("cn13", "INOX Quest Mall", "c7", "Park Circus, Kolkata", 6));
        cinemas.add(cinema("cn14", "PVR Mani Square", "c7", "EM Bypass, Kolkata", 7));
        cinemas.add(cinema("cn15", "PVR Acropolis Mall", "c8", "Thaltej, Ahmedabad", 6));

        // 6. Major State Capitals & Metros
        cinemas.add(cinema("cn_jpr_1", "Raj Mandir Cinema", "c_cap_rj", "Bhagwan Das Road, Jaipur", 1));
        cinemas.add(cinema("cn_jpr_2", "INOX Crystal Palm", "c_cap_rj", "Bais Godam, Jaipur", 5));
        cinemas.add(cinema("cn_lko_1", "PVR Phoenix Palassio", "c_cap_up", "Amar Shaheed Path, Lucknow", 10));
        cinemas.add(cinema("cn_pat_1", "Cinepolis P&M Mall", "c_cap_br", "Patliputra Colony, Patna", 5));
        cinemas.add(cinema("cn_bpl_1", "Cinepolis DB City Mall", "c_cap_mp", "Arera Hills, Bhopal", 6));
        cinemas.add(cinema("cn_koc_1", "PVR Lulu Mall", "c_hub_kochi", "Edappally, Kochi", 9));
        cinemas.add(cinema("cn_ind_1", "INOX Treasure Island", "c_hub_indore", "MG Road, Indore", 5));
        cinemas.add(cinema("cn_noi_1", "PVR Superplex Mall of India", "c_hub_noida", "Sector 18, Noida", 12));
        cinemas.add(cinema("cn_ldh_1", "PVR Pavilion Mall", "c_hub_ludhiana", "Fountain Chowk, Ludhiana", 6));
        cinemas.add(cinema("cn_asr_1", "Cinepolis Mall of Amritsar", "c_hub_amritsar", "GT Road, Amritsar", 5));
    }

    private void seedShows(List<Show> shows) {
        // TOP 25 HOT TIER (REDIS HOT CACHE)
        shows.add(show("s_knl_1", "Kalki 2898 AD", "cn_knl_1", 1, "11:00", "14:15", "2024-12-20", "Hindi", "3D", 320, 150, 180, true));
        shows.add(show("s_knl_2", "Pushpa 2", "cn_knl_1", 2, "15:30", "18:30", "2024-12-20", "Hindi", "2D", 260, 140, 160, true));
        shows.add(show("s_knl_3", "Animal", "cn_knl_1", 3, "19:45", "23:15", "2024-12-20", "Hindi", "2D", 280, 160, 180, true));
        shows.add(show("s_knl_4", "Dunki", "cn_knl_2", 1, "13:15", "16:15", "2024-12-20", "Hindi", "2D", 240, 120, 140, true));
        shows.add(show("s_knl_5", "Salaar", "cn_knl_2", 2, "18:00", "21:00", "2024-12-20", "Hindi", "2D", 250, 130, 150, true));
        shows.add(show("s_knl_6", "Stree 2", "cn_knl_1", 4, "21:15", "23:45", "2024-12-20", "Hindi", "2D", 290, 170, 180, true));
        shows.add(show("s_knl_7", "Shaitaan", "cn_knl_2", 3, "21:00", "23:15", "2024-12-20", "Hindi", "2D", 260, 110, 140, true));
        shows.add(show("s_knl_8", "Carry on Jatta 3", "cn_knl_1", 1, "17:30", "20:00", "2024-12-20", "Punjabi", "2D", 250, 140, 160, true));
        shows.add(show("s1", "Oppenheimer", "cn1", 2, "17:00", "20:00", "2024-12-20", "English", "IMAX", 550, 190, 220, true));
        shows.add(show("s2", "Dune: Part Two", "cn5", 1, "14:30", "17:15", "2024-12-20", "English", "IMAX", 500, 210, 240, true));
        shows.add(show("s3", "Deadpool & Wolverine", "cn_ggn_2", 1, "18:15", "20:30", "2024-12-20", "English", "3D IMAX", 520, 160, 180, true));
        shows.add(show("s4", "Jawan", "cn2", 3, "20:15", "23:15", "2024-12-20", "Hindi", "2D", 340, 180, 200, true));
        shows.add(show("s5", "Interstellar", "cn1", 1, "21:30", "00:30", "2024-12-20", "English", "IMAX", 650, 180, 200, true));
        shows.add(show("s6", "Fighter", "cn_fbd_1", 3, "19:00", "21:45", "2024-12-20", "Hindi", "3D", 320, 140, 160, true));
        shows.add(show("s7", "Manjummel Boys", "cn_koc_1", 1, "11:15", "13:45", "2024-12-20", "Malayalam", "2D", 220, 190, 200, true));
        shows.add(show("s8", "Kantara", "cn5", 3, "17:45", "20:15", "2024-12-20", "Kannada", "2D", 300, 160, 180, true));
        shows.add(show("s9", "K.G.F: Chapter 2", "cn6", 2, "19:30", "22:30", "2024-12-20", "Kannada", "IMAX", 450, 220, 250, true));
        shows.add(show("s10", "Aavesham", "cn_koc_1", 2, "15:00", "17:30", "2024-12-20", "Malayalam", "2D", 240, 150, 180, true));
        shows.add(show("s11", "Leo", "cn9", 2, "18:45", "21:45", "2024-12-20", "Tamil", "IMAX", 420, 260, 300, true));
        shows.add(show("s12", "Bramayugam", "cn_koc_1", 3, "20:30", "22:45", "2024-12-20", "Malayalam", "2D", 200, 130, 160, true));
        shows.add(show("s13", "Vettaiyan", "cn9", 1, "10:30", "13:30", "2024-12-20", "Tamil", "2D", 220, 250, 300, true));
        shows.add(show("s14", "Warning 2", "cn_ldh_1", 1, "16:00", "18:30", "2024-12-20", "Punjabi", "2D", 240, 150, 180, true));
        shows.add(show("s15", "Chandu Champion", "cn_jpr_1", 1, "15:15", "17:45", "2024-12-20", "Hindi", "2D", 250, 120, 150, true));
        shows.add(show("s16", "Article 370", "cn3", 3, "13:00", "15:45", "2024-12-20", "Hindi", "2D", 300, 190, 220, true));
        shows.add(show("s17", "Spider-Man: Across the Spider-Verse", "cn11", 3, "17:15", "19:45", "2024-12-20", "English", "3D IMAX", 460, 210, 250, true));

        // 75 CATALOG MOVIES (COLD TIER)
        shows.add(show("s26", "RRR", "cn11", 1, "21:00", "00:15", "2024-12-20", "Telugu", "IMAX", 450, 280, 300, false));
        shows.add(show("s27", "Baahubali 2", "cn12", 1, "12:00", "15:15", "2024-12-20", "Telugu", "2D", 300, 180, 200, false));
        shows.add(show("s28", "Dangal", "cn_chd_2", 1, "13:30", "16:30", "2024-12-20", "Hindi", "2D", 240, 140, 160, false));
        shows.add(show("s29", "Pathaan", "cn_noi_1", 1, "18:00", "20:45", "2024-12-20", "Hindi", "IMAX", 480, 230, 260, false));
        shows.add(show("s30", "Gadar 2", "cn_pnp_1", 1, "15:00", "17:45", "2024-12-20", "Hindi", "2D", 220, 130, 150, false));
        shows.add(show("s31", "Vikram", "cn10", 1, "19:30", "22:30", "2024-12-20", "Tamil", "2D", 260, 190, 220, false));
        shows.add(show("s32", "Jailer", "cn9", 3, "14:00", "16:45", "2024-12-20", "Tamil", "2D", 250, 220, 250, false));
        shows.add(show("s33", "The Dark Knight", "cn4", 1, "21:00", "23:45", "2024-12-20", "English", "IMAX", 500, 200, 220, false));
        shows.add(show("s34", "Inception", "cn7", 1, "16:15", "19:00", "2024-12-20", "English", "IMAX", 480, 170, 200, false));
        shows.add(show("s35", "Avatar: The Way of Water", "cn15", 1, "11:00", "14:30", "2024-12-20", "English", "3D IMAX", 520, 220, 250, false));
        shows.add(show("s36", "Top Gun: Maverick", "cn_ind_1", 1, "17:30", "19:45", "2024-12-20", "English", "4DX", 420, 150, 170, false));
        shows.add(show("s37", "The Batman", "cn13", 1, "19:00", "22:00", "2024-12-20", "English", "IMAX", 460, 190, 220, false));
        shows.add(show("s38", "Avengers: Endgame", "cn2", 2, "12:30", "15:45", "2024-12-20", "English", "3D", 380, 180, 200, false));
        shows.add(show("s39", "Avengers: Infinity War", "cn8", 1, "18:15", "21:00", "2024-12-20", "English", "2D", 320, 140, 160, false));
        shows.add(show("s40", "John Wick: Chapter 4", "cn_amb_1", 1, "19:15", "22:15", "2024-12-20", "English", "2D", 260, 130, 150, false));
        shows.add(show("s41", "Mission: Impossible 7", "cn_lko_1", 1, "16:45", "19:45", "2024-12-20", "English", "IMAX", 440, 240, 260, false));
        shows.add(show("s42", "Fast X", "cn_pat_1", 1, "14:00", "16:30", "2024-12-20", "English", "3D", 300, 160, 180, false));
        shows.add(show("s43", "Gladiator", "cn_bpl_1", 1, "17:00", "19:45", "2024-12-20", "English", "2D", 240, 120, 150, false));
        shows.add(show("s44", "The Matrix", "cn1", 3, "14:00", "16:30", "2024-12-20", "English", "2D", 320, 150, 180, false));
        shows.add(show("s45", "Pulp Fiction", "cn3", 2, "21:45", "00:30", "2024-12-20", "English", "2D", 350, 140, 160, false));
        shows.add(show("s46", "Fight Club", "cn5", 4, "20:15", "22:45", "2024-12-20", "English", "2D", 300, 150, 170, false));
        shows.add(show("s47", "The Shawshank Redemption", "cn4", 2, "16:00", "18:45", "2024-12-20", "English", "2D", 280, 130, 150, false));
        shows.add(show("s48", "Sholay (3D)", "cn_rtk_1", 1, "12:30", "16:00", "2024-12-20", "Hindi", "3D", 220, 120, 140, false));
        shows.add(show("s49", "DDLJ", "cn1", 4, "11:30", "14:45", "2024-12-20", "Hindi", "2D", 250, 150, 170, false));
        shows.add(show("s50", "3 Idiots", "cn_chd_1", 4, "18:15", "21:15", "2024-12-20", "Hindi", "2D", 280, 160, 180, false));
        shows.add(show("s51", "Lagaan", "cn_snp_1", 1, "13:00", "16:45", "2024-12-20", "Hindi", "2D", 200, 110, 130, false));
        shows.add(show("s52", "Zindagi Na Milegi Dobara", "cn_pkl_1", 1, "17:45", "20:30", "2024-12-20", "Hindi", "2D", 260, 140, 160, false));
        shows.add(show("s53", "Yeh Jawaani Hai Deewani", "cn_kkr_1", 1, "14:15", "17:15", "2024-12-20", "Hindi", "2D", 230, 120, 140, false));
        shows.add(show("s54", "Barfi!", "cn14", 1, "15:30", "18:15", "2024-12-20", "Hindi", "2D", 280, 150, 170, false));
        shows.add(show("s55", "Queen", "cn7", 2, "13:45", "16:15", "2024-12-20", "Hindi", "2D", 270, 130, 150, false));
        shows.add(show("s56", "Bajrangi Bhaijaan", "cn_ymn_1", 1, "12:00", "15:00", "2024-12-20", "Hindi", "2D", 210, 130, 150, false));
        shows.add(show("s57", "PK", "cn_hsr_1", 1, "16:30", "19:15", "2024-12-20", "Hindi", "2D", 220, 140, 160, false));
        shows.add(show("s58", "Sultan", "cn_rew_1", 1, "14:45", "17:45", "2024-12-20", "Hindi", "2D", 200, 110, 130, false));
        shows.add(show("s59", "War", "cn_asr_1", 1, "18:30", "21:15", "2024-12-20", "Hindi", "4DX", 350, 150, 170, false));
        shows.add(show("s60", "Kabir Singh", "cn_ldh_1", 2, "20:00", "23:00", "2024-12-20", "Hindi", "2D", 260, 140, 160, false));
        shows.add(show("s61", "Tanhaji", "cn_ind_1", 2, "14:15", "16:45", "2024-12-20", "Hindi", "3D", 280, 130, 150, false));
        shows.add(show("s62", "Drishyam 2", "cn_noi_1", 2, "15:45", "18:15", "2024-12-20", "Hindi", "2D", 320, 170, 200, false));
        shows.add(show("s63", "Andhadhun", "cn_jpr_2", 1, "19:15", "21:45", "2024-12-20", "Hindi", "2D", 260, 130, 150, false));
        shows.add(show("s64", "Munjya", "cn_fbd_2", 1, "13:45", "16:00", "2024-12-20", "Hindi", "2D", 230, 120, 140, false));
        shows.add(show("s65", "Bad Newz", "cn_ggn_2", 2, "15:30", "18:00", "2024-12-20", "Hindi", "2D", 360, 160, 180, false));
        shows.add(show("s66", "Khel Khel Mein", "cn_noi_1", 3, "12:15", "14:45", "2024-12-20", "Hindi", "2D", 290, 140, 160, false));
        shows.add(show("s67", "Vedaa", "cn_jpr_1", 1, "18:30", "21:15", "2024-12-20", "Hindi", "2D", 240, 120, 150, false));
        shows.add(show("s68", "Sarfira", "cn_lko_1", 2, "13:15", "16:00", "2024-12-20", "Hindi", "2D", 280, 150, 180, false));
        shows.add(show("s69", "Maidaan", "cn13", 2, "15:15", "18:30", "2024-12-20", "Hindi", "2D", 290, 160, 180, false));
        shows.add(show("s70", "Crew", "cn15", 2, "16:45", "19:00", "2024-12-20", "Hindi", "2D", 310, 150, 170, false));
        shows.add(show("s71", "Srikanth", "cn8", 2, "14:30", "17:00", "2024-12-20", "Hindi", "2D", 250, 130, 150, false));
        shows.add(show("s72", "Kill", "cn3", 4, "22:15", "00:15", "2024-12-20", "Hindi", "2D", 340, 160, 180, false));
        shows.add(show("s73", "Maharaja", "cn9", 4, "21:15", "23:45", "2024-12-20", "Tamil", "2D", 280, 220, 250, false));
        shows.add(show("s74", "Indian 2", "cn10", 2, "14:30", "17:45", "2024-12-20", "Tamil", "3D", 320, 190, 220, false));
        shows.add(show("s75", "Raayan", "cn10", 3, "18:15", "21:00", "2024-12-20", "Tamil", "2D", 270, 170, 200, false));
        shows.add(show("s76", "Thangalaan", "cn9", 1, "16:00", "18:45", "2024-12-20", "Tamil", "2D", 260, 190, 220, false));
        shows.add(show("s77", "GOAT", "cn10", 1, "20:30", "23:30", "2024-12-20", "Tamil", "IMAX", 420, 230, 260, false));
        shows.add(show("s78", "Devara: Part 1", "cn11", 2, "18:00", "21:00", "2024-12-20", "Telugu", "IMAX", 480, 270, 300, false));
        shows.add(show("s79", "Hanu-Man", "cn12", 2, "15:30", "18:15", "2024-12-20", "Telugu", "3D", 320, 180, 200, false));
        shows.add(show("s80", "Tillu Square", "cn12", 3, "19:15", "21:45", "2024-12-20", "Telugu", "2D", 280, 160, 180, false));
        shows.add(show("s81", "Jatt & Juliet 3", "cn_chd_1", 3, "20:45", "23:15", "2024-12-20", "Punjabi", "2D", 300, 170, 190, false));
        shows.add(show("s82", "Ardaas Sarbat De Bhale Di", "cn_ldh_1", 3, "13:00", "15:30", "2024-12-20", "Punjabi", "2D", 240, 130, 150, false));
        shows.add(show("s83", "Qismat 2", "cn_asr_1", 2, "14:45", "17:30", "2024-12-20", "Punjabi", "2D", 230, 120, 140, false));
        shows.add(show("s84", "Saunkan Saunkne", "cn_chd_2", 2, "17:15", "19:45", "2024-12-20", "Punjabi", "2D", 260, 140, 160, false));
        shows.add(show("s85", "Honsla Rakh", "cn_ldh_1", 4, "19:00", "21:30", "2024-12-20", "Punjabi", "2D", 270, 150, 170, false));
        shows.add(show("s86", "Chal Mera Putt", "cn_asr_1", 3, "16:30", "19:00", "2024-12-20", "Punjabi", "2D", 250, 130, 150, false));
        shows.add(show("s87", "Shadaa", "cn_chd_1", 2, "13:45", "16:15", "2024-12-20", "Punjabi", "2D", 260, 140, 160, false));
        shows.add(show("s88", "Lucifer", "cn_koc_1", 4, "18:30", "21:30", "2024-12-20", "Malayalam", "2D", 230, 160, 180, false));
        shows.add(show("s89", "Premalu", "cn_koc_1", 1, "14:00", "16:30", "2024-12-20", "Malayalam", "2D", 210, 150, 170, false));
        shows.add(show("s90", "Ponniyin Selvan: Part 1", "cn9", 3, "17:30", "20:30", "2024-12-20", "Tamil", "IMAX", 380, 210, 240, false));
        shows.add(show("s91", "Master", "cn10", 4, "21:45", "00:45", "2024-12-20", "Tamil", "2D", 280, 190, 220, false));
        shows.add(show("s92", "Vikram Vedha", "cn3", 1, "16:15", "19:00", "2024-12-20", "Hindi", "2D", 310, 170, 200, false));
        shows.add(show("s93", "Kantara: Chapter 1", "cn6", 1, "15:45", "18:15", "2024-12-20", "Kannada", "IMAX", 420, 200, 230, false));
        shows.add(show("s94", "Charlie 777", "cn5", 2, "11:30", "14:15", "2024-12-20", "Kannada", "2D", 260, 140, 160, false));
        shows.add(show("s95", "Sita Ramam", "cn12", 4, "16:00", "18:45", "2024-12-20", "Telugu", "2D", 270, 150, 170, false));
        shows.add(show("s96", "Tenet", "cn1", 2, "20:30", "23:15", "2024-12-20", "English", "IMAX", 540, 180, 210, false));
        shows.add(show("s97", "Mad Max: Fury Road", "cn7", 3, "19:15", "21:30", "2024-12-20", "English", "4DX", 450, 140, 160, false));
        shows.add(show("s98", "Joker", "cn4", 3, "18:45", "21:00", "2024-12-20", "English", "IMAX", 480, 170, 190, false));
        shows.add(show("s99", "Barbie", "cn8", 3, "16:00", "18:15", "2024-12-20", "English", "2D", 340, 160, 180, false));
        shows.add(show("s100", "Bhaag Milkha Bhaag", "cn_chd_1", 1, "11:00", "14:15", "2024-12-20", "Hindi", "2D", 250, 130, 150, false));
    }

    private void seedUsers(Map<String, User> usersByEmail) {
        usersByEmail.put("customer@movieticketbooking.com", User.builder()
                .id("u_demo_customer")
                .name("Demo Customer")
                .email("customer@movieticketbooking.com")
                .passwordHash(AuthServiceImpl.hashPassword("password123"))
                .phone("+91 98765 43210")
                .role("CUSTOMER")
                .createdAt(LocalDateTime.now())
                .build());

        usersByEmail.put("admin@movieticketbooking.com", User.builder()
                .id("u_demo_admin")
                .name("Platform Admin")
                .email("admin@movieticketbooking.com")
                .passwordHash(AuthServiceImpl.hashPassword("admin123"))
                .phone("+91 98000 00000")
                .role("ADMIN")
                .createdAt(LocalDateTime.now())
                .build());
    }

    private static City city(String id, String name, String state, Double lat, Double lng) {
        return City.builder().id(id).name(name).state(state).lat(lat).lng(lng).build();
    }

    private static Cinema cinema(String id, String name, String cityId, String address, int totalScreens) {
        return Cinema.builder().id(id).name(name).cityId(cityId).address(address).totalScreens(totalScreens).build();
    }

    private static Show show(
            String id, String movie, String cinemaId, int screenNo,
            String startTime, String endTime, String date,
            String language, String format, int price,
            int availableSeats, int totalSeats, boolean isHot) {
        return Show.builder()
                .id(id).movie(movie).cinemaId(cinemaId).screenNo(screenNo)
                .startTime(startTime).endTime(endTime).date(date)
                .language(language).format(format).price(price)
                .availableSeats(availableSeats).totalSeats(totalSeats)
                .isActive(true).isHot(isHot)
                .build();
    }
}
