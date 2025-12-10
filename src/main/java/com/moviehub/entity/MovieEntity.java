package com.moviehub.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "movies")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovieEntity {

    @Id
    private Integer id;   // TMDB movie ID
    private String originalTitle;
    @Lob
    @Column(columnDefinition = "TEXT")
    private String overview;
    @Column(length = 255)
    private String category;

}
