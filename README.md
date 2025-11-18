# Arkanoid Game

Đây là một dự án game Arkanoid được xây dựng bằng Java và JavaFX trong môn học Lập trình hướng đối tượng.

## Tính năng

- Lối chơi Arkanoid cổ điển.
- Theo dõi và hiển thị điểm số.
- Lưu trữ điểm cao.
- Âm thanh và nhạc nền.

## Công nghệ sử dụng

- **Ngôn ngữ:** Java 11+
- **Framework:** JavaFX
- **Build tool:** Apache Maven

## Cách chạy dự án

### Yêu cầu

- Đã cài đặt JDK (phiên bản 11 trở lên).
- Đã cài đặt Apache Maven.

### Hướng dẫn

1.  Clone repository này về máy của bạn.
2.  Mở terminal hoặc command prompt tại thư mục gốc của dự án.
3.  Chạy lệnh sau:

    ```bash
    mvn clean javafx:run
    ```
4. Trò chơi sẽ bắt đầu.

## Luật chơi

- Sử dụng chuột để di chuyển thanh đỡ (paddle) ở cuối màn hình.
- Đừng để bóng rơi xuống dưới cùng.
- Phá vỡ tất cả các viên gạch ở phía trên để qua màn.

## Cấu trúc dự án

```
myProject/
├─ src/
│  ├─ main/
│  │  ├─ java/
│  │  │  └─ org/
│  │  │     └─ arkanoid/
│  │  │        └─ arkanoid/
│  │  │           └─ myProject/
│  │  │              ├─ GameRunner/
│  │  │              │  └─ `Main.java`                       # Điểm khởi chạy (JavaFX Application, start game loop, set scene)
│  │  │              │
│  │  │              ├─ Models/                               # Các mô hình game (GameObject, Ball, Paddle, Brick, PowerUp, factory)
│  │  │              │  ├─ `GameObject.java`
│  │  │              │  ├─ `MovableObject.java`
│  │  │              │  ├─ `GameObjectFactory.java`
│  │  │              │  ├─ `Ball.java`
│  │  │              │  ├─ `Paddle.java`
│  │  │              │  ├─ `Bullet.java`
│  │  │              │  ├─ `Brick.java`
│  │  │              │  ├─ `NormalBrick.java`
│  │  │              │  ├─ `StrongBrick.java`
│  │  │              │  ├─ `SuperStrongBrick.java`
│  │  │              │  ├─ `UnbreakableBrick.java`
│  │  │              │  ├─ `PowerUp.java`
│  │  │              │  ├─ `ExpandPaddlePowerUp.java`
│  │  │              │  ├─ `FastBallPowerUp.java`
│  │  │              │  └─ `LaserPowerUp.java`
│  │  │              │
│  │  │              ├─ System/                               # Điều phối chính: scene, input, trạng thái, quản lý controls
│  │  │              │  ├─ `GameWorldManager.java`            # Trung tâm orchestrator: chuyển scene, update world
│  │  │              │  ├─ `InputHandler.java`                # Quản lý phím/chuột và mapping input
│  │  │              │  ├─ `StatesManager.java`               # Quản lý trạng thái game (menu, playing, paused...)
│  │  │              │  │
│  │  │              │  ├─ Controller/                         # Chứa các controllers quản lý các phần khác nhau của game
│  │  │              │  │  ├─ `GameManager.java`               # Controller tổng (state machine)
│  │  │              │  │  ├─ `CurrentState.java`
│  │  │              │  │  ├─ `GameState.java`
│  │  │              │  │  ├─ Menu/                           # Quản lý menu và UI menu
│  │  │              │  │  │  ├─ `MenuManager.java`
│  │  │              │  │  │  └─ `MenuGraphicController.java`
│  │  │              │  │  ├─ Level/                          # Cấu hình level và tiến trình
│  │  │              │  │  │  ├─ `LevelConfig.java`
│  │  │              │  │  │  └─ `LevelProgress.java`
│  │  │              │  │  └─ Screen/                         # Các màn hình (mỗi màn hình 1 Scene)
│  │  │              │  │     ├─ `GameOverScreen.java`
│  │  │              │  │     ├─ `HelpScreen.java`
│  │  │              │  │     ├─ `HighScoreScreen.java`
│  │  │              │  │     ├─ `LevelSelectScreen.java`
│  │  │              │  │     ├─ `NameEntryScreen.java`
│  │  │              │  │     ├─ `NextLevelScreen.java`
│  │  │              │  │     ├─ `PausedScreen.java`
│  │  │              │  │     └─ `SettingScreen.java`
│  │  │              │  │
│  │  │              │  ├─ GameControl/
│  │  │              │  │  ├─ `CollisionControl.java`         # Xử lý va chạm
│  │  │              │  │  ├─ `GameplayControl.java`          # Logic gameplay chung
│  │  │              │  │  ├─ `InitControl.java`              # Khởi tạo level / objects
│  │  │              │  │  ├─ `InputControl.java`             # Kết nối input -> hành vi game
│  │  │              │  │  ├─ `LevelControl.java`             # Quản lý chuyển level, tiến trình
│  │  │              │  │  └─ `PowerUpControl.java`           # Logic power-up
│  │  │              │  │
│  │  │              │  ├─ LoadAssets/                         # Tải tài nguyên (ảnh, âm thanh)
│  │  │              │  │  ├─ `ImageLoader.java`               # Load hình ảnh từ resources
│  │  │              │  │  └─ `MusicService.java`              # Phát BGM, quản lý âm thanh
│  │  │              │  │
│  │  │              │  └─ UserDatabase/                       # Lưu trữ dữ liệu người chơi
│  │  │              │     └─ `HighScoreService.java`
│  │  │              │
│  │  │              └─ View/                                 # Lớp liên quan render/animation/UI nhỏ
│  │  │                 ├─ `Render.java`
│  │  │                 ├─ `AnimatedImageView.java`
│  │  │                 ├─ `AnimationManager.java`
│  │  │                 └─ `StatusBar.java`
│  │  │
│  │  └─ resources/                                           # (src/main/resources) assets: images, sounds, levels...
│  │
│  └─ test/                                                   # Tests (nếu có)
│
└─ pom.xml                                                    # Maven build, dependencies, plugin
```
## Thành viên nhóm
- Trần Minh Anh
- Vũ Thị Huyền Chang
- Lê Thị Nhung
- Nguyễn Minh Sơn
---

## Video demo game
[▶️ Watch Demo](https://youtu.be/vXMSvtt-m6c)

