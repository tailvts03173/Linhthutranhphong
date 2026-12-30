# Bot tu tiên – giai đoạn 0

## Cần cài
- JDK 25
- Eclipse IDE for Java Developers, bản 2025-12 trở lên (có sẵn Maven)
- Git
- Tài khoản Supabase (gói Free)
- Docker Desktop (chỉ cần để sao lưu)

## Chạy lần đầu
1. Giải nén. Trong Eclipse: **File > Import > Maven > Existing Maven Projects**, chọn thư mục `tutien`.
   Chờ Eclipse tải thư viện xong (cần mạng).
2. Kiểm tra JDK: **Window > Preferences > Java > Installed JREs** có JDK 25 và được chọn.
3. Trên Discord Developer Portal: tạo bot thử, bật **MESSAGE CONTENT** và **SERVER MEMBERS**,
   rồi mời bot vào server với quyền xem kênh và gửi tin nhắn.
4. Trên Supabase: tạo project **mới**, chọn vùng Singapore, đặt và lưu mật khẩu database.
5. Trong project, bấm **Connect**, chọn **Session pooler** (cổng 5432) để lấy host và user.
6. Sao chép `.env.example` thành `.env`, điền `DISCORD_TOKEN`, rồi điền host, user và mật khẩu:

```
DB_URL=jdbc:postgresql://<host>:5432/postgres?sslmode=require
DB_USER=postgres.<mã project>
DB_PASSWORD=<mật khẩu database>
```

7. Trong Eclipse: chuột phải `Main.java` > **Run As > Java Application**.
8. Gõ `.ping` trong server. Bot trả lời `Pong! Database: hoạt động`.

## Chạy test
Chuột phải dự án > **Run As > Maven test**. Kết quả đúng là `BUILD SUCCESS`.
Nếu đã cài Maven riêng: `mvn test`.

## Đẩy lên GitHub
Tạo repository **private**, chưa thêm file nào, rồi chạy:

```
git init -b main
git add .
git status
git commit -m "Giai doan 0: khung du an"
git remote add origin <địa chỉ repository>
git push -u origin main
```

Ở bước `git status`, kiểm tra **không** có `.env` trong danh sách.

## Sao lưu
Gói Free của Supabase không tự sao lưu. Mở Docker Desktop, rồi chạy trong PowerShell:

```
$env:PGPASSWORD = "<mật khẩu database>"
docker run --rm -e PGPASSWORD -e PGSSLMODE=require -v ${PWD}:/backup postgres:18 pg_dump -h <host> -U postgres.<mã project> -d postgres -n public -Fc -f /backup/tutien.dump
```

## Lỗi hay gặp
- `Thiếu ... trong file .env`: file phải tên đúng là `.env` và nằm cạnh `pom.xml`.
- Không kết nối được database: kiểm tra đã chọn **Session pooler** (không phải Direct connection),
  user có dạng `postgres.<mã project>`, và project không bị tạm dừng.
- Bot không trả lời: kiểm tra đã bật MESSAGE CONTENT và bot nhìn thấy kênh.

## Xong giai đoạn 0 khi
- [ ] Bot trả lời `.ping`
- [ ] Database có bảng `guild_settings`:
      xem trong **Table Editor** trên Supabase
- [ ] Test chạy thành công
- [ ] Đã đẩy lên GitHub
