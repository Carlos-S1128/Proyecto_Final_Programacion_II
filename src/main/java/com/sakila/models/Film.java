package com.sakila.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.sakila.util.Validador;

/**
 * Representa una película de la tabla <b>film</b>. Es la entidad central del negocio: define la tarifa de renta, los días de préstamo y la duración. Se relaciona con actores y categorías mediante tablas de enlace, y con el inventario físico.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public class Film extends ModeloBase {

    public static final String TABLA = "film";

    public static final String[] ENCABEZADOS = {"ID", "Título", "Año", "Idioma (ID)", "Días", "Tarifa", "Duración", "Clasificación"};

    private int filmId;

    private String title;

    private String description;

    private Integer releaseYear;

    private int languageId;

    private Integer originalLanguageId;

    private int rentalDuration;

    private BigDecimal rentalRate;

    private Integer length;

    private BigDecimal replacementCost;

    private String rating;

    private String specialFeatures;

    private LocalDateTime lastUpdate;

    public Film() {
    }

    public int getFilmId() {
        return filmId;
    }

    public void setFilmId(int filmId) {
        this.filmId = filmId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getReleaseYear() {
        return releaseYear;
    }

    public void setReleaseYear(Integer releaseYear) {
        this.releaseYear = releaseYear;
    }

    public int getLanguageId() {
        return languageId;
    }

    public void setLanguageId(int languageId) {
        this.languageId = languageId;
    }

    public Integer getOriginalLanguageId() {
        return originalLanguageId;
    }

    public void setOriginalLanguageId(Integer originalLanguageId) {
        this.originalLanguageId = originalLanguageId;
    }

    public int getRentalDuration() {
        return rentalDuration;
    }

    public void setRentalDuration(int rentalDuration) {
        this.rentalDuration = rentalDuration;
    }

    public BigDecimal getRentalRate() {
        return rentalRate;
    }

    public void setRentalRate(BigDecimal rentalRate) {
        this.rentalRate = rentalRate;
    }

    public Integer getLength() {
        return length;
    }

    public void setLength(Integer length) {
        this.length = length;
    }

    public BigDecimal getReplacementCost() {
        return replacementCost;
    }

    public void setReplacementCost(BigDecimal replacementCost) {
        this.replacementCost = replacementCost;
    }

    public String getRating() {
        return rating;
    }

    public void setRating(String rating) {
        this.rating = rating;
    }

    public String getSpecialFeatures() {
        return specialFeatures;
    }

    public void setSpecialFeatures(String specialFeatures) {
        this.specialFeatures = specialFeatures;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    @Override
    public int getId() {
        return filmId;
    }

    @Override
    public String getEtiqueta() {
        return getTitle();
    }

    @Override
    public String[] getEncabezados() {
        return ENCABEZADOS;
    }

    @Override
    public String[] toFila() {
        return new String[] {
            String.valueOf(getFilmId()),
            getTitle() == null ? "" : getTitle(),
            String.valueOf(getReleaseYear()),
            String.valueOf(getLanguageId()),
            String.valueOf(getRentalDuration()),
            getRentalRate() == null ? "" : getRentalRate().toPlainString(),
            String.valueOf(getLength()),
            getRating() == null ? "" : getRating()
        };
    }
}
