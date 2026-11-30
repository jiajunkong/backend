-- ============================================================
--  MAX 酒店 · 数据库结构
--  库：hotel_db   字符集：utf8mb4
--  说明：种子数据（房型/菜品/活动/管理员）由后端 DataInitializer 启动时自动写入
-- ============================================================

CREATE DATABASE IF NOT EXISTS hotel_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE hotel_db;

-- ---------- 用户 ----------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  username      VARCHAR(50)  NOT NULL UNIQUE COMMENT '登录名',
  password_hash VARCHAR(128) NOT NULL COMMENT 'PBKDF2 哈希',
  salt          VARCHAR(64)  NOT NULL COMMENT '盐',
  nickname      VARCHAR(50)  NULL COMMENT '昵称',
  phone         VARCHAR(20)  NULL COMMENT '手机号',
  role          VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT 'USER / ADMIN',
  points        INT          NOT NULL DEFAULT 0 COMMENT '积分',
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ---------- 房型 ----------
DROP TABLE IF EXISTS room;
CREATE TABLE room (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  name        VARCHAR(50)   NOT NULL COMMENT '房型名',
  price       DECIMAL(10,2) NOT NULL COMMENT '每晚价格',
  area        INT           NULL COMMENT '面积㎡',
  bed         VARCHAR(50)   NULL COMMENT '床型',
  capacity    INT           NULL COMMENT '可住人数',
  description VARCHAR(500)  NULL COMMENT '描述',
  image       VARCHAR(200)  NULL COMMENT '图片路径',
  tags        VARCHAR(200)  NULL COMMENT '标签，逗号分隔',
  sort        INT           NOT NULL DEFAULT 0,
  status      TINYINT       NOT NULL DEFAULT 1 COMMENT '1上架 0下架'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='房型表';

-- ---------- 菜品 ----------
DROP TABLE IF EXISTS dish;
CREATE TABLE dish (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  name        VARCHAR(50)   NOT NULL,
  price       DECIMAL(10,2) NOT NULL,
  description VARCHAR(500)  NULL,
  image       VARCHAR(200)  NULL,
  category    VARCHAR(50)   NULL COMMENT '分类：西餐/海鲜/定制',
  sort        INT           NOT NULL DEFAULT 0,
  status      TINYINT       NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品表';

-- ---------- 娱乐活动 ----------
DROP TABLE IF EXISTS activity;
CREATE TABLE activity (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  title       VARCHAR(80)   NOT NULL,
  description VARCHAR(500)  NULL,
  image       VARCHAR(200)  NULL,
  time_text   VARCHAR(100)  NULL COMMENT '活动时间描述',
  sort        INT           NOT NULL DEFAULT 0,
  status      TINYINT       NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='娱乐活动表';

-- ---------- 预订订单 ----------
DROP TABLE IF EXISTS booking;
CREATE TABLE booking (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_no   VARCHAR(32)   NOT NULL UNIQUE,
  user_id    BIGINT        NULL COMMENT '下单用户，游客为空',
  item       VARCHAR(50)   NOT NULL,
  unit       VARCHAR(10)   NOT NULL DEFAULT '晚',
  price      DECIMAL(10,2) NOT NULL,
  qty        INT           NOT NULL DEFAULT 1,
  nights     INT           NOT NULL DEFAULT 0,
  checkin    DATE          NULL,
  checkout   DATE          NULL,
  total      DECIMAL(10,2) NOT NULL,
  name       VARCHAR(50)   NOT NULL,
  phone      VARCHAR(20)   NOT NULL,
  note       VARCHAR(255)  NULL,
  status     VARCHAR(20)   NOT NULL DEFAULT '待确认',
  created_at DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_phone (phone),
  INDEX idx_user (user_id),
  INDEX idx_created (created_at),
  INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预订订单表';
