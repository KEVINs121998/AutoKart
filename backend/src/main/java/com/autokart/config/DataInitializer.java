package com.autokart.config;

import com.autokart.entity.Car;
import com.autokart.entity.User;
import com.autokart.enums.Role;
import com.autokart.repository.CarRepository;
import com.autokart.repository.UserRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements ApplicationRunner {

    private final CarRepository carRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.name}")
    private String adminName;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    public DataInitializer(
            CarRepository carRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.carRepository = carRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments arguments) {
        if (carRepository.count() == 0) {
            carRepository.saveAll(defaultCars());
        }
        createAdminIfConfigured();
    }

    private void createAdminIfConfigured() {
        if (adminEmail.isBlank() || adminPassword.isBlank()
                || userRepository.existsByEmailIgnoreCase(adminEmail.trim())) {
            return;
        }

        String name = adminName.isBlank() ? "AutoKart Admin" : adminName.trim();
        User admin = new User(
                name,
                adminEmail.trim().toLowerCase(Locale.ROOT),
                passwordEncoder.encode(adminPassword),
                null,
                null,
                null,
                Role.ADMIN
        );
        userRepository.save(admin);
    }

    private List<Car> defaultCars() {
        List<Car> cars = new ArrayList<>();
        cars.add(car("Maruti Swift", 2021, 625000, 32000, "1st Owner", "Good", "Manual", "Petrol",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Maruti%20Suzuki%20Swift%202092.JPG",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Maruti%20Suzuki%20Swift%202093.JPG",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Maruti%20Suzuki%20Swift%202098.JPG",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Maruti%20Suzuki%20Swift%204456.JPG"));
        cars.add(car("Hyundai Creta", 2020, 1150000, 45000, "1st Owner", "Good", "Manual", "Diesel",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Hyundai%20Creta%201.5%20GLS%202022%20%281%29.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Hyundai%20Creta%201.5%20GLS%202022%20%282%29.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Hyundai%20Creta%201.5%20GLS%202022%20%284%29.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/2022%20Hyundai%20Creta%20SE.jpg"));
        cars.add(car("Tata Nexon", 2022, 875000, 21000, "1st Owner", "Accidental", "Manual", "Petrol",
                "https://commons.wikimedia.org/wiki/Special:FilePath/2023%20Tata%20Nexon%20XZA%2B%20front%20view.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/2023%20Tata%20Nexon%20XZA%2B%20rear%20view.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Tata%20Nexon%202023%20Rear%20View%202.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Tata%20Nexon%20Blue%20Dual%20Tone.jpg"));
        cars.add(car("Honda City", 2019, 925000, 52000, "2nd Owner", "Good", "Automatic", "Petrol",
                "https://commons.wikimedia.org/wiki/Special:FilePath/2022%20Honda%20City%20ZX%20i-VTEC%20%28India%29%20front%20view.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/2022%20Honda%20City%20ZX%20i-VTEC%20%28India%29%20rear%20view.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/2022%20Honda%20City%201.5%20GN2%20%2820220317%29%2002.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Honda%20City%201.5%20S%202022%20%281%29.jpg"));
        cars.add(car("Toyota Innova", 2019, 1650000, 68000, "1st Owner", "Good", "Manual", "Diesel",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Toyota%20Innova%20Crysta.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Toyota%20Innova%20Crysta%20front.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Toyota%20Innova%20Crysta%20rear.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Toyota%20Innova%20Crysta%20side.jpg"));
        cars.add(car("Kia Seltos", 2021, 1125000, 28000, "1st Owner", "Flooded", "Automatic", "Diesel",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Kia%20Seltos%20car%20Htx%20model.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Kia%20Seltos%202024.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Kia%20Seltos%202024%204.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Kia%20Seltos%20X-line.jpg"));
        cars.add(car("Mahindra XUV700", 2022, 1850000, 24000, "1st Owner", "Good", "Automatic", "Diesel",
                "https://commons.wikimedia.org/wiki/Special:FilePath/2021%20Mahindra%20XUV700%202.2%20AX7%20%28India%29%20front%20view.png",
                "https://commons.wikimedia.org/wiki/Special:FilePath/2021%20Mahindra%20XUV700%202.2%20AX7%20%28India%29%20rear%20view.png",
                "https://commons.wikimedia.org/wiki/Special:FilePath/2023%20Mahindra%20XUV700%20AX7L%20front.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/2023%20Mahindra%20XUV700%20AX7L%20rear.jpg"));
        cars.add(car("Volkswagen Polo", 2020, 650000, 35000, "2nd Owner", "Accidental", "Manual", "Petrol",
                "https://commons.wikimedia.org/wiki/Special:FilePath/2020%20Volkswagen%20Polo%20GT%20TSI%20%28India%29%20front%20view.png",
                "https://commons.wikimedia.org/wiki/Special:FilePath/2021%20Volkswagen%20Polo%20Mk5%20brown%20front%20view%20in%20Brunei.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/2021%20Volkswagen%20Polo%20Mk5%20brown%20rear%20view%20in%20Brunei.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Volkswagen%20Polo%20GT%20TSI%20in%20rain%20on%20an%20Indian%20street.jpg"));
        cars.add(car("Hyundai i20", 2021, 725000, 29000, "1st Owner", "Good", "Manual", "Petrol",
                "https://commons.wikimedia.org/wiki/Special:FilePath/2020%20Hyundai%20i20%201.5%20Asta%20%28O%29%20Diesel%20%28India%29%20front%20view.png",
                "https://commons.wikimedia.org/wiki/Special:FilePath/2020%20Hyundai%20i20%201.5%20Asta%20%28O%29%20Diesel%20%28India%29%20rear%20view.png",
                "https://commons.wikimedia.org/wiki/Special:FilePath/2021%20Hyundai%20i20%20N%20Line%20%28BI3%3B%20India%29%20front%20view.png",
                "https://commons.wikimedia.org/wiki/Special:FilePath/2022%20Hyundai%20i20.jpg"));
        cars.add(car("Maruti Baleno", 2022, 780000, 18000, "1st Owner", "Good", "Automatic", "Petrol",
                "https://commons.wikimedia.org/wiki/Special:FilePath/2022%20Maruti%20Suzuki%20Baleno%20Alpha%20%28India%29%20front%20view%2002.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/2022%20Maruti%20Suzuki%20Baleno%20Alpha%20%28India%29%20front%20view.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/2022%20Maruti%20Suzuki%20Baleno%20Alpha%20%28India%29%20rear%20view.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/2022%20Suzuki%20Baleno%2C%20South%20Surabaya.jpg"));
        cars.add(car("Tata Harrier", 2020, 1325000, 41000, "1st Owner", "Good", "Manual", "Diesel",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Tata%20H5X%20concept%20for%20the%20production%20Harrier%20model%20at%20GIMS%202018%20%28Ank%20Kumar%29%2001.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Tata%20H5X%20concept%20for%20the%20production%20Harrier%20model%20at%20GIMS%202018%20%28Ank%20Kumar%29%2003.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Tata%20H5X%20concept%20for%20the%20production%20Harrier%20model%20at%20GIMS%202018%20%28Ank%20Kumar%29%2007.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Tata%20H5X%20concept%20for%20the%20production%20Harrier%20model%20at%20GIMS%202018%20%28Ank%20Kumar%29%2008.jpg"));
        cars.add(car("MG Hector", 2021, 1425000, 33000, "2nd Owner", "Good", "Automatic", "Diesel",
                "https://commons.wikimedia.org/wiki/Special:FilePath/MG%20Hector%20Diesel%20%28India%29%20front%20view.png",
                "https://commons.wikimedia.org/wiki/Special:FilePath/2019%20MG%20Hector%20at%20the%20MG%20Motor%20India%20manufacturing%20plant%20in%20Halol%2C%20Gujarat.png",
                "https://commons.wikimedia.org/wiki/Special:FilePath/MG%28Morris%20Garages%29%20Hector%20SUV%20in%20Jamshedpur%2C%20Jharkhand%2C%20India%20%28Ank%20Kumar%2C%20Infosys%20Limited%29%29%2001.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/MG%28Morris%20Garages%29%20Hector%20SUV%20in%20Jamshedpur%2C%20Jharkhand%2C%20India%20%28Ank%20Kumar%2C%20Infosys%20Limited%29%29%2002.jpg"));
        cars.add(car("Honda Amaze", 2019, 625000, 48000, "2nd Owner", "Accidental", "Manual", "Petrol",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Honda%20Amaze%20front%20view.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Honda%20Amaze%20India%20Side%20View.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Honda%20Amaze%202018%20%28rear%29%20in%20Uttar%20Pradesh.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Honda%20Amaze%20VX%20India%20%28cropped%29.jpg"));
        cars.add(car("Maruti Brezza", 2022, 925000, 22000, "1st Owner", "Good", "Manual", "Petrol",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Maruti%20Suzuki%20Brezza.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Maruti%20Suzuki%20Brezza%20-%20front.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/2022%20Maruti%20Suzuki%20Vitara%20Brezza%201.5%20ZXi%2B%20%28India%29%20front%20view.png",
                "https://commons.wikimedia.org/wiki/Special:FilePath/2021%20Maruti%20Suzuki%20Vitara%20Brezza%20VXI.jpg"));
        cars.add(car("Kia Sonet", 2021, 875000, 31000, "1st Owner", "Good", "Automatic", "Petrol",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Kia%20Sonet%201.5%20EX%202021%20%2854309217638%29.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Kia%20Sonet%201.5%20EX%202022.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Kia%20Sonet%201.5%20EX%202023%20%2854213125624%29.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Kia%20Sonet%20QY%20FL%201.5%20EX%20Imperial%20Blue%20-%20front.jpg"));
        cars.add(car("Toyota Fortuner", 2018, 2450000, 72000, "2nd Owner", "Good", "Automatic", "Diesel",
                "https://commons.wikimedia.org/wiki/Special:FilePath/2008-2010%20Toyota%20Fortuner%2C%20first%20generation%2C%20front%20view.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Toyota%20Fortuner%20%28first%20generation%29%20%28rear%29%2C%20Serdang.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Toyota%20Fortuner%20pre-facelift.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Toyota%20Fortuner%20TGN61%20FL1%202.7%20G%204x2%20Attitude%20Black%20Mica.jpg"));
        cars.add(car("Renault Kwid", 2020, 425000, 27000, "1st Owner", "Flooded", "Manual", "Petrol",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Renault%20Kwid%20%28front%29.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Renault%20Kwid%20%28rear%29.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Renault%20KWID%20RXT%28O%29.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Renault%20Kwid%202017%20in%20Montevideo%20%28front%29.jpg"));
        cars.add(car("Skoda Slavia", 2022, 1185000, 19000, "1st Owner", "Good", "Automatic", "Petrol",
                "https://commons.wikimedia.org/wiki/Special:FilePath/2021%20%C5%A0koda%20Slavia%201.5%20TSI%20Style%20%28India%29%20front%20view.png",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Skoda%20Slavia%20Side%20view.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/IN%20Mumbai%200906%20%2884%29%20%2817256087015%29.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/India%20Adventure%20-%20Rajasthan%20%2811753090444%29.jpg"));
        cars.add(car("Mahindra Thar", 2021, 1375000, 26000, "1st Owner", "Good", "Manual", "Diesel",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Mahindra%20Thar.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Mahindra%20Thar%20-%20panoramio%20%281%29.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Mahindra%20Thar%20in%20dark%20red.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Mahindra%20Thar%20in%20maroon%2C%20rear%20right.jpg"));
        cars.add(car("Ford EcoSport", 2019, 575000, 55000, "2nd Owner", "Accidental", "Manual", "Petrol",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Ford%20EcoSport%20%28front%29.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Ford%20EcoSport%20%28rear%29.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Ford%20EcoSport%20%28side%29.jpg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Ford%20EcoSport%201.5%20TDCi%20SE%202019.jpg"));
        return cars;
    }

    private Car car(
            String name, int year, int price, int km, String owner,
            String condition, String transmission, String fuelType, String... imageUrls) {
        return new Car(name, year, BigDecimal.valueOf(price), km, owner, condition,
                transmission, fuelType, List.of(imageUrls));
    }
}
