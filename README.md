# Bài tập Lập Trình Web — Spring Boot 3 GraphQL API, Thymeleaf & AJAX

Repository 2 thực hiện đầy đủ **Mục 5** theo yêu cầu đề bài ngày **07/12/2026**.

## 1. Công nghệ sử dụng

- **Java 21** & **Spring Boot 3.4.5**
- **Spring for GraphQL** (`spring-boot-starter-graphql`) + **GraphiQL Explorer**
- **Spring Data JPA** + **H2 Database** (mặc định chạy ngay không cần cài SQL Server; hỗ trợ profile `sqlserver`)
- **Thymeleaf + Bootstrap 5 + jQuery AJAX** (gọi `POST /graphql` và render động)

## 2. Chức năng đã hoàn thiện (Mục 5)

1. **Trang Home (`/`)**:
   - Hiển thị tất cả **Product có giá (`unitPrice`) từ thấp đến cao** qua query `productsSortedByPriceAsc`.
   - Lấy tất cả **Product của 01 Category** được chọn qua query `productsByCategory(categoryId)`.
2. **Quản lý Category (`/categories`)**:
   - **CRUD** (`createCategory`, `updateCategory`, `deleteCategory`) + **Tìm kiếm & Phân trang** (`categories(keyword, page, size)`) qua GraphQL + AJAX.
3. **Quản lý Product (`/products`)**:
   - **CRUD** (`createProduct`, `updateProduct`, `deleteProduct`) + **Tìm kiếm & Phân trang** (`products(keyword, page, size)`) qua GraphQL + AJAX.

## 3. GraphQL Schema chính (`schema.graphqls`)

### Queries
- `productsSortedByPriceAsc: [Product!]!`
- `productsByCategory(categoryId: ID!): [Product!]!`
- `products(keyword: String, page: Int = 0, size: Int = 5): ProductPage!`
- `categories(keyword: String, page: Int = 0, size: Int = 5): CategoryPage!`
- `allCategories: [Category!]!`
- `productById(id: ID!): Product`, `categoryById(id: ID!): Category`

### Mutations
- `createCategory(input: CategoryInput!): Category!`
- `updateCategory(categoryId: ID!, input: CategoryInput!): Category!`
- `deleteCategory(categoryId: ID!): Boolean!`
- `createProduct(input: ProductInput!): Product!`
- `updateProduct(productId: ID!, input: ProductInput!): Product!`
- `deleteProduct(productId: ID!): Boolean!`

## 4. Hướng dẫn chạy & kiểm thử

### Chạy ứng dụng (H2 mặc định)
```bash
./mvnw spring-boot:run
```
Sau khi chạy, truy cập:
- **Trang chủ (Home)**: `http://localhost:8085/`
- **Quản lý Category**: `http://localhost:8085/categories`
- **Quản lý Product**: `http://localhost:8085/products`
- **GraphiQL Explorer**: `http://localhost:8085/graphiql`
- **H2 Console**: `http://localhost:8085/h2-console`

### Chạy kiểm thử tự động
```bash
./mvnw test
```

---
**Sinh viên thực hiện**: Trương Gia Kiệt (`24110032`) — Môn Lập Trình Web (`WEBPR330479`) — HCMUTE
