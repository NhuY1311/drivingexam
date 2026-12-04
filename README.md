# Hệ thống Tự luyện Sát hạch Lý thuyết Lái xe A1 & A (Bộ 600 câu CSGT 2025)

Ứng dụng web thi thử bằng lái xe chuẩn **Bộ 600 câu hỏi Cục Cảnh sát giao thông - Bộ Công an (Hà Nội - 2025)** xây dựng bằng **Java Spring Boot + HTML/CSS/JavaScript thuần + MySQL/TiDB Cloud**, giữ nguyên phong cách giao diện phần mềm sát hạch cổ điển trên máy tính.

## Trải nghiệm trực tuyến (Railway)
- **Website**: https://driving-exam-a1-production.up.railway.app

## Quy định hạng bằng & Cấu trúc bộ đề 2025
- **Hạng A1**: Cấp cho người lái xe mô tô hai bánh có dung tích xi-lanh đến 125 cm³ hoặc có công suất động cơ điện đến 11 kW.
  - Đề thi 25 câu / 19 phút, **đạt khi đúng ≥ 21/25 câu và không sai câu điểm liệt**.
- **Hạng A**: Cấp cho người lái xe mô tô hai bánh có dung tích xi-lanh trên 125 cm³ hoặc có công suất động cơ điện trên 11 kW (bao gồm cả các xe phân khối lớn trên 175 cm³ trước đây và được điều khiển cả xe thuộc hạng A1).
  - Đề thi 25 câu / 19 phút, **đạt khi đúng ≥ 23/25 câu và không sai câu điểm liệt**.
- **Ngân hàng câu hỏi**:
  - Đầy đủ **600 câu hỏi** + **318 hình ảnh minh họa** trích xuất trực tiếp từ bộ tài liệu 600 câu 2025 của Cục CSGT (gồm đủ 60 câu điểm liệt).
  - Đánh dấu sẵn **250 câu ôn tập chuẩn hạng A1 & A** cùng **10 bộ đề chuẩn (25 câu/đề)**, chế độ **Đề ngẫu nhiên chuẩn**, **Ôn tập câu điểm liệt**, và **Ngẫu nhiên từ bộ 600 câu**.

## Chạy thử tại máy (Local)
Mặc định dùng H2 chế độ MySQL và cổng `8085` nên chạy trực tiếp không cần cấu hình thêm:
```bash
mvn spring-boot:run
```
Sau đó mở trình duyệt tại `http://localhost:8085` (hoặc đặt biến `PORT` nếu muốn đổi cổng).

## Kết nối TiDB Cloud & Deploy lên Railway
1. Tạo database trên **TiDB Cloud** (ví dụ `driving_exam_a1`).
2. Push source code lên GitHub (không commit `.env` hay `data/`).
3. Tạo project trên **Railway** từ GitHub repo (nếu repo bọc thêm thư mục ngoài, đặt Root Directory = `driving-exam-a1`).
4. Thêm Environment Variables trên Railway:
   - `DB_URL`: `jdbc:mysql://<tidb-host>:4000/driving_exam_a1?sslMode=VERIFY_IDENTITY&useUnicode=true&characterEncoding=UTF-8&rewriteBatchedStatements=true`
   - `DB_USERNAME`: `<tidb-username>`
   - `DB_PASSWORD`: `<tidb-password>`
