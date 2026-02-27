package com.example.demo.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.model.News;

public interface NewsRepository extends JpaRepository<News, Long> {

    List<News> findByCategory(String category);

    List<News> findByTitleContainingIgnoreCase(String keyword);

    List<News> findByCategoryAndTitleContainingIgnoreCase(String category, String keyword);

    List<News> findByFlashTrueOrderByCreatedAtDesc();  // 🔥 Flash only

    List<News> findByFlashFalseOrderByCreatedAtDesc(); // 🔥 Normal news only
}