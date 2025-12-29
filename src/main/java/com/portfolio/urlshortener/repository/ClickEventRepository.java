package com.portfolio.urlshortener.repository;

import com.portfolio.urlshortener.entity.ClickEvent;
import com.portfolio.urlshortener.entity.Url;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ClickEventRepository extends JpaRepository<ClickEvent, Long> {

    List<ClickEvent> findByUrlOrderByClickedAtDesc(Url url);

    List<ClickEvent> findTop10ByUrlOrderByClickedAtDesc(Url url);

    long countByUrl(Url url);

    @Query("SELECT c.country, COUNT(c) FROM ClickEvent c WHERE c.url = :url GROUP BY c.country")
    List<Object[]> countClicksByCountry(Url url);

    @Query("SELECT c.browser, COUNT(c) FROM ClickEvent c WHERE c.url = :url GROUP BY c.browser")
    List<Object[]> countClicksByBrowser(Url url);

    @Query("SELECT c.deviceType, COUNT(c) FROM ClickEvent c WHERE c.url = :url GROUP BY c.deviceType")
    List<Object[]> countClicksByDevice(Url url);

    @Query("SELECT CAST(c.clickedAt AS DATE), COUNT(c) FROM ClickEvent c WHERE c.url = :url GROUP BY CAST(c.clickedAt AS DATE) ORDER BY CAST(c.clickedAt AS DATE)")
    List<Object[]> countClicksByDate(Url url);

    List<ClickEvent> findByUrlAndClickedAtBetween(Url url, LocalDateTime start, LocalDateTime end);
}
