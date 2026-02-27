package com.example.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.example.demo.model.News;
import com.example.demo.repository.NewsRepository;

@Controller
public class UserController {

    @Autowired
    private NewsRepository repo;

    @GetMapping("/")
    public String home(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            Model model) {

        List<News> newsList;

        boolean hasCategory = category != null && !category.isEmpty();
        boolean hasKeyword = keyword != null && !keyword.isEmpty();

        if (hasCategory && hasKeyword) {
            newsList = repo.findByCategoryAndTitleContainingIgnoreCase(category, keyword);
        } else if (hasCategory) {
            newsList = repo.findByCategory(category);
        } else if (hasKeyword) {
            newsList = repo.findByTitleContainingIgnoreCase(keyword);
        } else {
            newsList = repo.findByFlashFalseOrderByCreatedAtDesc(); // 🔥 only normal news
        }

        List<News> flashNews = repo.findByFlashTrueOrderByCreatedAtDesc();

        model.addAttribute("newsList", newsList);
        model.addAttribute("flashNews", flashNews);

        return "index";
    }
}