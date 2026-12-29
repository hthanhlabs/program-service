# Changelog

## 2026-12-29

### Khởi tạo
- Entity `Program`: mã ngành, tên, năm tuyển sinh, chỉ tiêu, điểm chuẩn, trạng thái (`ACTIVE`/`CLOSED`).
- API CRUD: tạo, tra cứu (danh sách có phân trang + chi tiết), cập nhật, đóng chương trình (soft delete).
- Phân quyền qua header `X-User-Roles` do gateway gắn sẵn (`ROLE_ADMIN` cho tạo/sửa/đóng).
- Trùng mã ngành trả 409 (`PROGRAM_DUPLICATE_CODE`), kể cả khi tạo đồng thời (bắt `DataIntegrityViolationException`).
- Flyway: 2 bộ migration (Postgres + H2 test), đúng pattern của `auth-service`.
- CI: giống `auth-service` (test, coverage, build image, quét Trivy, pin action theo commit SHA).

## Hạn chế đã biết

| Vấn đề | Ảnh hưởng | Hướng xử lý |
|---|---|---|
| Chưa có CD | Deploy thủ công | Deploy, smoke test, rollback khi có VPS |
| Chưa có cơ chế audit log cho thao tác sửa/đóng chương trình | Không biết ai thay đổi dữ liệu khi nào | Ghi log kèm `userId` từ header `X-User-Id`, xem xét bảng audit riêng nếu cần |