package com.bookshop.gift.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "gift_package")
public class GiftPackage {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "gift_packageid")
	private Long giftPackageId;

	@Column(name = "package_name", nullable = false)
	private String packageName;

	@Column(name = "gift_box")
	private String giftBox;

	@Column(name = "greeting_card")
	private String greetingCard;

	@Column(name = "paper_type")
	private String paperType;

	@Column(columnDefinition = "TEXT")
	private String description;

	@Column(name = "package_fee", precision = 10, scale = 2)
	private BigDecimal packageFee;

	@Column(name = "imageurl")
	private String imageURL;

	// Constructors
	public GiftPackage() {
	}

	public GiftPackage(Long giftPackageId, String packageName, String giftBox, String greetingCard, String paperType,
			String description, BigDecimal packageFee, String imageURL) {
		this.giftPackageId = giftPackageId;
		this.packageName = packageName;
		this.giftBox = giftBox;
		this.greetingCard = greetingCard;
		this.paperType = paperType;
		this.description = description;
		this.packageFee = packageFee;
		this.imageURL = imageURL;
	}

	// Getters and Setters
	public Long getGiftPackageId() {
		return giftPackageId;
	}

	public void setGiftPackageId(Long giftPackageId) {
		this.giftPackageId = giftPackageId;
	}

	public String getPackageName() {
		return packageName;
	}

	public void setPackageName(String packageName) {
		this.packageName = packageName;
	}

	public String getGiftBox() {
		return giftBox;
	}

	public void setGiftBox(String giftBox) {
		this.giftBox = giftBox;
	}

	public String getGreetingCard() {
		return greetingCard;
	}

	public void setGreetingCard(String greetingCard) {
		this.greetingCard = greetingCard;
	}

	public String getPaperType() {
		return paperType;
	}

	public void setPaperType(String paperType) {
		this.paperType = paperType;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public BigDecimal getPackageFee() {
		return packageFee;
	}

	public void setPackageFee(BigDecimal packageFee) {
		this.packageFee = packageFee;
	}

	public String getImageURL() {
		return imageURL;
	}

	public void setImageURL(String imageURL) {
		this.imageURL = imageURL;
	}
}
