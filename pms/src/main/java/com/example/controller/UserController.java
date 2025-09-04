//package com.example.controller;
//
//
//import com.example.model.*;
//import com.example.service.*;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.web.bind.annotation.*;
//
//import java.security.Principal;
//import java.time.LocalDateTime;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.Optional;
//
//@RestController
//@CrossOrigin(origins = "*")
//@RequestMapping("/api/user")
//public class UserController {
//
// @Autowired
// private UserService userService;
//
// @Autowired
// private ParkingSlotService parkingSlotService;
//
// @Autowired
// private BookingService bookingService;
//
// @Autowired
// private PaymentService paymentService;
//
// @Autowired
// private PasswordEncoder passwordEncoder;
//
// // User Registration
// @PostMapping("/register")
// public ResponseEntity<Map<String, Object>> registerUser(@RequestBody User user) {
//     Map<String, Object> response = new HashMap<>();
//
//     // Check if user already exists
//     if (userService.existsByUsername(user.getUsername())) {
//         response.put("success", false);
//         response.put("message", "Username already exists!");
//         response.put("showLogin", true);
//         return ResponseEntity.ok(response);
//     }
//
//     if (userService.existsByEmail(user.getEmail())) {
//         response.put("success", false);
//         response.put("message", "Email already exists!");
//         response.put("showLogin", true);
//         return ResponseEntity.ok(response);
//     }
//
//     // Register new user
//     User newUser = userService.registerUser(user);
//     if (newUser != null) {
//         response.put("success", true);
//         response.put("message", "Registration successful! Please login.");
//         response.put("showLogin", false);
//         return ResponseEntity.ok(response);
//     } else {
//         response.put("success", false);
//         response.put("message", "Registration failed. Please try again.");
//         response.put("showLogin", false);
//         return ResponseEntity.ok(response);
//     }
// }
//
// // User Login
// @PostMapping("/login")
// public ResponseEntity<Map<String, Object>> loginUser(@RequestBody Map<String, String> loginData) {
//     Map<String, Object> response = new HashMap<>();
//     String username = loginData.get("username");
//     String password = loginData.get("password");
//
//     Optional<User> userOpt = userService.findByUsername(username);
//
//     if (userOpt.isPresent()) {
//         User user = userOpt.get();
//         if (passwordEncoder.matches(password, user.getPassword())) {
//             response.put("success", true);
//             response.put("message", "Login successful!");
//             response.put("user", user);
//             return ResponseEntity.ok(response);
//         } else {
//             response.put("success", false);
//             response.put("message", "Invalid password!");
//             return ResponseEntity.ok(response);
//         }
//     } else {
//         response.put("success", false);
//         response.put("message", "User not found!");
//         return ResponseEntity.ok(response);
//     }
// }
//
// // Get current user
// @GetMapping("/current")
// public ResponseEntity<User> getCurrentUser(Principal principal) {
//     if (principal != null) {
//         Optional<User> userOpt = userService.findByUsername(principal.getName());
//         if (userOpt.isPresent()) {
//             return ResponseEntity.ok(userOpt.get());
//         }
//     }
//     return ResponseEntity.notFound().build();
// }
//
// // Get available slots
// @GetMapping("/slots/available")
// public ResponseEntity<List<ParkingSlot>> getAvailableSlots() {
//     return ResponseEntity.ok(parkingSlotService.getAvailableSlots());
// }
//
// // Get available slots by vehicle type
// @GetMapping("/slots/available/{vehicleType}")
// public ResponseEntity<List<ParkingSlot>> getAvailableSlotsByType(@PathVariable String vehicleType) {
//     return ResponseEntity.ok(parkingSlotService.getAvailableSlotsByType(vehicleType));
// }
//
// // Book a slot
// @PostMapping("/book")
// public ResponseEntity<Map<String, Object>> bookSlot(@RequestBody Map<String, Object> bookingData, Principal principal) {
//     Map<String, Object> response = new HashMap<>();
//
//     try {
//         String username = principal.getName();
//         Optional<User> userOpt = userService.findByUsername(username);
//
//         if (!userOpt.isPresent()) {
//             response.put("success", false);
//             response.put("message", "User not found!");
//             return ResponseEntity.ok(response);
//         }
//
//         User user = userOpt.get();
//         Long slotId = Long.valueOf(bookingData.get("slotId").toString());
//         String entryTimeStr = bookingData.get("entryTime").toString();
//         String exitTimeStr = bookingData.get("exitTime").toString();
//
//         ParkingSlot parkingSlot = parkingSlotService.getSlotById(slotId);
//         if (parkingSlot == null) {
//             response.put("success", false);
//             response.put("message", "Slot not found!");
//             return ResponseEntity.ok(response);
//         }
//
//         LocalDateTime entryTime = LocalDateTime.parse(entryTimeStr);
//         LocalDateTime exitTime = LocalDateTime.parse(exitTimeStr);
//
//         // Validate entry and exit times
//         if (entryTime.isBefore(LocalDateTime.now())) {
//             response.put("success", false);
//             response.put("message", "Entry time cannot be in the past!");
//             return ResponseEntity.ok(response);
//         }
//
//         if (exitTime.isBefore(entryTime)) {
//             response.put("success", false);
//             response.put("message", "Exit time cannot be before entry time!");
//             return ResponseEntity.ok(response);
//         }
//
//         // Create booking
//         Booking booking = bookingService.createBooking(user, parkingSlot, entryTime, exitTime);
//         if (booking != null) {
//             response.put("success", true);
//             response.put("message", "Slot booked successfully!");
//             response.put("booking", booking);
//             return ResponseEntity.ok(response);
//         } else {
//             response.put("success", false);
//             response.put("message", "Slot is not available for the selected time!");
//             return ResponseEntity.ok(response);
//         }
//     } catch (Exception e) {
//         response.put("success", false);
//         response.put("message", "An error occurred: " + e.getMessage());
//         return ResponseEntity.ok(response);
//     }
// }
//
// // Get user bookings
// @GetMapping("/bookings")
// public ResponseEntity<List<Booking>> getUserBookings(Principal principal) {
//     String username = principal.getName();
//     Optional<User> userOpt = userService.findByUsername(username);
//
//     if (userOpt.isPresent()) {
//         User user = userOpt.get();
//         List<Booking> bookings = bookingService.getUserBookings(user);
//         return ResponseEntity.ok(bookings);
//     }
//
//     return ResponseEntity.notFound().build();
// }
//
// // Cancel booking
// @PostMapping("/bookings/cancel/{id}")
// public ResponseEntity<Map<String, Object>> cancelBooking(@PathVariable Long id) {
//     Map<String, Object> response = new HashMap<>();
//
//     try {
//         bookingService.cancelBooking(id);
//         response.put("success", true);
//         response.put("message", "Booking cancelled successfully!");
//         return ResponseEntity.ok(response);
//     } catch (Exception e) {
//         response.put("success", false);
//         response.put("message", "Failed to cancel booking: " + e.getMessage());
//         return ResponseEntity.ok(response);
//     }
// }
//
// // Process payment
// @PostMapping("/payment")
// public ResponseEntity<Map<String, Object>> processPayment(@RequestBody Map<String, Object> paymentData, Principal principal) {
//     Map<String, Object> response = new HashMap<>();
//
//     try {
//         Long bookingId = Long.valueOf(paymentData.get("bookingId").toString());
//         String paymentMethod = paymentData.get("paymentMethod").toString();
//
//         Booking booking = bookingService.getBookingById(bookingId);
//         if (booking == null) {
//             response.put("success", false);
//             response.put("message", "Booking not found!");
//             return ResponseEntity.ok(response);
//         }
//
//         // Check if user owns this booking
//         String username = principal.getName();
//         Optional<User> userOpt = userService.findByUsername(username);
//         if (!userOpt.isPresent() || !booking.getUser().getId().equals(userOpt.get().getId())) {
//             response.put("success", false);
//             response.put("message", "Unauthorized access!");
//             return ResponseEntity.ok(response);
//         }
//
//         // Process payment
//         Payment payment = paymentService.processPayment(booking, paymentMethod);
//         if (payment != null) {
//             // Update booking status to COMPLETED
//             booking.setStatus("COMPLETED");
//             bookingService.updateBookingStatus(bookingId, "COMPLETED");
//
//             response.put("success", true);
//             response.put("message", "Payment processed successfully!");
//             response.put("payment", payment);
//             return ResponseEntity.ok(response);
//         } else {
//             response.put("success", false);
//             response.put("message", "Payment processing failed!");
//             return ResponseEntity.ok(response);
//         }
//     } catch (Exception e) {
//         response.put("success", false);
//         response.put("message", "An error occurred: " + e.getMessage());
//         return ResponseEntity.ok(response);
//     }
// }
//}
package com.example.controller;

import com.example.model.User;
import com.example.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Register
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody User user) {
        Map<String, Object> response = new HashMap<>();
        if (userService.existsByUsername(user.getUsername())) {
            response.put("success", false);
            response.put("message", "Username exists");
            return ResponseEntity.ok(response);
        }
        if (userService.existsByEmail(user.getEmail())) {
            response.put("success", false);
            response.put("message", "Email exists");
            return ResponseEntity.ok(response);
        }

        User savedUser = userService.registerUser(user);
        if (savedUser != null) {
            response.put("success", true);
            response.put("message", "Registration successful");
        } else {
            response.put("success", false);
            response.put("message", "Registration failed");
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestParam String email, @RequestParam String password, HttpSession session) {
        Optional<User> userOpt = userService.findByEmail(email);

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body("Email does not exist. Please register.");
        }

        User user = userOpt.get();
        if (!userService.validatePassword(password, user.getPassword())) {
            return ResponseEntity.status(401).body("Incorrect password.");
        }

        session.setAttribute("userId", user.getId());
        return ResponseEntity.ok("Login successful.");
    }



    // Add this method anywhere inside UserController class
    @GetMapping("/current")
    public ResponseEntity<User> getCurrentUser(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).build(); // Unauthorized if no session
        }

        User user = userService.findById(userId);
        if (user != null) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.notFound().build();
        }
    }



}
