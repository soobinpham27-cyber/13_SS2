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
Ta cần chuẩn bị:
1. Eclipse
2. MySQL Workbench

Các bước test file unittest
B1. Thêm project "unittest" vào Eclipse
    Vào Eclipse=> chọn file=> chọn Open Project form File System=> ở phần import source chọn Directory=> tìm đến folder "unittest" và chọn Select folder=> chọn Finish.
B2. Thêm JUnit5, mysql-connector-j-8.4.0.jar vào classpath
    Sau khi thêm được project unittest vào Eclipse, ở phần Project Explorer chuột phải vào unittest=> chọn Build path=> chọn Configure build path=> ở mục Libraries chọn Classpath=> chọn Add External JARs=> tìm đến folder 13_SS2 và chọn mysql-connector-j-8.4.0.jar=> chọn Add Library=> chọn JUnit=> chọn Next nó sẽ hiện JUnit library version chọn JUnit 5=> chọn Finish=> chọn Apply and Close.
B3. Kết nối tới MySQL:
    Tìm đến package "util" chọn DatabaseConnection.java, ở dòng 18 và 19 lần lượt ta nhập Username và mật khẩu bên MySQL vào lần lượt trong "...." của dòng 18 và 19. Sau đó chuột phải bên trong code chọn Run as=> chọn 1 Java Application. Nếu bên mục Console nó hiện " Kết nối CSDL thất bại!" bạn cần kiểm tra lại những bước trên, Username và mật khẩu. Nếu nó hiện " Kết nối CSDL thành công!" vậy đã xong bước 3.
B4. Test các file test:
1. KhachHangDAOTest.java 
2. NhaCungCapDAOTest.java 
3. SanPhamDAOTest.java 
4. DonHangDAOTest.java 
5. ChiTietDonHangDAOTest.java 
6. TaiKhoanDAOTest.java 
Mở file bất kỳ *Test.java → Right-click → Run As → JUnit Test
