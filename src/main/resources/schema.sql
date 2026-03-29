-- =====================================================
-- 智能虚拟商品托管售卖系统 - 数据库初始化脚本
-- 数据库：virtual_goods_db
-- =====================================================

CREATE DATABASE IF NOT EXISTS virtual_goods_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE virtual_goods_db;

-- -----------------------------------------------------
-- 用户表 sys_user
-- role: 0=超管, 1=商家, 2=买家
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS sys_user (
    user_id     BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username    VARCHAR(50)  NOT NULL UNIQUE         COMMENT '登录账号',
    password    VARCHAR(100) NOT NULL                COMMENT 'BCrypt加密密码',
    balance     DECIMAL(10,2) NOT NULL DEFAULT 0.00  COMMENT '账户余额',
    role        TINYINT      NOT NULL DEFAULT 2       COMMENT '角色: 0超管 1商家 2买家',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- -----------------------------------------------------
-- 商品表 product
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS product (
    product_id  BIGINT        NOT NULL AUTO_INCREMENT COMMENT '商品ID',
    title       VARCHAR(100)  NOT NULL                COMMENT '商品名称',
    description VARCHAR(500)  DEFAULT NULL            COMMENT '商品描述/封面图URL',
    price       DECIMAL(10,2) NOT NULL                COMMENT '售价',
    stock       INT           NOT NULL DEFAULT 0      COMMENT '当前库存',
    views       INT           NOT NULL DEFAULT 0      COMMENT '浏览量（用于AI定价）',
    merchant_id BIGINT        NOT NULL                COMMENT '所属商家ID',
    create_time DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (product_id),
    KEY idx_merchant_id (merchant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- -----------------------------------------------------
-- 卡密表 license_key
-- status: 0=未使用, 1=已售出
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS license_key (
    key_id      BIGINT       NOT NULL AUTO_INCREMENT COMMENT '卡密ID',
    product_id  BIGINT       NOT NULL                COMMENT '所属商品ID',
    code        VARCHAR(200) NOT NULL                COMMENT '卡密内容',
    status      TINYINT      NOT NULL DEFAULT 0      COMMENT '状态: 0未使用 1已售出',
    order_id    BIGINT       DEFAULT NULL            COMMENT '绑定的订单ID',
    PRIMARY KEY (key_id),
    KEY idx_product_status (product_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='卡密表';

-- -----------------------------------------------------
-- 订单表 orders
-- status: 1=已完成
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS orders (
    order_id    BIGINT        NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    order_no    VARCHAR(50)   NOT NULL UNIQUE         COMMENT '订单号',
    user_id     BIGINT        NOT NULL                COMMENT '买家ID',
    product_id  BIGINT        NOT NULL                COMMENT '商品ID',
    pay_amount  DECIMAL(10,2) NOT NULL                COMMENT '实付金额',
    status      TINYINT       NOT NULL DEFAULT 1      COMMENT '状态: 1已完成',
    create_time DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (order_id),
    KEY idx_user_id (user_id),
    KEY idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- =====================================================
-- 初始测试数据
-- 密码均为 123456 的 BCrypt 加密值
-- =====================================================
INSERT IGNORE INTO sys_user (username, password, balance, role) VALUES
    ('admin',    '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 9999.00, 0),
    ('seller1',  '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 0.00,    1),
    ('buyer1',   '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 500.00,  2);

-- =====================================================
-- 商品初始数据
-- =====================================================
INSERT IGNORE INTO product (product_id, title, description, price, stock, views, merchant_id) VALUES
    (101, '黑神话：悟空 Steam 激活码',    'http://localhost:8080/images/heishenhua.jpg', 268.00,  10, 1232, 2),
    (102, '英雄联盟 10000 点券兑换码',    'http://localhost:8080/images/lol.jpg',        98.50,  20, 877,  2),
    (103, '无畏契约 终极皮肤礼包',        'http://localhost:8080/images/valorant.jpg',   398.00,  8, 367,  2),
    (201, '哔哩哔哩 年度大会员',          'http://localhost:8080/images/bili.jpg',        98.00,  15, 3227, 3),
    (202, '百度网盘 SVIP 季卡',           'http://localhost:8080/images/baidu.jpg',       90.00,   5, 6,    3),
    (203, 'JetBrains 全家桶 一年授权',    'http://localhost:8080/images/jb.jpg',         688.00,   5, 147,  3),
    (204, '爱奇艺VIP年卡',               'http://localhost:8080/images/iqiyi.jpg',       120.00,   5, 15,   2);

-- =====================================================
-- 卡密初始数据（每个商品各5张可用卡密）
-- =====================================================
INSERT IGNORE INTO license_key (product_id, code, status) VALUES
    -- 黑神话：悟空 (product_id=101)
    (101, 'BSHUA-A1B2-C3D4-E5F6', 0),
    (101, 'BSHUA-G7H8-I9J0-K1L2', 0),
    (101, 'BSHUA-M3N4-O5P6-Q7R8', 0),
    (101, 'BSHUA-S9T0-U1V2-W3X4', 0),
    (101, 'BSHUA-Y5Z6-A7B8-C9D0', 0),
    -- 英雄联盟点券 (product_id=102)
    (102, 'LOL10K-A1B2-C3D4-E5F6', 0),
    (102, 'LOL10K-G7H8-I9J0-K1L2', 0),
    (102, 'LOL10K-M3N4-O5P6-Q7R8', 0),
    (102, 'LOL10K-S9T0-U1V2-W3X4', 0),
    (102, 'LOL10K-Y5Z6-A7B8-C9D0', 0),
    -- 无畏契约 (product_id=103)
    (103, 'VALO-A1B2-C3D4-E5F6', 0),
    (103, 'VALO-G7H8-I9J0-K1L2', 0),
    (103, 'VALO-M3N4-O5P6-Q7R8', 0),
    (103, 'VALO-S9T0-U1V2-W3X4', 0),
    (103, 'VALO-Y5Z6-A7B8-C9D0', 0),
    -- 哔哩哔哩大会员 (product_id=201)
    (201, 'BILI-A1B2-C3D4-E5F6', 0),
    (201, 'BILI-G7H8-I9J0-K1L2', 0),
    (201, 'BILI-M3N4-O5P6-Q7R8', 0),
    (201, 'BILI-S9T0-U1V2-W3X4', 0),
    (201, 'BILI-Y5Z6-A7B8-C9D0', 0),
    -- 百度网盘SVIP (product_id=202)
    (202, 'BDPAN-A1B2-C3D4-E5F6', 0),
    (202, 'BDPAN-G7H8-I9J0-K1L2', 0),
    (202, 'BDPAN-M3N4-O5P6-Q7R8', 0),
    (202, 'BDPAN-S9T0-U1V2-W3X4', 0),
    (202, 'BDPAN-Y5Z6-A7B8-C9D0', 0),
    -- JetBrains (product_id=203)
    (203, 'JB-ALL-A1B2-C3D4-E5F6', 0),
    (203, 'JB-ALL-G7H8-I9J0-K1L2', 0),
    (203, 'JB-ALL-M3N4-O5P6-Q7R8', 0),
    (203, 'JB-ALL-S9T0-U1V2-W3X4', 0),
    (203, 'JB-ALL-Y5Z6-A7B8-C9D0', 0),
    -- 爱奇艺VIP (product_id=204)
    (204, 'IQIYI-A1B2-C3D4-E5F6', 0),
    (204, 'IQIYI-G7H8-I9J0-K1L2', 0),
    (204, 'IQIYI-M3N4-O5P6-Q7R8', 0),
    (204, 'IQIYI-S9T0-U1V2-W3X4', 0),
    (204, 'IQIYI-Y5Z6-A7B8-C9D0', 0);
