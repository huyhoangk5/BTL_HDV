package com.example.BankService.config;

import com.example.BankService.Entity.BankDiscount;
import com.example.BankService.Repository.BankDiscountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initBankData(BankDiscountRepository repository) {
        return args -> {
            // Kiểm tra nếu đã có dữ liệu thì không thêm nữa
            if (repository.count() > 0) {
                System.out.println("✅ Bank discounts đã có dữ liệu, bỏ qua khởi tạo");
                return;
            }

            System.out.println("🏦 Đang khởi tạo dữ liệu bank discounts...");

            // Thêm các ngân hàng với % giảm giá
            BankDiscount vietcombank = new BankDiscount();
            vietcombank.setBankName("VIETCOMBANK");
            vietcombank.setDiscountPercent(5.0);
            repository.save(vietcombank);

            BankDiscount techcombank = new BankDiscount();
            techcombank.setBankName("TECHCOMBANK");
            techcombank.setDiscountPercent(7.0);
            repository.save(techcombank);

            BankDiscount bidv = new BankDiscount();
            bidv.setBankName("BIDV");
            bidv.setDiscountPercent(4.0);
            repository.save(bidv);

            BankDiscount vietinbank = new BankDiscount();
            vietinbank.setBankName("VIETINBANK");
            vietinbank.setDiscountPercent(6.0);
            repository.save(vietinbank);

            BankDiscount mbbank = new BankDiscount();
            mbbank.setBankName("MBBANK");
            mbbank.setDiscountPercent(8.0);
            repository.save(mbbank);

            BankDiscount acb = new BankDiscount();
            acb.setBankName("ACB");
            acb.setDiscountPercent(5.5);
            repository.save(acb);

            BankDiscount vpbank = new BankDiscount();
            vpbank.setBankName("VPBANK");
            vpbank.setDiscountPercent(6.5);
            repository.save(vpbank);

            BankDiscount sacombank = new BankDiscount();
            sacombank.setBankName("SACOMBANK");
            sacombank.setDiscountPercent(4.5);
            repository.save(sacombank);

            System.out.println("✅ Đã khởi tạo " + repository.count() + " bank discounts");
        };
    }
}
