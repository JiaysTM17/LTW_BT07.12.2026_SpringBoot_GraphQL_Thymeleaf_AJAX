package vn.iotstar;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.graphql.tester.AutoConfigureGraphQlTester;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureGraphQlTester
class GraphqlThymeleafAjaxApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GraphQlTester graphQlTester;

    @Test
    void thymeleafViewsAndGraphqlHttpEndpointLoad() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/categories")).andExpect(status().isOk());
        mockMvc.perform(get("/products")).andExpect(status().isOk());
        mockMvc.perform(get("/graphiql?path=/graphql")).andExpect(status().isOk());

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"query\":\"{ allCategories { categoryId categoryName } }\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.allCategories").isArray());
    }

    @Test
    void productsSortedByPriceAscAndByCategoryWork() {
        List<Double> prices = graphQlTester.document("""
                query {
                    productsSortedByPriceAsc {
                        productId
                        productName
                        unitPrice
                    }
                }
                """)
                .execute()
                .path("productsSortedByPriceAsc[*].unitPrice")
                .entityList(Double.class)
                .get();

        assertThat(prices).hasSizeGreaterThanOrEqualTo(10);
        for (int i = 1; i < prices.size(); i++) {
            assertThat(prices.get(i)).isGreaterThanOrEqualTo(prices.get(i - 1));
        }

        String firstCatId = graphQlTester.document("query { allCategories { categoryId } }")
                .execute()
                .path("allCategories[0].categoryId")
                .entity(String.class)
                .get();

        graphQlTester.document("""
                query($catId: ID!) {
                    productsByCategory(categoryId: $catId) {
                        productId
                        productName
                        category { categoryId }
                    }
                }
                """)
                .variable("catId", firstCatId)
                .execute()
                .path("productsByCategory")
                .entityList(Object.class)
                .hasSizeGreaterThan(0);
    }

    @Test
    void categoryAndProductCrudWithSearchAndPaginationWork() {
        Integer catTotal = graphQlTester.document("""
                query {
                    categories(keyword: "Laptop", page: 0, size: 5) {
                        totalElements
                        content { categoryId categoryName }
                    }
                }
                """)
                .execute()
                .path("categories.totalElements")
                .entity(Integer.class)
                .get();
        assertThat(catTotal).isGreaterThanOrEqualTo(1);

        String newCatId = graphQlTester.document("""
                mutation {
                    createCategory(input: { categoryName: "Test GraphQL Cat", icon: "test.png" }) {
                        categoryId
                        categoryName
                    }
                }
                """)
                .execute()
                .path("createCategory.categoryId")
                .entity(String.class)
                .get();

        graphQlTester.document("""
                mutation($id: ID!) {
                    updateCategory(categoryId: $id, input: { categoryName: "Updated GraphQL Cat", icon: "upd.png" }) {
                        categoryName
                    }
                }
                """)
                .variable("id", newCatId)
                .execute()
                .path("updateCategory.categoryName")
                .entity(String.class)
                .isEqualTo("Updated GraphQL Cat");

        String newProdId = graphQlTester.document("""
                mutation($input: ProductInput!) {
                    createProduct(input: $input) {
                        productId
                        productName
                    }
                }
                """)
                .variable("input", Map.of(
                        "productName", "GraphQL Test Product",
                        "quantity", 7,
                        "unitPrice", 999000.0,
                        "images", "gql.jpg",
                        "description", "Mô tả GraphQL",
                        "discount", 5.0,
                        "status", 1,
                        "categoryId", newCatId))
                .execute()
                .path("createProduct.productId")
                .entity(String.class)
                .get();

        Integer prodTotal = graphQlTester.document("""
                query {
                    products(keyword: "GraphQL Test", page: 0, size: 5) {
                        totalElements
                    }
                }
                """)
                .execute()
                .path("products.totalElements")
                .entity(Integer.class)
                .get();
        assertThat(prodTotal).isEqualTo(1);

        Boolean deletedProd = graphQlTester.document("mutation($id: ID!) { deleteProduct(productId: $id) }")
                .variable("id", newProdId)
                .execute()
                .path("deleteProduct")
                .entity(Boolean.class)
                .get();
        assertThat(deletedProd).isTrue();

        Boolean deletedCat = graphQlTester.document("mutation($id: ID!) { deleteCategory(categoryId: $id) }")
                .variable("id", newCatId)
                .execute()
                .path("deleteCategory")
                .entity(Boolean.class)
                .get();
        assertThat(deletedCat).isTrue();
    }
}
