package com.moviehub.repository;

import com.moviehub.entity.MovieEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<MovieEntity, Integer> {

    // Custom query for category
    List<MovieEntity> findByCategoryContainingIgnoreCase(String category);
    List<MovieEntity> findByOriginalTitleContainingIgnoreCase(String originalTitle);
}
