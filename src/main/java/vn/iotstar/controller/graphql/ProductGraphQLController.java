package vn.iotstar.controller.graphql;

import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import vn.iotstar.dto.PageResult;
import vn.iotstar.dto.ProductInput;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

@Controller
public class ProductGraphQLController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductGraphQLController(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @QueryMapping
    public List<Product> productsSortedByPriceAsc() {
        return productRepository.findAllByOrderByUnitPriceAsc();
    }

    @QueryMapping
    public List<Product> productsByCategory(@Argument Long categoryId) {
        return productRepository.findByCategory_CategoryIdOrderByUnitPriceAsc(categoryId);
    }

    @QueryMapping
    public PageResult<Product> products(
            @Argument String keyword,
            @Argument Integer page,
            @Argument Integer size) {
        int pageNum = (page == null || page < 0) ? 0 : page;
        int pageSize = (size == null || size <= 0) ? 5 : size;
        PageRequest pageable = PageRequest.of(pageNum, pageSize, Sort.by("productId").descending());
        String kw = (keyword == null) ? "" : keyword.trim();
        Page<Product> result = kw.isEmpty()
                ? productRepository.findAll(pageable)
                : productRepository.findByProductNameContainingIgnoreCase(kw, pageable);
        return PageResult.from(result);
    }

    @QueryMapping
    public Product productById(@Argument Long id) {
        return productRepository.findById(id).orElse(null);
    }

    @MutationMapping
    public Product createProduct(@Argument ProductInput input) {
        Category category = categoryRepository.findById(input.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Category #" + input.getCategoryId()));
        Product product = new Product();
        product.setProductName(input.getProductName());
        product.setQuantity(input.getQuantity());
        product.setUnitPrice(input.getUnitPrice());
        product.setImages(input.getImages());
        product.setDescription(input.getDescription());
        product.setDiscount(input.getDiscount());
        product.setStatus(input.getStatus());
        product.setCreateDate(new Date());
        product.setCategory(category);
        return productRepository.save(product);
    }

    @MutationMapping
    public Product updateProduct(@Argument Long productId, @Argument ProductInput input) {
        Product existing = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Product #" + productId));
        Category category = categoryRepository.findById(input.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Category #" + input.getCategoryId()));

        existing.setProductName(input.getProductName());
        existing.setQuantity(input.getQuantity());
        existing.setUnitPrice(input.getUnitPrice());
        if (input.getImages() != null) {
            existing.setImages(input.getImages());
        }
        existing.setDescription(input.getDescription());
        existing.setDiscount(input.getDiscount());
        existing.setStatus(input.getStatus());
        existing.setCategory(category);
        return productRepository.save(existing);
    }

    @MutationMapping
    public Boolean deleteProduct(@Argument Long productId) {
        if (!productRepository.existsById(productId)) {
            return false;
        }
        productRepository.deleteById(productId);
        return true;
    }
}
