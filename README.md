# 25262A_J2EE_S2-b4

## Run

Yêu cầu: cài **JDK 11+** (máy bạn đang dùng JDK 17 là ok). Project đã có **Maven Wrapper** nên không cần cài Maven.

Chạy ứng dụng:

```powershell
cd "c:\New folder (4)\25262A_J2EE_S2-b4"
.\mvnw.cmd spring-boot:run
```

Nếu cổng `8080` đang bị chiếm, chạy cổng khác (ví dụ `8081`) trong PowerShell:

```powershell
.\mvnw.cmd --% spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

Sau khi chạy:

- Mở trang sản phẩm: `http://localhost:8081/products` (hoặc `8080` nếu chạy mặc định)
- H2 console: `http://localhost:8081/h2-console`

Upload ảnh được phục vụ theo đường dẫn `/uploads/<filename>`.