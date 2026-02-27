package com.example.demo.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.model.News;
import com.example.demo.repository.NewsRepository;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private NewsRepository repo;

    // ================= DASHBOARD =================
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("newsList", repo.findAll());
        return "admin/dashboard";
    }

    // ================= ADD FORM =================
    @GetMapping("/add")
    public String addNewsForm(Model model) {
        model.addAttribute("news", new News());
        return "admin/add-news";
    }

    // ================= EDIT FORM =================
    @GetMapping("/edit/{id}")
    public String editNews(@PathVariable Long id, Model model) {
        News news = repo.findById(id).orElse(null);
        model.addAttribute("news", news);
        return "admin/add-news";
    }

    // ================= SAVE (ADD + EDIT + IMAGE) =================
    @PostMapping("/save")
    public String saveNews(@ModelAttribute News news,
                           @RequestParam("imageFile") MultipartFile file) {

        try {

            // 🔥 If editing → get old image
            if (news.getId() != null) {
                News existing = repo.findById(news.getId()).orElse(null);
                if (existing != null && file.isEmpty()) {
                    news.setImageUrl(existing.getImageUrl());
                }
            }

            // 🔥 If new image uploaded
            if (!file.isEmpty()) {

            	String uploadDir = System.getProperty("user.dir") + "/uploads/";
                Path uploadPath = Paths.get(uploadDir);

                // Create folder if not exists
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                // Unique filename (avoid overwrite)
                String originalFileName = file.getOriginalFilename();
                String fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
                String uniqueFileName = UUID.randomUUID().toString() + fileExtension;

                Path filePath = uploadPath.resolve(uniqueFileName);

                Files.write(filePath, file.getBytes());

                news.setImageUrl("/uploads/" + uniqueFileName);
            }

            repo.save(news);

        } catch (IOException e) {
            e.printStackTrace();
        }

        return "redirect:/admin/dashboard";
    }

    // ================= DELETE =================
    @GetMapping("/delete/{id}")
    public String deleteNews(@PathVariable Long id) {
        repo.deleteById(id);
        return "redirect:/admin/dashboard";
    }
}