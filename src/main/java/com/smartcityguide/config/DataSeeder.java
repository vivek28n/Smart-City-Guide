package com.smartcityguide.config;

import com.smartcityguide.entity.*;
import com.smartcityguide.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CityRepository cityRepository;
    private final CategoryRepository categoryRepository;
    private final PlaceRepository placeRepository;
    private final CityFacilityRepository facilityRepository;
    private final TripRepository tripRepository;
    private final TripItemRepository tripItemRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Database already seeded. Skipping.");
            return;
        }

        log.info("Seeding database with demo data...");

        // ── Users ─────────────────────────────────────────────────────
        User admin = User.builder()
                .username("admin")
                .email("admin@smartcityguide.com")
                .fullName("Admin User")
                .password(passwordEncoder.encode("Admin@2024"))
                .role(User.Role.ROLE_ADMIN)
                .enabled(true)
                .build();

        User demo = User.builder()
                .username("demo")
                .email("demo@smartcityguide.com")
                .fullName("Demo Traveler")
                .password(passwordEncoder.encode("Demo@2024"))
                .role(User.Role.ROLE_USER)
                .enabled(true)
                .build();

        userRepository.saveAll(List.of(admin, demo));

        // ── Categories ────────────────────────────────────────────────
        Category historical = categoryRepository.save(Category.builder().name("Historical Sites").description("Monuments, forts and heritage buildings").icon("bi-building-fill").colorClass("warning").build());
        Category museum     = categoryRepository.save(Category.builder().name("Museums").description("Art, science and cultural museums").icon("bi-bank2").colorClass("info").build());
        Category park       = categoryRepository.save(Category.builder().name("Parks & Gardens").description("Green spaces and nature").icon("bi-tree-fill").colorClass("success").build());
        Category shopping   = categoryRepository.save(Category.builder().name("Shopping").description("Markets and shopping centres").icon("bi-bag-fill").colorClass("danger").build());
        Category restaurant = categoryRepository.save(Category.builder().name("Restaurants").description("Local and fine dining").icon("bi-cup-hot-fill").colorClass("secondary").build());
        Category entertain  = categoryRepository.save(Category.builder().name("Entertainment").description("Cinemas, nightlife and events").icon("bi-music-note-beamed").colorClass("primary").build());
        Category religious  = categoryRepository.save(Category.builder().name("Religious Sites").description("Temples, mosques and churches").icon("bi-stars").colorClass("warning").build());

        // ── Cities ────────────────────────────────────────────────────
        City delhi = cityRepository.save(City.builder()
                .name("New Delhi")
                .state("Delhi")
                .country("India")
                .description("India's vibrant capital city — a seamless blend of ancient Mughal architecture, colonial heritage and modern metropolitan energy. Home to iconic landmarks like the Red Fort, India Gate and Qutub Minar, Delhi offers world-class museums, diverse cuisine and a lively arts scene.")
                .imageUrl("https://images.unsplash.com/photo-1587474260584-136574528ed5?w=800&q=80")
                .bannerImageUrl("https://images.unsplash.com/photo-1524492412937-b28074a5d7da?w=1400&q=80")
                .latitude(28.6139)
                .longitude(77.2090)
                .highlights("Red Fort, India Gate, Qutub Minar, Lotus Temple")
                .bestTimeToVisit("October – March")
                .active(true)
                .build());

        City mumbai = cityRepository.save(City.builder()
                .name("Mumbai")
                .state("Maharashtra")
                .country("India")
                .description("India's financial capital — the city of dreams. Experience the iconic Gateway of India, Marine Drive, Bollywood culture, diverse street food and buzzing nightlife.")
                .imageUrl("https://images.unsplash.com/photo-1570168007204-dfb528c6958f?w=800&q=80")
                .bannerImageUrl("https://images.unsplash.com/photo-1529253355930-ddbe423a2ac7?w=1400&q=80")
                .latitude(19.0760)
                .longitude(72.8777)
                .highlights("Gateway of India, Marine Drive, Elephanta Caves, Juhu Beach")
                .bestTimeToVisit("November – February")
                .active(true)
                .build());

        City jaipur = cityRepository.save(City.builder()
                .name("Jaipur")
                .state("Rajasthan")
                .country("India")
                .description("The Pink City of India — famous for its stunning Rajput architecture, vibrant bazaars, majestic palaces and colourful festivals.")
                .imageUrl("https://images.unsplash.com/photo-1599661046289-e31897846e41?w=800&q=80")
                .bannerImageUrl("https://images.unsplash.com/photo-1477587458883-47145ed94245?w=1400&q=80")
                .latitude(26.9124)
                .longitude(75.7873)
                .highlights("Hawa Mahal, Amber Fort, City Palace, Jantar Mantar")
                .bestTimeToVisit("October – March")
                .active(true)
                .build());

        // ── Places in New Delhi ───────────────────────────────────────
        Place redFort = placeRepository.save(Place.builder()
                .name("Red Fort (Lal Qila)")
                .description("A UNESCO World Heritage Site, the Red Fort is a magnificent red sandstone Mughal fortification built by Emperor Shah Jahan in 1639. The complex includes Diwan-i-Am, Diwan-i-Khas, and sprawling royal gardens. Every Independence Day, the Prime Minister hoists the national flag here.")
                .address("Netaji Subhash Marg, Lal Qila, Chandni Chowk, New Delhi 110006")
                .imageUrl("https://images.unsplash.com/photo-1624461050280-7a5d6ef56892?w=800&q=80")
                .latitude(28.6562)
                .longitude(77.2410)
                .openingHours("Tue–Sun: 9:30 AM – 4:30 PM (Closed Monday)")
                .entryFee("₹50 (Indians), ₹600 (Foreigners)")
                .estimatedCost(new BigDecimal("500"))
                .duration("2-3 hours")
                .city(delhi)
                .category(historical)
                .featured(true)
                .active(true)
                .build());

        Place indiGate = placeRepository.save(Place.builder()
                .name("India Gate")
                .description("India Gate is a war memorial dedicated to 82,000 soldiers of the undivided British Indian Army who died in wars. Designed by Sir Edwin Lutyens, this 42-metre high arch is surrounded by manicured lawns and the eternal Amar Jawan Jyoti flame.")
                .address("Rajpath, India Gate, New Delhi 110001")
                .imageUrl("https://images.unsplash.com/photo-1587474260584-136574528ed5?w=800&q=80")
                .latitude(28.6129)
                .longitude(77.2295)
                .openingHours("Open 24 hours")
                .entryFee("Free")
                .estimatedCost(new BigDecimal("200"))
                .duration("1-2 hours")
                .city(delhi)
                .category(historical)
                .featured(true)
                .active(true)
                .build());

        Place qutubMinar = placeRepository.save(Place.builder()
                .name("Qutub Minar")
                .description("The world's tallest brick minaret at 72.5 metres, Qutub Minar is a UNESCO World Heritage Site built in 1193. The surrounding Qutub Complex contains stunning examples of early Afghan architecture including Quwwat-ul-Islam mosque.")
                .address("Seth Sarai, Mehrauli, New Delhi 110030")
                .imageUrl("https://images.unsplash.com/photo-1544559020-2e6de43c56ca?w=800&q=80")
                .latitude(28.5244)
                .longitude(77.1855)
                .openingHours("Daily: Sunrise to Sunset")
                .entryFee("₹40 (Indians), ₹600 (Foreigners)")
                .estimatedCost(new BigDecimal("400"))
                .duration("2 hours")
                .city(delhi)
                .category(historical)
                .featured(true)
                .active(true)
                .build());

        Place lotusTemple = placeRepository.save(Place.builder()
                .name("Lotus Temple")
                .description("An architectural marvel shaped like a lotus flower, the Bahá'í House of Worship welcomes people of all religions. Built in 1986, it has won numerous architectural awards and receives millions of visitors annually.")
                .address("Lotus Temple Rd, Shambhu Dayal Bagh, Bahapur, New Delhi 110019")
                .imageUrl("https://images.unsplash.com/photo-1585468274952-66591eb14165?w=800&q=80")
                .latitude(28.5535)
                .longitude(77.2588)
                .openingHours("Tue–Sun: 9 AM – 5:30 PM")
                .entryFee("Free")
                .estimatedCost(new BigDecimal("150"))
                .duration("1-2 hours")
                .city(delhi)
                .category(religious)
                .featured(true)
                .active(true)
                .build());

        Place nationalMuseum = placeRepository.save(Place.builder()
                .name("National Museum")
                .description("India's premier museum housing an extensive collection spanning 5,000 years of Indian art and civilisation. Exhibits include Harappan artefacts, Mughal miniatures, ancient jewellery, sculptures and Buddhist art.")
                .address("National Museum, 11 Janpath, New Delhi 110011")
                .imageUrl("https://images.unsplash.com/photo-1582562128428-a2d0b4a68f75?w=800&q=80")
                .latitude(28.6116)
                .longitude(77.2197)
                .openingHours("Tue–Sun: 10 AM – 6 PM")
                .entryFee("₹20 (Indians), ₹650 (Foreigners)")
                .estimatedCost(new BigDecimal("300"))
                .duration("3-4 hours")
                .city(delhi)
                .category(museum)
                .featured(true)
                .active(true)
                .build());

        Place humayunTomb = placeRepository.save(Place.builder()
                .name("Humayun's Tomb")
                .description("A UNESCO World Heritage Site and the first garden-tomb in the Indian subcontinent. Built in 1570, this Mughal masterpiece inspired the design of the Taj Mahal and features stunning Persian architecture surrounded by lush char bagh gardens.")
                .address("Mathura Rd, Opposite Dargah Nizamuddin, New Delhi 110013")
                .imageUrl("https://images.unsplash.com/photo-1548013146-72479768bada?w=800&q=80")
                .latitude(28.5933)
                .longitude(77.2507)
                .openingHours("Daily: Sunrise to Sunset")
                .entryFee("₹40 (Indians), ₹600 (Foreigners)")
                .estimatedCost(new BigDecimal("450"))
                .duration("2-3 hours")
                .city(delhi)
                .category(historical)
                .featured(true)
                .active(true)
                .build());

        Place lohiGarden = placeRepository.save(Place.builder()
                .name("Lodhi Garden")
                .description("A beautiful 90-acre garden in the heart of South Delhi featuring 15th-century tombs of the Sayyid and Lodi dynasties. Popular for morning walks, birding and picnics among ancient monuments.")
                .address("Lodhi Rd, New Delhi 110003")
                .imageUrl("https://images.unsplash.com/photo-1551538827-9c037cb4f32a?w=800&q=80")
                .latitude(28.5931)
                .longitude(77.2197)
                .openingHours("Daily: 6 AM – 8 PM")
                .entryFee("Free")
                .estimatedCost(new BigDecimal("100"))
                .duration("1-2 hours")
                .city(delhi)
                .category(park)
                .featured(true)
                .active(true)
                .build());

        Place chandniChowk = placeRepository.save(Place.builder()
                .name("Chandni Chowk Market")
                .description("One of India's oldest and most vibrant markets, Chandni Chowk is a sensory extravaganza of narrow lanes selling spices, textiles, jewellery, electronics and street food. Don't miss the famous parathe wali gali and jalebi shops.")
                .address("Chandni Chowk, Old Delhi, New Delhi 110006")
                .imageUrl("https://images.unsplash.com/photo-1578662996442-48f60103fc96?w=800&q=80")
                .latitude(28.6563)
                .longitude(77.2280)
                .openingHours("Tue–Sun: 9 AM – 9 PM")
                .entryFee("Free")
                .estimatedCost(new BigDecimal("800"))
                .duration("3-4 hours")
                .city(delhi)
                .category(shopping)
                .featured(true)
                .active(true)
                .build());

        // ── City Facilities ───────────────────────────────────────────
        facilityRepository.save(CityFacility.builder().city(delhi).name("AIIMS Hospital").facilityType(CityFacility.FacilityType.HOSPITAL).address("Sri Aurobindo Marg, Ansari Nagar, New Delhi").phone("011-26588500").openingHours("24/7").latitude(28.5672).longitude(77.2100).verified(true).build());
        facilityRepository.save(CityFacility.builder().city(delhi).name("Safdarjung Hospital").facilityType(CityFacility.FacilityType.HOSPITAL).address("Sri Aurobindo Marg, New Delhi 110029").phone("011-26730000").openingHours("24/7").verified(true).build());
        facilityRepository.save(CityFacility.builder().city(delhi).name("Connaught Place Police Station").facilityType(CityFacility.FacilityType.POLICE_STATION).address("1 Parliament Street, New Delhi").phone("011-23342540").verified(false).build());
        facilityRepository.save(CityFacility.builder().city(delhi).name("Rajiv Chowk Metro Station").facilityType(CityFacility.FacilityType.METRO_STATION).address("Connaught Place, New Delhi").openingHours("5:30 AM – 11:30 PM").latitude(28.6329).longitude(77.2195).verified(true).build());
        facilityRepository.save(CityFacility.builder().city(delhi).name("New Delhi Railway Station").facilityType(CityFacility.FacilityType.BUS_TERMINAL).address("Bhavbhuti Marg, Paharganj, New Delhi").phone("139").openingHours("24/7").verified(true).build());
        facilityRepository.save(CityFacility.builder().city(delhi).name("IGI Airport Terminal 3").facilityType(CityFacility.FacilityType.AIRPORT).address("NH 48, New Delhi 110037").phone("011-24221000").openingHours("24/7").latitude(28.5562).longitude(77.1000).verified(true).build());

        // ── Sample Demo Trip ──────────────────────────────────────────
        Trip sampleTrip = Trip.builder()
                .name("Classic Delhi Day Tour")
                .description("A curated one-day itinerary covering Delhi's most iconic landmarks")
                .startDate(LocalDate.now().plusDays(7))
                .endDate(LocalDate.now().plusDays(7))
                .budget(new BigDecimal("2500"))
                .user(demo)
                .city(delhi)
                .build();
        Trip savedTrip = tripRepository.save(sampleTrip);

        tripItemRepository.save(TripItem.builder().trip(savedTrip).place(redFort).dayNumber(1).visitOrder(1).notes("Start early to avoid crowds").build());
        tripItemRepository.save(TripItem.builder().trip(savedTrip).place(humayunTomb).dayNumber(1).visitOrder(2).notes("20 min drive from Red Fort").build());
        tripItemRepository.save(TripItem.builder().trip(savedTrip).place(indiGate).dayNumber(1).visitOrder(3).notes("Perfect for sunset photos").build());
        tripItemRepository.save(TripItem.builder().trip(savedTrip).place(lotusTemple).dayNumber(1).visitOrder(4).notes("Peaceful evening visit").build());

        log.info("✅ Database seeding complete! Admin: admin/Admin@2024 | Demo: demo/Demo@2024");
    }
}
