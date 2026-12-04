# AircraftWar（实验四：排行榜）

## 功能
- 三种难度独立排行榜（ListView + BaseAdapter）
- 游戏结束输入昵称，成绩写入 SQLite（rank.db / rank 表）
- 支持逐条删除、按分数倒序

## 技术要点
- DAO 模式：ScoreDao 接口 + FileScoreDao / SQLiteScoreDao 两套实现
- DaoFactory 一行切换存储方式
- 数据视图分离：Adapter 只管显示，Activity 负责读写

## 运行
Android Studio 打开，最低 API 30，直接 Run。
