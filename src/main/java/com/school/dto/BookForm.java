package com.school.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class BookForm {

    private Long id;

    /** Hyphens and spaces are stripped by the setter, so the pattern validates the bare digits. */
    @NotBlank(message = "ISBN is required")
    @Pattern(regexp = "^$|^([0-9]{9}[0-9X]|97[89][0-9]{10})$", message = "Enter a valid ISBN-10 or ISBN-13")
    private String isbn;

    @NotBlank(message = "Title is required")
    @Size(max = 200)
    private String title;

    @NotBlank(message = "Author is required")
    @Size(max = 150)
    private String author;

    @Size(max = 150)
    private String publisher;

    @Size(max = 60)
    private String category;

    @Size(max = 30)
    private String edition;

    @Min(value = 1500, message = "Enter a valid year")
    @Max(value = 2100, message = "Enter a valid year")
    private Integer publishedYear;

    @NotNull(message = "Number of copies is required")
    @Min(value = 1, message = "At least one copy is required")
    @Max(value = 10000)
    private Integer totalCopies = 1;

    @Size(max = 20)
    private String rackNumber;

    @DecimalMin(value = "0.00", message = "Price cannot be negative")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal price;

    public void setIsbn(String isbn) {
        this.isbn = isbn == null ? null : isbn.replaceAll("[\\s-]", "").toUpperCase();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getEdition() {
        return edition;
    }

    public void setEdition(String edition) {
        this.edition = edition;
    }

    public Integer getPublishedYear() {
        return publishedYear;
    }

    public void setPublishedYear(Integer publishedYear) {
        this.publishedYear = publishedYear;
    }

    public Integer getTotalCopies() {
        return totalCopies;
    }

    public void setTotalCopies(Integer totalCopies) {
        this.totalCopies = totalCopies;
    }

    public String getRackNumber() {
        return rackNumber;
    }

    public void setRackNumber(String rackNumber) {
        this.rackNumber = rackNumber;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
