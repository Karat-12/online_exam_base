package com.example.trial1.controller;

import java.sql.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.example.trial1.util.DBUtil;
import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String loginPage(
        @RequestParam(required = false) String error,
        @RequestParam(required = false) String logout,
        Model model) {
        
        if (error != null) model.addAttribute("error", "Invalid credentials");
        if (logout != null) model.addAttribute("message", "Logged out successfully");
        return "login";
    }

    @PostMapping("/login")
    public String handleLogin(
        @RequestParam String username,
        @RequestParam String password,
        HttpSession session,
        Model model) {
        
        System.out.println("Login attempt for: " + username); // Debug log

        try (Connection con = DBUtil.getConnection()) {
            String sql = "SELECT user_id, username, password, role FROM users WHERE username = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, username);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String dbPassword = rs.getString("password");

                if (password.equals(dbPassword)) {
                    int userId = rs.getInt("user_id");
                    String role = rs.getString("role");

                    // Set user session attributes
                    session.setAttribute("userId", userId);
                    session.setAttribute("username", username);
                    session.setAttribute("role", role);

                    return "redirect:/results";
                } else {
                    model.addAttribute("error", "Incorrect password");
                }
            } else {
                model.addAttribute("error", "User not found");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            model.addAttribute("error", "Database error");
        }

        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout";
    }
}
