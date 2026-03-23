-- 智能仓库管理系统数据库
CREATE DATABASE IF NOT EXISTS warehouse_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE warehouse_db;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
  id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
  username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '登录账号',
  password    VARCHAR(100) NOT NULL COMMENT 'BCrypt密码',
  real_name   VARCHAR(50)  COMMENT '真实姓名',
  role        VARCHAR(20)  NOT NULL DEFAULT 'STAFF' COMMENT 'ADMIN/STAFF/FINANCE',
  phone       VARCHAR(20)  COMMENT '手机号',
  avatar      VARCHAR(255) COMMENT '头像URL',
  status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='用户表';

-- 货物分类
CREATE TABLE IF NOT EXISTS goods_category (
  id          BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
  name        VARCHAR(50) NOT NULL COMMENT '分类名称',
  icon        VARCHAR(50) COMMENT '图标',
  sort        INT         NOT NULL DEFAULT 0,
  create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='货物分类';

-- 货物信息
CREATE TABLE IF NOT EXISTS goods (
  id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
  category_id BIGINT       COMMENT '分类ID',
  name        VARCHAR(100) NOT NULL COMMENT '货物名称',
  sku         VARCHAR(50)  UNIQUE COMMENT '编码/SKU',
  unit        VARCHAR(20)  COMMENT '单位',
  specs       VARCHAR(100) COMMENT '规格型号',
  barcode     VARCHAR(50)  COMMENT '条形码',
  remark      VARCHAR(255) COMMENT '备注',
  status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1正常 0停用',
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='货物信息';

-- 库存表
CREATE TABLE IF NOT EXISTS inventory (
  id          BIGINT   NOT NULL AUTO_INCREMENT PRIMARY KEY,
  goods_id    BIGINT   NOT NULL UNIQUE COMMENT '货物ID',
  location    VARCHAR(50) COMMENT '库位',
  quantity    INT      NOT NULL DEFAULT 0 COMMENT '当前库存',
  warning_min INT      NOT NULL DEFAULT 10 COMMENT '低库存预警值',
  warning_max INT      NOT NULL DEFAULT 1000 COMMENT '高库存预警值',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='库存表';

-- 入库单
CREATE TABLE IF NOT EXISTS inbound_order (
  id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
  order_no    VARCHAR(32)  NOT NULL UNIQUE COMMENT '入库单号',
  goods_id    BIGINT       NOT NULL COMMENT '货物ID',
  quantity    INT          NOT NULL COMMENT '入库数量',
  supplier    VARCHAR(100) COMMENT '供应商',
  operator_id BIGINT       COMMENT '操作人',
  status      VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED',
  approver_id BIGINT       COMMENT '审批人',
  remark      VARCHAR(255) COMMENT '备注',
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  approve_time DATETIME    COMMENT '审批时间'
) ENGINE=InnoDB COMMENT='入库单';

-- 出库单
CREATE TABLE IF NOT EXISTS outbound_order (
  id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
  order_no    VARCHAR(32)  NOT NULL UNIQUE COMMENT '出库单号',
  goods_id    BIGINT       NOT NULL COMMENT '货物ID',
  quantity    INT          NOT NULL COMMENT '出库数量',
  recipient   VARCHAR(100) COMMENT '领用人/收货方',
  operator_id BIGINT       COMMENT '申请人',
  status      VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED',
  approver_id BIGINT       COMMENT '审批人',
  remark      VARCHAR(255) COMMENT '备注',
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  approve_time DATETIME    COMMENT '审批时间'
) ENGINE=InnoDB COMMENT='出库单';

-- 盘点任务
CREATE TABLE IF NOT EXISTS stocktake (
  id          BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
  task_no     VARCHAR(32) NOT NULL UNIQUE COMMENT '盘点任务号',
  status      VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/IN_PROGRESS/FINISHED',
  operator_id BIGINT      COMMENT '发起人',
  remark      VARCHAR(255) COMMENT '备注',
  create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  finish_time DATETIME    COMMENT '完成时间'
) ENGINE=InnoDB COMMENT='盘点任务';

-- 盘点明细
CREATE TABLE IF NOT EXISTS stocktake_detail (
  id          BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  task_id     BIGINT NOT NULL COMMENT '盘点任务ID',
  goods_id    BIGINT NOT NULL COMMENT '货物ID',
  system_qty  INT    NOT NULL DEFAULT 0 COMMENT '系统数量',
  actual_qty  INT    COMMENT '实际数量',
  diff_qty    INT    COMMENT '差异数量'
) ENGINE=InnoDB COMMENT='盘点明细';

-- 补货申请
CREATE TABLE IF NOT EXISTS replenishment (
  id           BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
  goods_id     BIGINT       NOT NULL COMMENT '货物ID',
  quantity     INT          NOT NULL COMMENT '申请数量',
  reason       VARCHAR(255) COMMENT '申请原因',
  applicant_id BIGINT       COMMENT '申请人',
  approver_id  BIGINT       COMMENT '审批人',
  status       VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED',
  create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  approve_time DATETIME     COMMENT '审批时间'
) ENGINE=InnoDB COMMENT='补货申请';

-- 操作日志
CREATE TABLE IF NOT EXISTS operation_log (
  id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_id     BIGINT       COMMENT '操作人',
  username    VARCHAR(50)  COMMENT '操作人账号',
  module      VARCHAR(50)  COMMENT '模块',
  action      VARCHAR(100) COMMENT '操作描述',
  detail      TEXT         COMMENT '详情',
  ip          VARCHAR(50)  COMMENT 'IP地址',
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='操作日志';

-- 初始数据
INSERT INTO users (username, password, real_name, role) VALUES
  ('admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '超级管理员', 'ADMIN');
-- 默认密码: admin123

INSERT INTO goods_category (name, icon, sort) VALUES
  ('电子设备', 'monitor', 1),
  ('办公耗材', 'printer', 2),
  ('原材料',   'package', 3),
  ('成品货物', 'box',     4),
  ('危险品',   'alert',   5);
