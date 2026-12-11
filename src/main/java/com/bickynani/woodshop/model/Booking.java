package com.bickynani.woodshop.model;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Entity @Table(name="bookings")
public class Booking {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String productName;
 @Column(nullable=false) private Integer price;
 @Column(nullable=false) private String customerName;
 @Column(nullable=false) private String email;
 @Column(nullable=false) private String phone;
 @Column(nullable=false) private LocalDate bookingDate;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="user_id") private User user;
 private LocalDateTime createdAt=LocalDateTime.now();
 public Long getId(){return id;} public String getProductName(){return productName;} public void setProductName(String v){productName=v;}
 public Integer getPrice(){return price;} public void setPrice(Integer v){price=v;}
 public String getCustomerName(){return customerName;} public void setCustomerName(String v){customerName=v;}
 public String getEmail(){return email;} public void setEmail(String v){email=v;}
 public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
 public LocalDate getBookingDate(){return bookingDate;} public void setBookingDate(LocalDate v){bookingDate=v;}
 public User getUser(){return user;} public void setUser(User v){user=v;}
 public LocalDateTime getCreatedAt(){return createdAt;}
}
