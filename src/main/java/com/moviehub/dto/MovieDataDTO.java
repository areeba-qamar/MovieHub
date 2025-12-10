package com.moviehub.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor

public class MovieDataDTO {
    private List<MovieResponseDTO> movies;

    public MovieDataDTO(List<MovieResponseDTO> movies) {
        this.movies = movies;
    }

    public List<MovieResponseDTO> getMovies() { return movies; }
    public void setMovies(List<MovieResponseDTO> movies) { this.movies = movies; }
}
