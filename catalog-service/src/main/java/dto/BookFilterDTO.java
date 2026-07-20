package dto;

import lombok.Data;

@Data
public class BookFilterDTO {
    // Filter Pencarian
    private String title = "";
    private String author = "";
    private Double minPrice;
    private Double maxPrice;

    // Pagination & Sorting (dengan nilai default)
    private int page = 0;
    private int size = 10;
    private String sortBy = "title";
    private String sortDir = "asc";
}