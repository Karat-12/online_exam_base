package com.example.trial1.controller;

import com.example.trial1.model.Result;
import com.example.trial1.util.DBUtil;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.stereotype.Controller;
import jakarta.servlet.http.HttpSession;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class ResultController {

    @GetMapping("/results")
    public String showResults(HttpSession session, Model model) {
        // Check if user is logged in
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }

        // Fetch results from database
        List<Map<String, Object>> results = new ArrayList<>();
        
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT r.score, e.exam_name, u.username " +
                 "FROM results r " +
                 "JOIN exams e ON r.exam_id = e.exam_id " +
                 "JOIN users u ON r.user_id = u.user_id " +
                 "WHERE r.user_id = ?")) {
            
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                Map<String, Object> result = new HashMap<>();
                result.put("examName", rs.getString("exam_name"));
                result.put("score", rs.getInt("score"));
                result.put("username", rs.getString("username"));
                results.add(result);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            model.addAttribute("error", "Error fetching results");
        }
        
        model.addAttribute("results", results);
        return "results";
    }
}