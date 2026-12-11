package com.bickynani.woodshop.controller;
import com.bickynani.woodshop.model.User;
import com.bickynani.woodshop.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final UserRepository users; private final PasswordEncoder encoder;
 public AuthController(UserRepository users, PasswordEncoder encoder){this.users=users;this.encoder=encoder;}
 public record RegisterRequest(@NotBlank @Size(max=100) String fullName,@NotBlank @Email @Size(max=160) String email,@NotBlank @Size(min=6,max=72) String password){}
 public record LoginRequest(@NotBlank @Email String email,@NotBlank String password){}
 @PostMapping("/register") public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req, HttpSession session){
  String email=req.email().trim().toLowerCase();
  if(users.existsByEmailIgnoreCase(email)) return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("success",false,"message","This email is already registered. Please login."));
  User u=new User(); u.setFullName(req.fullName().trim()); u.setEmail(email); u.setPassword(encoder.encode(req.password()));
  users.save(u); session.setAttribute("userId",u.getId()); session.setAttribute("userName",u.getFullName());
  return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("success",true,"message","Account created successfully.","name",u.getFullName()));
 }
 @PostMapping("/login") public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req,HttpSession session){
  User u=users.findByEmailIgnoreCase(req.email().trim()).orElse(null);
  if(u==null || !encoder.matches(req.password(),u.getPassword())) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("success",false,"message","Invalid email or password."));
  session.setAttribute("userId",u.getId()); session.setAttribute("userName",u.getFullName());
  return ResponseEntity.ok(Map.of("success",true,"message","Login successful.","name",u.getFullName()));
 }
 @PostMapping("/logout") public ResponseEntity<?> logout(HttpSession session){session.invalidate(); return ResponseEntity.ok(Map.of("success",true,"message","Logged out successfully."));}
 @GetMapping("/me") public ResponseEntity<?> me(HttpSession session){
  Object id=session.getAttribute("userId"); if(id==null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("success",false,"message","Please login."));
  return ResponseEntity.ok(Map.of("success",true,"name",session.getAttribute("userName")));
 }
}
