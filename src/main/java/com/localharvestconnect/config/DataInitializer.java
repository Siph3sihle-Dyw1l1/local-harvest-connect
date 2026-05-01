package com.localharvestconnect.config;

import com.localharvestconnect.models.*;
import com.localharvestconnect.repositories.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

/**
 * DataInitializer — Seeds demo data into the H2 in-memory database on startup.
 *
 * This mirrors the demo data from the HTML frontend:
 *   - 1 Admin user
 *   - 3 Farmers (matching the Verify Farmers table)
 *   - 1 Buyer (school)
 *   - 5 Produce listings (matching marketProducts array)
 *   - Sample price history records (for AI pricing)
 *
 * Login credentials (matching the HTML demo):
 *   admin   / admin123   → ADMIN role
 *   farmer  / farmer123  → FARMER role (verified)
 *   school  / school123  → BUYER role
 */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(UserRepository userRepo,
                               ProduceRepository produceRepo,
                               PriceHistoryRepository priceHistRepo,
                               PasswordEncoder encoder) {
        return args -> {

            // ── Users ─────────────────────────────────────────────────────────
            User admin = new User("Admin User", "admin",
                    encoder.encode("admin123"), User.Role.ADMIN);
            admin.setVerified(true);
            admin.setEmail("admin@localharvestconnect.co.za");
            admin.setProvince("Gauteng");
            userRepo.save(admin);

            User sipho = new User("Sipho Ndlovu", "farmer",
                    encoder.encode("farmer123"), User.Role.FARMER);
            sipho.setVerified(true);
            sipho.setEmail("sipho@farm.co.za");
            sipho.setPhone("+27 71 234 5678");
            sipho.setProvince("Limpopo");
            sipho.setGpsLocation("-23.9045, 29.4686");
            sipho.setIdDocument("8505125XXXXXX");
            userRepo.save(sipho);

            User maria = new User("Maria van der Berg", "maria",
                    encoder.encode("farmer123"), User.Role.FARMER);
            maria.setVerified(false);  // pending verification
            maria.setEmail("maria@farm.co.za");
            maria.setProvince("Western Cape");
            maria.setGpsLocation("-33.9346, 18.8606");
            maria.setIdDocument("7203215XXXXXX");
            userRepo.save(maria);

            User thabo = new User("Thabo Mokoena", "thabo",
                    encoder.encode("farmer123"), User.Role.FARMER);
            thabo.setVerified(false);  // pending verification
            thabo.setEmail("thabo@farm.co.za");
            thabo.setProvince("Free State");
            thabo.setGpsLocation("-29.0852, 26.1596");
            thabo.setIdDocument("9108075XXXXXX");
            userRepo.save(thabo);

            User school = new User("Sunshine Primary School", "school",
                    encoder.encode("school123"), User.Role.BUYER);
            school.setVerified(true);
            school.setEmail("school@sunshine.edu.za");
            school.setProvince("Gauteng");
            school.setOrganisationSize("school");
            userRepo.save(school);

            // ── Produce Listings ──────────────────────────────────────────────
            Produce tomatoes = new Produce();
            tomatoes.setFarmer(sipho);
            tomatoes.setCropName("Organic Tomatoes");
            tomatoes.setCategory("Vegetables");
            tomatoes.setGrade("A");
            tomatoes.setWeightKg(500);
            tomatoes.setQuantityAvailable(500);
            tomatoes.setPricePerKg(new BigDecimal("25.00"));
            tomatoes.setAiSuggestedPrice(new BigDecimal("23.50"));
            tomatoes.setPhotoUrl("https://images.unsplash.com/photo-1561136594-7f68813c4fe0?w=400&fit=crop&auto=format");
            tomatoes.setLocation("Polokwane, Limpopo");
            produceRepo.save(tomatoes);

            Produce spinach = new Produce();
            spinach.setFarmer(maria);
            spinach.setCropName("Fresh Spinach");
            spinach.setCategory("Leafy Greens");
            spinach.setGrade("A");
            spinach.setWeightKg(200);
            spinach.setQuantityAvailable(200);
            spinach.setPricePerKg(new BigDecimal("18.00"));
            spinach.setAiSuggestedPrice(new BigDecimal("19.25"));
            spinach.setPhotoUrl("https://images.unsplash.com/photo-1576045057995-568f588f82fb?w=400&fit=crop&auto=format");
            spinach.setLocation("Mankweng, Limpopo");
            produceRepo.save(spinach);

            Produce corn = new Produce();
            corn.setFarmer(thabo);
            corn.setCropName("Sweet Corn");
            corn.setCategory("Grains");
            corn.setGrade("B");
            corn.setWeightKg(1000);
            corn.setQuantityAvailable(1000);
            corn.setPricePerKg(new BigDecimal("12.00"));
            corn.setAiSuggestedPrice(new BigDecimal("11.80"));
            corn.setPhotoUrl("https://images.unsplash.com/photo-1551754655-cd27e38d2076?w=400&fit=crop&auto=format");
            corn.setLocation("Seshego, Limpopo");
            produceRepo.save(corn);

            Produce butternut = new Produce();
            butternut.setFarmer(sipho);
            butternut.setCropName("Butternut Squash");
            butternut.setCategory("Vegetables");
            butternut.setGrade("A");
            butternut.setWeightKg(300);
            butternut.setQuantityAvailable(300);
            butternut.setPricePerKg(new BigDecimal("22.00"));
            butternut.setAiSuggestedPrice(new BigDecimal("21.34"));
            butternut.setPhotoUrl("https://images.unsplash.com/photo-1570586437263-ab629fccc818?w=400&fit=crop&auto=format");
            butternut.setLocation("Turfloop, Limpopo");
            produceRepo.save(butternut);

            Produce cabbage = new Produce();
            cabbage.setFarmer(maria);
            cabbage.setCropName("Red Cabbage");
            cabbage.setCategory("Vegetables");
            cabbage.setGrade("B");
            cabbage.setWeightKg(150);
            cabbage.setQuantityAvailable(150);
            cabbage.setPricePerKg(new BigDecimal("14.50"));
            cabbage.setAiSuggestedPrice(new BigDecimal("14.07"));
            cabbage.setPhotoUrl("https://images.unsplash.com/photo-1528750717929-32abb73d3bd9?w=400&fit=crop&auto=format");
            cabbage.setLocation("Lebowakgomo, Limpopo");
            produceRepo.save(cabbage);

            // ── Price History (for AI model training data) ────────────────────
            String[][] priceData = {
                {"Organic Tomatoes", "22.50", "25.00", "Limpopo"},
                {"Organic Tomatoes", "21.00", "24.00", "Limpopo"},
                {"Organic Tomatoes", "23.50", "26.00", "Gauteng"},
                {"Fresh Spinach",    "17.50", "18.00", "Limpopo"},
                {"Fresh Spinach",    "16.00", "17.50", "Western Cape"},
                {"Sweet Corn",       "11.50", "12.00", "Free State"},
                {"Sweet Corn",       "10.00", "11.50", "Gauteng"},
                {"Butternut Squash", "20.00", "22.00", "Limpopo"},
                {"Red Cabbage",      "13.00", "14.50", "Limpopo"},
                {"Red Cabbage",      "12.50", "13.00", "Western Cape"},
            };

            for (String[] row : priceData) {
                PriceHistory ph = new PriceHistory(
                    row[0],
                    new BigDecimal(row[1]),
                    new BigDecimal(row[2]),
                    row[3]
                );
                priceHistRepo.save(ph);
            }

            System.out.println("==============================================");
            System.out.println("  Local Harvest Connect — Demo Data Loaded");
            System.out.println("  Login: admin/admin123  farmer/farmer123");
            System.out.println("         school/school123");
            System.out.println("  H2 Console: http://localhost:8080/h2-console");
            System.out.println("==============================================");
        };
    }
}
