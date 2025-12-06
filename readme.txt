HƯỚNG DẪN VẬN HÀNH ỨNG DỤNG QUẢN LÝ CỬA HÀNG GIÀY DÉP
Ta cần chuẩn bị :
1. file 13_SS2.zip
2. MySQL Workbench
3. Eclipse

Sau khi tải file 13_SS2.zip và giải nén thành công ta sẽ có folder 13_SS2, ta cần chú ý:
1. QLGiayDep
2. db.sql
3. mysql-connector-j-8.4.0.jar

Các bước để vận hành ứng dụng
B1. Khởi động server:
    Vào MySQL WorkBench, ở phần MySQL Connections chọn biểu tượng dấu cộng, ở phần Connection Name nhập shoe_shop, Connection Method để Standard, Hostname: 127.0.0.1, Port: 3306, Username bạn có thể tự đặt hoặc để mặc định là "root", Mật khẩu lúc bạn tải MySQL WorkBench bạn đã tạo mật khẩu giờ bấm Clear và sau đó bấm OK, nó sẽ hiện bảng cần bạn nhập lại mật khẩu nhập xong và đăng nhập.
    Sau khi đăng nhập, chọn File=> Open SQL script=> tìm đến folder 13_SS2 và chọn file db.sql=>  Ctrl+S để lưu=> Excute.

B2. Thêm project QLGiayDep vào Eclipse:
    Vào Eclipse=> chọn file=> chọn Open Project form File System=> ở phần import source chọn Directory=> tìm đến folder QLGiayDep và chọn Select folder=> chọn Finish.

B3. Thêm mysql-connector-j-8.4.0.jar vào Classpath của project:
    Sau khi thêm được project QLGiayDep vào Eclipse, ở phần Project Explorer chuột phải vào QLGiayDep=> chọn Build path=> chọn Configure build path=> ở mục Libraries chọn Classpath=> chọn Add External JARs=> tìm đến folder 13_SS2 và chọn mysql-connector-j-8.4.0.jar=> chọn Apply and Close.

B4. Kết nối tới MySQL:
    Tìm đến package "util" chọn DatabaseConnection.java, ở dòng 18 và 19 lần lượt ta nhập Username và mật khẩu bên MySQL vào lần lượt trong "...." của dòng 18 và 19. Sau đó chuột phải bên trong code chọn Run as=> chọn 1 Java Application. Nếu bên mục Console nó hiện " Kết nối CSDL thất bại!" bạn cần kiểm tra lại những bước trên, Username và mật khẩu. Nếu nó hiện " Kết nối CSDL thành công!" vậy đã xong bước 4.

B5. Khởi động ứng dụng quản lý cửa hàng giày dép:
    Tìm đến package "view" chọn LoginFrame.java=> chuột phải bên trong code chọn Run as=> chọn 1 Java Application. Nó sẽ hiện ra giao diện ứng dụng quản lý cửa hàng giày dép.
------------------------------------------------------------
UNIT TEST CHO 6 DAO CỦA DỰ ÁN QUẢN LÝ GIÀY DÉP

Folder [unit test] gồm 6 file kiểm thử JUnit 4:
1. KhachHangDAOTest.java : CRUD, search, taoMaKHMoi
2. NhaCungCapDAOTest.java : CRUD, search, taoMaNCCMoi
3. SanPhamDAOTest.java : CRUD, search, tồn kho (capNhatTonKho), taoMaSPMoi
4. DonHangDAOTest.java : thêm đơn (auto-generate MaDH), thêm đơn có chi tiết (kiểm tra rollback), getAll, findById
5. ChiTietDonHangDAOTest.java : get by order, delete by order (âm), insert với FK thiếu (âm) + case dương (có thể bật)
6. TaiKhoanDAOTest.java : đăng nhập đúng/sai (trả về vaiTro hoặc null)

Mỗi file bao phủ các ca CRUD, tìm kiếm, phát sinh mã (KH/NCC/SP), và một số hành vi nghiệp vụ (giao dịch đơn hàng, cập nhật tồn kho, đăng nhập).

Ta cần chuẩn bị:
- JDK 17+ (dự án đang dùng JavaSE-21, tương thích JUnit 4)
- JUnit 4 trong classpath
- CSDL theo db.sql đã được tạo và thông số kết nối đúng trong util.DatabaseConnection (URL/USER/PASSWORD)
Thêm dependency:
Maven:
<dependency>
  <groupId>junit</groupId>
  <artifactId>junit</artifactId>
  <version>4.13.2</version>
  <scope>test</scope>
</dependency>

Gradle:
testImplementation 'junit:junit:4.13.2'

CÁCH CHẠY TEST
- IDE: Mở file bất kỳ *Test.java → Right-click → Run As → JUnit Test
- Maven: mvn -q test
- Gradle: gradle test hoặc ./gradlew test
- Chạy một class:
  Maven: mvn -Dtest=SanPhamDAOTest test
  Gradle: gradle test --tests dao.SanPhamDAOTest

LƯU Ý DỮ LIỆU & KHÓA NGOẠI (FK)
- DonHang/ChiTietDonHang tham chiếu SanPham (MaSP) và có thể tham chiếu KhachHang (MaKH).
- Các test đã bao gồm case âm (ví dụ thêm chi tiết với MaSP không tồn tại) để xác nhận rollback.
- Khi muốn kiểm thử case dương với FK (thêm chi tiết thành công):
  1. Tạo trước một sản phẩm hợp lệ (vd SP001) bằng SanPhamDAOTest hoặc script db.sql.
  2. Mở comment test tích cực trong ChiTietDonHangDAOTest và thay existingSP bằng mã có thật.

DỌN DỮ LIỆU TEST
- Mỗi test class tự dọn dữ liệu bằng cách xóa mã *_TEST_* trước/sau khi chạy.
- Có thể thêm @After để xoá bổ sung nếu hệ thống không rollback.

PHÂN LOẠI TEST
- Các test hiện tại chạm DB thật → gần với integration test. Nếu muốn đúng nghĩa unit test, tách interface repo và mock kết nối bằng Mockito/H2.