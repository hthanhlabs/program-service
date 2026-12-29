# program-service

Service quản lý danh mục ngành/chương trình tuyển sinh của hệ thống tuyển sinh: tạo, cập nhật, tra cứu, đóng chương trình.

Công nghệ: Java 21, Spring Boot (WebMVC), Spring Data JPA, Flyway, PostgreSQL, Spring Cloud Config, Eureka.

## Vị trí trong hệ thống

```mermaid
flowchart LR
  C[Client] --> N[Nginx] --> G[API Gateway] --> P[program-service]
  P --> DB[(PostgreSQL: program_db)]
  CS[config-server] -. cấu hình .-> P
  P -. đăng ký .-> E[eureka-server]
```

Port ứng dụng `8081`, port quản trị `9092`. Không port nào được publish ra ngoài Docker network.

## Phân quyền

`program-service` không tự xác thực JWT. Gateway xác thực token và gắn header `X-User-Roles`; service chỉ đọc header này để quyết định quyền (`RoleHeaderFilter` + `RoleGuard`). Request không qua gateway (gọi thẳng) sẽ không có header này và bị coi như không có quyền `ROLE_ADMIN`.

| Method | Path | Mục đích | Quyền |
|---|---|---|---|
| GET | `/api/programs` | Danh sách, lọc theo `admissionYear`, phân trang | Không yêu cầu |
| GET | `/api/programs/{id}` | Chi tiết | Không yêu cầu |
| POST | `/api/programs` | Tạo mới | `ROLE_ADMIN` |
| PUT | `/api/programs/{id}` | Cập nhật `name`, `quota`, `benchmarkScore` | `ROLE_ADMIN` |
| DELETE | `/api/programs/{id}` | Đóng chương trình (soft delete, set `status=CLOSED`) | `ROLE_ADMIN` |

`code` và `admissionYear` không thể sửa sau khi tạo — tránh sai lệch dữ liệu tham chiếu từ các service khác (applicant, application) sau này. Không có API xoá cứng; "xoá" luôn là đóng chương trình.

### Tạo chương trình

```json
{ "code": "7480201", "name": "Cong nghe thong tin", "admissionYear": 2027, "quota": 150, "benchmarkScore": 24.00 }
```

Ràng buộc: `code` tối đa 20 ký tự, duy nhất; `name` tối đa 200 ký tự; `admissionYear` ≥ 2020; `quota` ≥ 1; `benchmarkScore` tùy chọn, ≥ 0.

### Format response

Giống `auth-service`: bọc `ApiResponse`/`ApiErrorResponse` (`success`, `status`, `code`, `message`, `data`, `path`, `traceId`, `timestamp`).

| HTTP | Code | Khi nào |
|---|---|---|
| 400 | `PROGRAM_VALIDATION_FAILED` | Dữ liệu vi phạm ràng buộc |
| 403 | `PROGRAM_ACCESS_DENIED` | Không có `ROLE_ADMIN` khi tạo/sửa/đóng |
| 404 | `PROGRAM_NOT_FOUND` | Không tìm thấy chương trình |
| 409 | `PROGRAM_DUPLICATE_CODE` | Trùng mã ngành |
| 4xx | `PROGRAM_REQUEST_ERROR` | Lỗi request khác |
| 500 | `PROGRAM_INTERNAL_ERROR` | Lỗi hệ thống, chi tiết chỉ nằm trong log |

## Database

Migration nằm ở `src/main/resources/db/migration`.

| Bảng | Nội dung |
|---|---|
| `programs` | Mã ngành, tên, năm tuyển sinh, chỉ tiêu, điểm chuẩn, trạng thái |

## Cấu hình

Cấu hình chính nằm ở `config-repo/program-service/application.yml`.

| Biến | Bắt buộc | Mặc định | Ghi chú |
|---|---|---|---|
| `PROGRAM_DB_PASSWORD` | Có | - | Khớp với biến cùng tên bên PostgreSQL |
| `PROGRAM_DB_HOST`, `PROGRAM_DB_PORT`, `PROGRAM_DB_NAME`, `PROGRAM_DB_USERNAME` | Không | `postgres`, `5432`, `program_db`, `program_user` | |
| `IMAGE_TAG` | Không | `latest` | Nên đặt `sha-<commit>` khi deploy |

## Chạy bằng Docker

Cần chạy trước: PostgreSQL, config-server, eureka-server.

```bash
cp .env.example .env
chmod 600 .env
docker compose pull
docker compose up -d --wait
```

## Phát triển và test

```bash
./gradlew spotlessApply
./gradlew spotlessCheck test jacocoTestCoverageVerification
```

| Test | Kiểm tra |
|---|---|
| `ProgramServiceTest` | Tạo, trùng mã, không tìm thấy, cập nhật, đóng chương trình |
| `ProgramApiIntegrationTest` | Luồng API trên PostgreSQL thật (cần Docker, không có thì bị bỏ qua) |

Coverage tối thiểu 50% số dòng. Report: `build/reports/jacoco/test/html/index.html`.

## CI

Mỗi PR vào `main`: quality check, test, coverage, build image, quét Trivy (chặn lỗi CRITICAL/HIGH đã có bản vá).

Sau khi merge: push image lên Docker Hub với tag `sha-<commit>` và `latest`.

## Lịch sử và hạn chế

Xem [CHANGELOG.md](CHANGELOG.md).