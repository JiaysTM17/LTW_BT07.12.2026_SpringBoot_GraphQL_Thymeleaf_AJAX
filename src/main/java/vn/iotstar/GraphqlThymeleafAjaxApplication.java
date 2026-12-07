package vn.iotstar;

import java.util.Date;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

@SpringBootApplication
public class GraphqlThymeleafAjaxApplication {

    public static void main(String[] args) {
        SpringApplication.run(GraphqlThymeleafAjaxApplication.class, args);
    }

    @Bean
    CommandLineRunner seedData(CategoryRepository categoryRepo, ProductRepository productRepo) {
        return args -> {
            if (categoryRepo.count() == 0) {
                Category c1 = categoryRepo.save(new Category(null, "Laptop & Ultrabook", "laptop.png", null));
                Category c2 = categoryRepo.save(new Category(null, "Smartphone & Tablet", "phone.png", null));
                Category c3 = categoryRepo.save(new Category(null, "Phụ kiện & Audio", "audio.png", null));
                Category c4 = categoryRepo.save(new Category(null, "Thiết bị văn phòng", "office.png", null));
                Category c5 = categoryRepo.save(new Category(null, "Màn hình & Gaming", "monitor.png", null));
                Category c6 = categoryRepo.save(new Category(null, "Thiết bị mạng", "network.png", null));

                if (productRepo.count() == 0) {
                    Date now = new Date();
                    productRepo.save(new Product(null, "Chuột Logitech MX Master 3S", 40, 2390000, "mx3s.jpg",
                            "Chuột không dây ergonomic, cảm biến 8000 DPI", 0.0, now, (short) 1, c3));
                    productRepo.save(new Product(null, "Router Wi-Fi 6 TP-Link AX55", 22, 1890000, "ax55.jpg",
                            "Băng tần kép AX3000, phủ sóng rộng", 5.0, now, (short) 1, c6));
                    productRepo.save(new Product(null, "Bàn phím cơ Keychron K2 Pro", 35, 2150000, "k2pro.jpg",
                            "Hỗ trợ QMK/VIA, Bluetooth 5.1, Hot-swap", 10.0, now, (short) 1, c3));
                    productRepo.save(new Product(null, "Tai nghe Sony WH-1000XM5", 30, 7490000, "xm5.jpg",
                            "Chống ồn chủ động hàng đầu, pin 30 giờ", 12.0, now, (short) 1, c3));
                    productRepo.save(new Product(null, "Màn hình Dell UltraSharp U2723QE", 12, 13900000, "u2723qe.jpg",
                            "27 inch 4K IPS Black, USB-C Hub 90W", 5.0, now, (short) 1, c5));
                    productRepo.save(new Product(null, "iPad Air M2 11 inch WiFi", 20, 16990000, "ipadair.jpg",
                            "Chip Apple M2, màn hình Liquid Retina", 4.0, now, (short) 1, c2));
                    productRepo.save(new Product(null, "MacBook Air M3 13 inch", 15, 27990000, "mba-m3.jpg",
                            "Chip Apple M3, 8GB RAM, 256GB SSD", 5.0, now, (short) 1, c1));
                    productRepo.save(new Product(null, "Samsung Galaxy S24 Ultra", 18, 28990000, "s24u.jpg",
                            "Snapdragon 8 Gen 3, S-Pen, Galaxy AI", 8.0, now, (short) 1, c2));
                    productRepo.save(new Product(null, "iPhone 16 Pro Max 256GB", 25, 32990000, "ip16pm.jpg",
                            "Chip A18 Pro, Camera 48MP, Titan tự nhiên", 3.0, now, (short) 1, c2));
                    productRepo.save(new Product(null, "Dell XPS 13 9340", 8, 34500000, "xps13.jpg",
                            "Intel Core Ultra 7, 16GB RAM, OLED 3K", 10.0, now, (short) 1, c1));
                    productRepo.save(new Product(null, "Máy in laser HP LaserJet M211d", 14, 3850000, "hp211d.jpg",
                            "In 2 mặt tự động, tốc độ 29 trang/phút", 0.0, now, (short) 1, c4));
                }
            }
        };
    }
}
