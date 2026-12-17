package com.example.urlshortener.repository;

import com.example.urlshortener.model.ClickEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ClickEventRepository extends JpaRepository<ClickEvent, Long> {
    long countByShortUrl_Id(Long urlId);

    @Query("select c from ClickEvent c where c.shortUrl.id = :urlId order by c.clickedAt desc")
    List<ClickEvent> findRecentByUrlId(@Param("urlId") Long urlId);
}
