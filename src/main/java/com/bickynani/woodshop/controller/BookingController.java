package com.bickynani.woodshop.controller;
import com.bickynani.woodshop.model.*;
import com.bickynani.woodshop.repository.*;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.*;
@RestController @RequestMapping("/api/bookings")
public class BookingController {
 private final BookingRepository bookings; private final UserRepository users;
 public BookingController(BookingRepository b,UserRepository u){bookings=b;users=u;}
 public record BookingRequest(@NotBlank String productName,@Min(2000) @Max(10000) Integer price,@NotBlank String customerName,@NotBlank @Email String email,@NotBlank @Pattern(regexp="[0-9+() -]{10,15}") String phone,@NotNull @FutureOrPresent LocalDate bookingDate){}
 @PostMapping public ResponseEntity<?> create(@Valid @RequestBody BookingRequest req,HttpSession session){
  Object uid=session.getAttribute("userId"); if(uid==null)return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("success",false,"message","Please login before booking."));
  Booking b=new Booking(); b.setProductName(req.productName()); b.setPrice(req.price()); b.setCustomerName(req.customerName().trim()); b.setEmail(req.email().trim()); b.setPhone(req.phone()); b.setBookingDate(req.bookingDate()); b.setUser(users.findById((Long)uid).orElseThrow());
  bookings.save(b); return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("success",true,"message","Booking confirmed successfully.","bookingId",b.getId()));
 }
 @GetMapping public ResponseEntity<?> mine(HttpSession session){
  Object uid=session.getAttribute("userId"); if(uid==null)return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("success",false,"message","Please login."));
  List<Map<String,Object>> result=bookings.findByUserIdOrderByCreatedAtDesc((Long)uid).stream().map(b->Map.<String,Object>of("id",b.getId(),"productName",b.getProductName(),"price",b.getPrice(),"customerName",b.getCustomerName(),"bookingDate",b.getBookingDate())).toList();
  return ResponseEntity.ok(Map.of("success",true,"bookings",result));
 }
}
