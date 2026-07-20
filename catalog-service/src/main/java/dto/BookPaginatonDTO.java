package dto;

import com.commerce.catalog_service.model.Book;
import lombok.Data;

import java.util.List;

@Data
public class BookPaginatonDTO {
    private List<Book> content;

    private Integer currentPage;
    private Integer pageSize;
    private Integer totalElements;
    private Integer totalPages;

}
