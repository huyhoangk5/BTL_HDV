package com.bookshop.gift.config;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.bookshop.gift.entity.Book;
import com.bookshop.gift.entity.GiftPackage;
import com.bookshop.gift.entity.OrderGift;
import com.bookshop.gift.entity.OrderGiftDetail;
import com.bookshop.gift.entity.Payment;
import com.bookshop.gift.entity.User;
import com.bookshop.gift.repository.BookRepository;
import com.bookshop.gift.repository.GiftPackageRepository;
import com.bookshop.gift.repository.OrderGiftRepository;
import com.bookshop.gift.repository.PaymentRepository;
import com.bookshop.gift.repository.UserRepository;

@Component // Bật để thêm dữ liệu mẫu vào database
public class DataInitializer implements CommandLineRunner {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private BookRepository bookRepository;

	@Autowired
	private GiftPackageRepository giftPackageRepository;

	@Autowired
	private OrderGiftRepository orderGiftRepository;

	@Autowired
	private PaymentRepository paymentRepository;

	@Override
	public void run(String... args) throws Exception {
		// Kiểm tra từng bảng và chỉ tạo dữ liệu cho bảng trống
		boolean needsInit = false;
		
		if (userRepository.count() == 0) {
			System.out.println("=== Bảng User trống, cần khởi tạo dữ liệu ===");
			needsInit = true;
		}
		if (bookRepository.count() == 0) {
			System.out.println("=== Bảng Book trống, cần khởi tạo dữ liệu ===");
			needsInit = true;
		}
		if (giftPackageRepository.count() == 0) {
			System.out.println("=== Bảng GiftPackage trống, cần khởi tạo dữ liệu ===");
			needsInit = true;
		}
		
		if (needsInit) {
			initializeData();
		} else {
			System.out.println("=== Tất cả bảng đã có dữ liệu, bỏ qua khởi tạo ===");
		}
	}

	private void initializeData() {
		System.out.println("=== Đang khởi tạo dữ liệu mẫu ===");

		// Tạo Users
		List<User> users = createUsers();
		userRepository.saveAll(users);
		System.out.println("Đã tạo " + users.size() + " người dùng");

		// Tạo Books
		List<Book> books = createBooks();
		bookRepository.saveAll(books);
		System.out.println("Đã tạo " + books.size() + " cuốn sách");

		// Tạo GiftPackages
		List<GiftPackage> giftPackages = createGiftPackages();
		giftPackageRepository.saveAll(giftPackages);
		System.out.println("Đã tạo " + giftPackages.size() + " gói quà");

		// Tạo OrderGifts và Payments mẫu
		if (users.size() > 0 && books.size() > 0 && giftPackages.size() > 0) {
			createSampleOrders(users, books, giftPackages);
			System.out.println("Đã tạo một số đơn hàng mẫu");
		}

		System.out.println("=== Hoàn tất khởi tạo dữ liệu ===");
	}

	private List<User> createUsers() {
		List<User> users = new ArrayList<>();

		users.add(createUser("admin", "admin123", "Nguyễn Văn Admin", "admin@bookshop.com",
				"123 Đường ABC, Quận 1, TP.HCM", "0901234567", "ADMIN"));
		users.add(createUser("user1", "user123", "Trần Thị Hoa", "hoa@email.com",
				"456 Đường XYZ, Quận 2, TP.HCM", "0912345678", "USER"));
		users.add(createUser("user2", "user123", "Lê Văn Nam", "nam@email.com", "789 Đường DEF, Quận 3, TP.HCM",
				"0923456789", "USER"));
		users.add(createUser("user3", "user123", "Phạm Thị Mai", "mai@email.com",
				"321 Đường GHI, Quận 7, TP.HCM", "0934567890", "USER"));
		users.add(createUser("user4", "user123", "Hoàng Văn Đức", "duc@email.com",
				"654 Đường JKL, Quận Bình Thạnh, TP.HCM", "0945678901", "USER"));

		return users;
	}

	private User createUser(String userName, String password, String fullName, String email,
			String address, String phone, String role) {
		User user = new User();
		user.setUserName(userName);
		user.setPassword(password);
		user.setFullName(fullName);
		user.setEmail(email);
		user.setAddress(address);
		user.setPhone(phone);
		user.setRole(role);
		return user;
	}

	private List<Book> createBooks() {
		List<Book> books = new ArrayList<>();

		books.add(createBook("Đắc Nhân Tâm", "Dale Carnegie", "Kỹ năng sống", new BigDecimal("89000"), 100,
				"Cuốn sách nổi tiếng về nghệ thuật ứng xử và thu phục lòng người.",
				"https://baocantho.com.vn/image/news/2017/20170107/fckimage/40361498129094_102.jpg",
				new BigDecimal("4.8")));

		books.add(createBook("Nhà Giả Kim", "Paulo Coelho", "Tiểu thuyết", new BigDecimal("120000"), 80,
				"Câu chuyện về hành trình tìm kiếm kho báu và ý nghĩa cuộc sống.",
				"https://images.unsplash.com/photo-1543002588-bfa74002ed7e?w=400", new BigDecimal("4.9")));

		books.add(createBook("Tôi Tài Giỏi, Bạn Cũng Thế", "Adam Khoo", "Phát triển bản thân", new BigDecimal("150000"),
				120, "Phương pháp học tập hiệu quả và phát triển tư duy.",
				"https://images.unsplash.com/photo-1481627834876-b7833e8f5570?w=400", new BigDecimal("4.7")));

		books.add(createBook("Sapiens: Lược Sử Loài Người", "Yuval Noah Harari", "Lịch sử", new BigDecimal("250000"),
				60, "Cuốn sách về lịch sử tiến hóa của loài người.",
				"https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400", new BigDecimal("4.8")));

		books.add(createBook("Tư Duy Nhanh và Chậm", "Daniel Kahneman", "Tâm lý học", new BigDecimal("220000"), 70,
				"Khám phá về hai hệ thống tư duy của con người.",
				"https://images.unsplash.com/photo-1512820790803-83ca734da794?w=400", new BigDecimal("4.6")));

		books.add(createBook("Hành Trình Về Phương Đông", "Baird T. Spalding", "Tâm linh", new BigDecimal("180000"), 90,
				"Câu chuyện về hành trình khám phá tâm linh phương Đông.",
				"https://images.unsplash.com/photo-1516979187457-637abb4f9353?w=400", new BigDecimal("4.5")));

		books.add(createBook("Dế Mèn Phiêu Lưu Ký", "Tô Hoài", "Văn học thiếu nhi", new BigDecimal("75000"), 150,
				"Tác phẩm văn học thiếu nhi kinh điển của Việt Nam.",
				"https://images.unsplash.com/photo-1532012197267-da84d127e765?w=400", new BigDecimal("4.9")));

		books.add(createBook("Số Đỏ", "Vũ Trọng Phụng", "Văn học", new BigDecimal("95000"), 110,
				"Tiểu thuyết châm biếm nổi tiếng của văn học Việt Nam.",
				"https://images.unsplash.com/photo-1512820790803-83ca734da794?w=400", new BigDecimal("4.7")));

		books.add(createBook("Clean Code", "Robert C. Martin", "Công nghệ", new BigDecimal("350000"), 50,
				"Hướng dẫn viết code sạch và dễ bảo trì.",
				"https://images.unsplash.com/photo-1551033406-611cf9a28f61?w=400", new BigDecimal("4.8")));

		books.add(createBook("Design Patterns", "Gang of Four", "Công nghệ", new BigDecimal("400000"), 45,
				"Các mẫu thiết kế trong lập trình hướng đối tượng.",
				"https://images.unsplash.com/photo-1551033406-611cf9a28f61?w=400", new BigDecimal("4.9")));

		books.add(createBook("Harry Potter và Hòn Đá Phù Thủy", "J.K. Rowling", "Fantasy", new BigDecimal("200000"),
				200, "Cuốn đầu tiên trong series Harry Potter nổi tiếng.",
				"https://images.unsplash.com/photo-1532012197267-da84d127e765?w=400", new BigDecimal("5.0")));

		books.add(createBook("Chúa Tể Những Chiếc Nhẫn", "J.R.R. Tolkien", "Fantasy", new BigDecimal("280000"), 75,
				"Bộ tiểu thuyết fantasy kinh điển.",
				"https://images.unsplash.com/photo-1532012197267-da84d127e765?w=400", new BigDecimal("4.9")));

		return books;
	}

	private Book createBook(String title, String author, String category, BigDecimal price, Integer stock,
			String description, String coverImageURL, BigDecimal rating) {
		Book book = new Book();
		book.setTitle(title);
		book.setAuthor(author);
		book.setCategory(category);
		book.setPrice(price);
		book.setStock(stock);
		book.setDescription(description);
		book.setCoverImageURL(coverImageURL);
		book.setRating(rating);
		return book;
	}

	private List<GiftPackage> createGiftPackages() {
		List<GiftPackage> packages = new ArrayList<>();

		packages.add(createGiftPackage("Gói Quà Cơ Bản", "Hộp giấy màu nâu", "Thiệp đơn giản", "Giấy gói màu đỏ",
				"Gói quà cơ bản với hộp giấy và thiệp chúc mừng đơn giản.", new BigDecimal("50000"),
				"https://images.unsplash.com/photo-1606092195730-5d7b9af1efc5?w=400"));

		packages.add(createGiftPackage("Gói Quà Cao Cấp", "Hộp gỗ sang trọng", "Thiệp có hình 3D", "Giấy gói lụa",
				"Gói quà cao cấp với hộp gỗ và thiệp 3D đẹp mắt.", new BigDecimal("150000"),
				"https://images.unsplash.com/photo-1606092195730-5d7b9af1efc5?w=400"));

		packages.add(createGiftPackage("Gói Quà Premium", "Hộp kim loại mạ vàng", "Thiệp có nhạc", "Giấy gói satin",
				"Gói quà premium với hộp kim loại mạ vàng và thiệp có nhạc.", new BigDecimal("300000"),
				"https://images.unsplash.com/photo-1606092195730-5d7b9af1efc5?w=400"));

		packages.add(createGiftPackage("Gói Quà Sinh Nhật", "Hộp giấy nhiều màu", "Thiệp sinh nhật",
				"Giấy gói có hoa văn", "Gói quà đặc biệt dành cho sinh nhật với thiết kế vui tươi.",
				new BigDecimal("80000"), "https://images.unsplash.com/photo-1606092195730-5d7b9af1efc5?w=400"));

		packages.add(createGiftPackage("Gói Quà Tình Yêu", "Hộp hình trái tim", "Thiệp tình yêu", "Giấy gói màu hồng",
				"Gói quà lãng mạn với hộp hình trái tim và thiệp tình yêu.", new BigDecimal("120000"),
				"https://images.unsplash.com/photo-1606092195730-5d7b9af1efc5?w=400"));

		packages.add(createGiftPackage("Gói Quà Kỷ Niệm", "Hộp gỗ có khắc tên", "Thiệp kỷ niệm", "Giấy gói vintage",
				"Gói quà kỷ niệm với hộp gỗ có thể khắc tên người nhận.", new BigDecimal("200000"),
				"https://images.unsplash.com/photo-1606092195730-5d7b9af1efc5?w=400"));

		return packages;
	}

	private GiftPackage createGiftPackage(String packageName, String giftBox, String greetingCard, String paperType,
			String description, BigDecimal packageFee, String imageURL) {
		GiftPackage giftPackage = new GiftPackage();
		giftPackage.setPackageName(packageName);
		giftPackage.setGiftBox(giftBox);
		giftPackage.setGreetingCard(greetingCard);
		giftPackage.setPaperType(paperType);
		giftPackage.setDescription(description);
		giftPackage.setPackageFee(packageFee);
		giftPackage.setImageURL(imageURL);
		return giftPackage;
	}

	private void createSampleOrders(List<User> users, List<Book> books, List<GiftPackage> giftPackages) {
		if (users.size() < 2 || books.size() < 3 || giftPackages.size() < 2) {
			return;
		}

		// Order 1: Đã thanh toán
		OrderGift order1 = createOrder(users.get(1), "Nguyễn Thị Lan", "0987654321",
				"123 Đường Nguyễn Huệ, Quận 1, TP.HCM", "Chúc mừng sinh nhật! Chúc bạn luôn vui vẻ và hạnh phúc!",
				giftPackages.get(0), LocalDateTime.now().plusDays(3), "STANDARD", new BigDecimal("50000"),
				new BigDecimal("30000"), "CONFIRMED", LocalDateTime.now().minusDays(2),
				LocalDateTime.now().minusDays(1), "CREDIT_CARD", "TXN-001-ABC123");

		OrderGiftDetail detail1_1 = new OrderGiftDetail(order1, books.get(0), 1, books.get(0).getPrice(),
				books.get(0).getPrice().multiply(new BigDecimal("1")));
		OrderGiftDetail detail1_2 = new OrderGiftDetail(order1, books.get(1), 1, books.get(1).getPrice(),
				books.get(1).getPrice().multiply(new BigDecimal("1")));
		order1.addOrderGiftDetail(detail1_1);
		order1.addOrderGiftDetail(detail1_2);
		order1.setTotalAmount(calculateTotal(order1));
		orderGiftRepository.save(order1);

		Payment payment1 = new Payment();
		payment1.setOrderGift(order1);
		payment1.setOrderId(order1.getOrderGiftId());
		payment1.setTransactionId("TXN-001-ABC123");
		payment1.setPaymentMethod("CREDIT_CARD");
		payment1.setStatus("COMPLETED");
		payment1.setCreateAt(LocalDateTime.now().minusDays(2));
		payment1.setPaidAt(LocalDateTime.now().minusDays(1));
		paymentRepository.save(payment1);

		// Order 2: Đang chờ thanh toán
		OrderGift order2 = createOrder(users.get(2), "Trần Văn Minh", "0976543210", "456 Đường Lê Lợi, Quận 3, TP.HCM",
				"Cảm ơn bạn đã giúp đỡ tôi!", giftPackages.get(1), LocalDateTime.now().plusDays(5), "EXPRESS",
				new BigDecimal("150000"), new BigDecimal("50000"), "PENDING", LocalDateTime.now().minusDays(1), null,
				null, null);

		OrderGiftDetail detail2_1 = new OrderGiftDetail(order2, books.get(2), 2, books.get(2).getPrice(),
				books.get(2).getPrice().multiply(new BigDecimal("2")));
		order2.addOrderGiftDetail(detail2_1);
		order2.setTotalAmount(calculateTotal(order2));
		orderGiftRepository.save(order2);

		// Order 3: Đang giao hàng
		OrderGift order3 = createOrder(users.get(3), "Lê Thị Hương", "0965432109", "789 Đường Pasteur, Quận 3, TP.HCM",
				"Chúc mừng ngày tốt nghiệp!", giftPackages.get(2), LocalDateTime.now().plusDays(2), "SAME_DAY",
				new BigDecimal("300000"), new BigDecimal("80000"), "SHIPPING", LocalDateTime.now().minusDays(3),
				LocalDateTime.now().minusDays(2), "BANK_TRANSFER", "TXN-002-DEF456");

		OrderGiftDetail detail3_1 = new OrderGiftDetail(order3, books.get(3), 1, books.get(3).getPrice(),
				books.get(3).getPrice().multiply(new BigDecimal("1")));
		OrderGiftDetail detail3_2 = new OrderGiftDetail(order3, books.get(4), 1, books.get(4).getPrice(),
				books.get(4).getPrice().multiply(new BigDecimal("1")));
		order3.addOrderGiftDetail(detail3_1);
		order3.addOrderGiftDetail(detail3_2);
		order3.setTotalAmount(calculateTotal(order3));
		orderGiftRepository.save(order3);

		Payment payment3 = new Payment();
		payment3.setOrderGift(order3);
		payment3.setOrderId(order3.getOrderGiftId());
		payment3.setTransactionId("TXN-002-DEF456");
		payment3.setPaymentMethod("BANK_TRANSFER");
		payment3.setStatus("COMPLETED");
		payment3.setCreateAt(LocalDateTime.now().minusDays(3));
		payment3.setPaidAt(LocalDateTime.now().minusDays(2));
		paymentRepository.save(payment3);
	}

	private OrderGift createOrder(User user, String recipientName, String recipientPhone, String recipientAddress,
			String message, GiftPackage giftPackage, LocalDateTime deliveryDate, String deliveryMethod,
			BigDecimal giftWrapFee, BigDecimal shippingFee, String status, LocalDateTime createAt, LocalDateTime paidAt,
			String paymentMethod, String transactionId) {
		OrderGift order = new OrderGift();
		order.setUser(user);
		order.setRecipientName(recipientName);
		order.setRecipientPhone(recipientPhone);
		order.setRecipientAddress(recipientAddress);
		order.setMessage(message);
		order.setGiftPackage(giftPackage);
		order.setDeliveryDate(deliveryDate);
		order.setDeliveryMethod(deliveryMethod);
		order.setGiftWrapFee(giftWrapFee);
		order.setShippingFee(shippingFee);
		order.setStatus(status);
		order.setCreateAt(createAt);
		order.setPaidAt(paidAt);
		order.setPaymentMethod(paymentMethod);
		order.setTransactionId(transactionId);
		return order;
	}

	private BigDecimal calculateTotal(OrderGift order) {
		BigDecimal itemsTotal = order.getOrderGiftDetails().stream().map(OrderGiftDetail::getSubtotal)
				.reduce(BigDecimal.ZERO, BigDecimal::add);

		BigDecimal giftWrapFee = order.getGiftWrapFee() != null ? order.getGiftWrapFee() : BigDecimal.ZERO;
		BigDecimal shippingFee = order.getShippingFee() != null ? order.getShippingFee() : BigDecimal.ZERO;

		return itemsTotal.add(giftWrapFee).add(shippingFee);
	}
}

