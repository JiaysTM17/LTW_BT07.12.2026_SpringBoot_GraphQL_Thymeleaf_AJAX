package vn.iotstar.controller.graphql;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import vn.iotstar.dto.CategoryInput;
import vn.iotstar.dto.PageResult;
import vn.iotstar.entity.Category;
import vn.iotstar.repository.CategoryRepository;

@Controller
public class CategoryGraphQLController {

    private final CategoryRepository categoryRepository;

    public CategoryGraphQLController(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @QueryMapping
    public List<Category> allCategories() {
        return categoryRepository.findAll(Sort.by("categoryId").ascending());
    }

    @QueryMapping
    public Category categoryById(@Argument Long id) {
        return categoryRepository.findById(id).orElse(null);
    }

    @QueryMapping
    public PageResult<Category> categories(
            @Argument String keyword,
            @Argument Integer page,
            @Argument Integer size) {
        int pageNum = (page == null || page < 0) ? 0 : page;
        int pageSize = (size == null || size <= 0) ? 5 : size;
        PageRequest pageable = PageRequest.of(pageNum, pageSize, Sort.by("categoryId").descending());
        String kw = (keyword == null) ? "" : keyword.trim();
        Page<Category> result = kw.isEmpty()
                ? categoryRepository.findAll(pageable)
                : categoryRepository.findByCategoryNameContainingIgnoreCase(kw, pageable);
        return PageResult.from(result);
    }

    @MutationMapping
    public Category createCategory(@Argument CategoryInput input) {
        Category category = new Category();
        category.setCategoryName(input.getCategoryName());
        category.setIcon(input.getIcon());
        return categoryRepository.save(category);
    }

    @MutationMapping
    public Category updateCategory(@Argument Long categoryId, @Argument CategoryInput input) {
        Category existing = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Category #" + categoryId));
        existing.setCategoryName(input.getCategoryName());
        if (input.getIcon() != null) {
            existing.setIcon(input.getIcon());
        }
        return categoryRepository.save(existing);
    }

    @MutationMapping
    public Boolean deleteCategory(@Argument Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            return false;
        }
        categoryRepository.deleteById(categoryId);
        return true;
    }
}
