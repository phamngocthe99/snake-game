Markdown
# Game Rắn Săn Mồi (Snake Game) — JavaFX & MySQL

Module game Rắn Săn Mồi xây dựng bằng **JavaFX** kết hợp lưu trữ bảng xếp hạng Top 5 điểm cao trên **MySQL**.

## 1. Công nghệ sử dụng
* **Ngôn ngữ:** Java (JDK 21 trở lên)
* **Giao diện:** JavaFX 21.0.2 & Java Swing (`SwingNode`)
* **Quản lý thư viện:** Apache Maven
* **Cơ sở dữ liệu:** MySQL 8.0 (`mysql-connector-j`)

## 2. Cấu trúc thư mục
```text
src/main/java/com/gamehub/
├── dao/
│   ├── DatabaseConnection.java   # Cấu hình chuỗi kết nối JDBC tới MySQL
│   └── ScoreDAO.java             # Lưu điểm và truy vấn Top 5 bảng xếp hạng
└── games/snake/
    ├── Direction.java            # Enum định nghĩa 4 hướng di chuyển
    ├── SnakeModel.java           # Xử lý logic rắn, mồi, va chạm và tính điểm
    ├── SnakePanel.java           # Vẽ đồ họa game và bắt sự kiện bàn phím
    └── SnakeGame.java            # Giao diện JavaFX, chọn độ khó và hiển thị BXH
3. Hướng dẫn cài đặt và chạy dự án
Bước 1: Yêu cầu môi trường
Cài đặt JDK 21 (hoặc mới hơn) và IntelliJ IDEA.

Cài đặt MySQL Server / MySQL Workbench (hoặc XAMPP).(Lưu ý: Nếu máy chưa cài MySQL, game vẫn chạy và chơi bình thường, chỉ bỏ qua phần lưu bảng xếp hạng).

Bước 2: Khởi tạo Cơ sở dữ liệu MySQL
Mở MySQL Workbench (hoặc phpMyAdmin) và chạy đoạn lệnh SQL sau để tạo database gamehub_db:

SQL
CREATE DATABASE IF NOT EXISTS gamehub_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gamehub_db;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS scores (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    game_code VARCHAR(30) NOT NULL,
    score INT NOT NULL,
    played_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

INSERT IGNORE INTO users (id, username, password) VALUES (1, 'Player1', '123456');
Bước 3: Cấu hình kết nối trong code
Mở file src/main/java/com/gamehub/dao/DatabaseConnection.java và sửa thông tin USER, PASSWORD cho khớp với MySQL trên máy bạn:

Java
private static final String URL = "jdbc:mysql://localhost:3306/gamehub_db?useSSL=false&serverTimezone=Asia/Ho_Chi_Minh";
private static final String USER = "root";
private static final String PASSWORD = "mat_khau_mysql_cua_ban";
Bước 4: Tải thư viện Maven và chạy game
Clone dự án về máy:

Bash
git clone [https://github.com/phamngocthe99/snake-game.git](https://github.com/phamngocthe99/snake-game.git)
Mở thư mục dự án bằng IntelliJ IDEA.

Mở tab Maven ở cạnh phải màn hình -> bấm biểu tượng Reload All Maven Projects (hai mũi tên xoay tròn) để tự động tải JavaFX và MySQL Connector.

Trong tab Maven, mở rộng snake-game -> Plugins -> javafx -> nhấp đúp chuột vào javafx:run để khởi chạy game.

4. Hướng dẫn điều khiển
Phím mũi tên hoặc W / A / S / D: Điều khiển hướng rắn.

P: Tạm dừng / Tiếp tục chơi.

SPACE: Chơi lại nhanh sau khi Game Over.

5. Tích hợp vào ứng dụng tổng (GameHub)
Để nhúng game vào giao diện menu chính của nhóm:

Java
SnakeGame snakeGame = new SnakeGame();
Node gameView = snakeGame.createGameView(currentUserId); // Gắn Node vào vùng hiển thị chính
// Khi thoát game về menu:
snakeGame.stopGame();

---

