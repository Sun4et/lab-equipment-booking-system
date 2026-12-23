-- ============================================================
-- 实验室设备预约与管理系统 数据库初始化脚本
-- MySQL 8.x  |  数据库：lab_equipment_booking
-- 说明：脚本会重建全部表并写入演示数据，重复执行即可重置系统。
-- ============================================================

CREATE DATABASE IF NOT EXISTS lab_equipment_booking
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE lab_equipment_booking;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS equipment_booking;
DROP TABLE IF EXISTS announcement;
DROP TABLE IF EXISTS equipment;
DROP TABLE IF EXISTS laboratory;
DROP TABLE IF EXISTS equipment_category;
DROP TABLE IF EXISTS sys_user;

SET FOREIGN_KEY_CHECKS = 1;

-- ------------------------------------------------------------
-- 1. 用户表
-- ------------------------------------------------------------
CREATE TABLE sys_user
(
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username    VARCHAR(30)  NOT NULL COMMENT '登录用户名',
    password    VARCHAR(100) NOT NULL COMMENT 'BCrypt加密密码',
    real_name   VARCHAR(50)  NOT NULL COMMENT '真实姓名',
    user_no     VARCHAR(30)  DEFAULT NULL COMMENT '学号/工号',
    department  VARCHAR(80)  DEFAULT NULL COMMENT '院系/部门',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号码',
    email       VARCHAR(80)  DEFAULT NULL COMMENT '电子邮箱',
    role        VARCHAR(20)  NOT NULL DEFAULT 'STUDENT' COMMENT '角色：STUDENT/TEACHER/ADMIN',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1启用 0禁用',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_username (username),
    UNIQUE KEY uk_user_no (user_no),
    KEY idx_user_role (role)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='系统用户表';

-- ------------------------------------------------------------
-- 2. 设备分类表
-- ------------------------------------------------------------
CREATE TABLE equipment_category
(
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    name        VARCHAR(50)  NOT NULL COMMENT '分类名称',
    description VARCHAR(255) DEFAULT NULL COMMENT '分类描述',
    sort_order  INT          NOT NULL DEFAULT 0 COMMENT '排序号，越小越靠前',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_category_name (name)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='设备分类表';

-- ------------------------------------------------------------
-- 3. 实验室表
-- ------------------------------------------------------------
CREATE TABLE laboratory
(
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '实验室ID',
    name        VARCHAR(60)  NOT NULL COMMENT '实验室名称',
    location    VARCHAR(120) NOT NULL COMMENT '所在位置',
    description VARCHAR(255) DEFAULT NULL COMMENT '实验室简介',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1开放 0停用',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_lab_name (name)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='实验室表';

-- ------------------------------------------------------------
-- 4. 设备表
-- ------------------------------------------------------------
CREATE TABLE equipment
(
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '设备ID',
    name        VARCHAR(80)  NOT NULL COMMENT '设备名称',
    model       VARCHAR(80)  DEFAULT NULL COMMENT '设备型号',
    category_id BIGINT       NOT NULL COMMENT '设备分类ID',
    lab_id      BIGINT       NOT NULL COMMENT '所属实验室ID',
    total_stock INT          NOT NULL DEFAULT 1 COMMENT '可预约总数量',
    status      VARCHAR(20)  NOT NULL DEFAULT 'AVAILABLE' COMMENT '状态：AVAILABLE可预约/MAINTENANCE维护中/DISABLED停用',
    description VARCHAR(500) DEFAULT NULL COMMENT '设备描述',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_equipment_category (category_id),
    KEY idx_equipment_lab (lab_id),
    KEY idx_equipment_status (status),
    CONSTRAINT fk_equipment_category FOREIGN KEY (category_id) REFERENCES equipment_category (id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_equipment_lab FOREIGN KEY (lab_id) REFERENCES laboratory (id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='设备信息表';

-- ------------------------------------------------------------
-- 5. 设备预约表
-- ------------------------------------------------------------
CREATE TABLE equipment_booking
(
    id               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '预约ID',
    booking_no       VARCHAR(32)  NOT NULL COMMENT '预约单号',
    user_id          BIGINT       NOT NULL COMMENT '预约人ID',
    equipment_id     BIGINT       NOT NULL COMMENT '设备ID',
    quantity         INT          NOT NULL DEFAULT 1 COMMENT '预约数量',
    start_time       DATETIME     NOT NULL COMMENT '开始时间',
    end_time         DATETIME     NOT NULL COMMENT '结束时间',
    purpose          VARCHAR(255) NOT NULL COMMENT '预约用途',
    status           VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING待审批/APPROVED已通过/REJECTED已驳回/CANCELLED已取消/COMPLETED已归还',
    approval_comment VARCHAR(255) DEFAULT NULL COMMENT '审批意见',
    approver_id      BIGINT       DEFAULT NULL COMMENT '审批人ID',
    approve_time     DATETIME     DEFAULT NULL COMMENT '审批时间',
    return_time      DATETIME     DEFAULT NULL COMMENT '归还时间',
    create_time      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_booking_no (booking_no),
    KEY idx_booking_user (user_id),
    KEY idx_booking_equipment (equipment_id),
    KEY idx_booking_status (status),
    KEY idx_booking_time (equipment_id, start_time, end_time),
    CONSTRAINT fk_booking_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_booking_equipment FOREIGN KEY (equipment_id) REFERENCES equipment (id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_booking_approver FOREIGN KEY (approver_id) REFERENCES sys_user (id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='设备预约表';

-- ------------------------------------------------------------
-- 6. 公告表
-- ------------------------------------------------------------
CREATE TABLE announcement
(
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    title        VARCHAR(120) NOT NULL COMMENT '公告标题',
    content      TEXT         NOT NULL COMMENT '公告内容',
    publisher_id BIGINT       NOT NULL COMMENT '发布人ID',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1已发布 0草稿',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_announcement_status (status),
    KEY idx_announcement_publisher (publisher_id),
    CONSTRAINT fk_announcement_publisher FOREIGN KEY (publisher_id) REFERENCES sys_user (id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='系统公告表';

-- ============================================================
-- 演示数据
-- 默认密码均为 123456（BCrypt 加密保存）
-- ============================================================
INSERT INTO sys_user (id, username, password, real_name, user_no, department, phone, email, role, status, create_time)
VALUES (1, 'admin', '$2a$10$TgOtTg6HzZ/n5wBYYHoAQeLoxOixweNTGDUjZl5FMRI1SEGZhZd1C', '系统管理员', 'A0001', '实验室管理中心', '13800000001', 'admin@lab.edu.cn', 'ADMIN', 1, DATE_SUB(NOW(), INTERVAL 90 DAY)),
       (2, 'teacher', '$2a$10$TgOtTg6HzZ/n5wBYYHoAQeLoxOixweNTGDUjZl5FMRI1SEGZhZd1C', '张明远', 'T2001', '电子信息学院', '13800000002', 'zhangmy@lab.edu.cn', 'TEACHER', 1, DATE_SUB(NOW(), INTERVAL 80 DAY)),
       (3, 'teacher2', '$2a$10$TgOtTg6HzZ/n5wBYYHoAQeLoxOixweNTGDUjZl5FMRI1SEGZhZd1C', '李思琪', 'T2002', '计算机学院', '13800000003', 'lisiqi@lab.edu.cn', 'TEACHER', 1, DATE_SUB(NOW(), INTERVAL 75 DAY)),
       (4, 'student', '$2a$10$TgOtTg6HzZ/n5wBYYHoAQeLoxOixweNTGDUjZl5FMRI1SEGZhZd1C', '王小雨', '2023010101', '电子信息学院', '13800000004', 'wangxy@stu.edu.cn', 'STUDENT', 1, DATE_SUB(NOW(), INTERVAL 60 DAY)),
       (5, 'student2', '$2a$10$TgOtTg6HzZ/n5wBYYHoAQeLoxOixweNTGDUjZl5FMRI1SEGZhZd1C', '陈浩然', '2023010102', '计算机学院', '13800000005', 'chenhr@stu.edu.cn', 'STUDENT', 1, DATE_SUB(NOW(), INTERVAL 58 DAY)),
       (6, 'student3', '$2a$10$TgOtTg6HzZ/n5wBYYHoAQeLoxOixweNTGDUjZl5FMRI1SEGZhZd1C', '赵一诺', '2023010103', '电子信息学院', '13800000006', 'zhaoyn@stu.edu.cn', 'STUDENT', 0, DATE_SUB(NOW(), INTERVAL 55 DAY));

INSERT INTO equipment_category (id, name, description, sort_order)
VALUES (1, '电子测量仪器', '示波器、信号发生器、稳压电源等电子测量设备', 1),
       (2, '计算机与网络设备', '台式计算机、交换机、服务器及开发板等', 2),
       (3, '光学与物理实验设备', '光学平台、分光计、激光器等物理实验设备', 3),
       (4, '机械加工与制造设备', '3D打印机、激光切割机等加工制造设备', 4),
       (5, '通用实验工具', '万用表、焊台、实验箱等通用工具', 5);

INSERT INTO laboratory (id, name, location, description, status)
VALUES (1, '电子技术实验室', '实验楼A-301', '面向电子信息类专业的电路、信号与电子测量实验', 1),
       (2, '计算机实验室', '实验楼B-402', '配备高性能台式计算机与网络设备，支持软件与网络实验', 1),
       (3, '光学物理实验室', '实验楼C-205', '提供光学平台、分光计等光学与大学物理实验设备', 1),
       (4, '智能制造实验室', '实训中心D-101', '面向增材制造与机械加工的综合实训实验室', 1),
       (5, '智能硬件创新实验室', '实验楼A-405', '支持嵌入式开发、单片机与智能硬件创新项目', 1);

INSERT INTO equipment (id, name, model, category_id, lab_id, total_stock, status, description)
VALUES (1, '数字示波器', 'RIGOL DS1054Z', 1, 1, 12, 'AVAILABLE', '4通道数字示波器，带宽50MHz，支持信号采集与波形分析'),
       (2, '直流稳压电源', 'RIGOL DP832', 1, 1, 20, 'AVAILABLE', '三路可编程直流稳压电源，满足电路实验供电需求'),
       (3, '函数信号发生器', 'RIGOL DG1022Z', 1, 1, 10, 'AVAILABLE', '双通道函数信号发生器，支持任意波形输出'),
       (4, '台式计算机', 'Lenovo ThinkCentre M90t', 2, 2, 40, 'AVAILABLE', 'i7处理器/16GB内存/512GB固态硬盘，预装开发环境'),
       (5, '千兆交换机', 'HUAWEI S5735-L24T', 2, 2, 6, 'AVAILABLE', '24口千兆以太网交换机，用于网络组建实验'),
       (6, '嵌入式开发板', 'STM32F407 Discovery', 2, 5, 25, 'AVAILABLE', '基于ARM Cortex-M4的嵌入式开发平台'),
       (7, '光学平台', 'ZPT-GS-12', 3, 3, 4, 'AVAILABLE', '气浮隔振光学平台，台面尺寸1200mm×800mm'),
       (8, '分光计', 'JJY-1', 3, 3, 8, 'AVAILABLE', '用于棱镜折射率、光栅常数等光学实验'),
       (9, '3D打印机', 'Creality Ender-3 V3', 4, 4, 6, 'AVAILABLE', '桌面级熔融沉积3D打印机，成型尺寸220×220×250mm'),
       (10, '激光切割机', 'LC-4060', 4, 4, 2, 'MAINTENANCE', 'CO2激光切割机，正在维护保养，暂停预约'),
       (11, '数字万用表', 'FLUKE 17B+', 5, 1, 25, 'AVAILABLE', '高精度数字万用表，支持电压、电流、电阻测量'),
       (12, '恒温焊台', 'Quick T12', 5, 1, 16, 'DISABLED', '数显恒温焊台，因设备老化暂时停用'),
       (13, '单片机实验箱', 'STM32实验箱', 5, 5, 15, 'AVAILABLE', '集成LED、按键、传感器等模块的单片机实验平台'),
       (14, '频谱分析仪', 'RIGOL RSA3015N', 1, 1, 3, 'AVAILABLE', '频谱分析仪，频率范围9kHz-1.5GHz'),
       (15, '逻辑分析仪', 'Kingst LA1010', 1, 1, 8, 'AVAILABLE', '16通道逻辑分析仪，用于数字电路时序分析');

INSERT INTO announcement (id, title, content, publisher_id, status, create_time, update_time)
VALUES (1, '实验室设备预约系统上线试运行通知',
        '各位老师、同学：\n实验室设备预约与管理系统现已上线试运行。即日起，电子技术实验室、计算机实验室、光学物理实验室等场所的设备均通过本系统在线预约。\n预约流程：提交预约申请 → 教师/管理员审批 → 按预约时间使用设备 → 使用结束后点击“归还设备”。\n请如实填写预约用途，并严格按照预约时间使用设备。',
        1, 1, DATE_SUB(NOW(), INTERVAL 12 DAY), DATE_SUB(NOW(), INTERVAL 12 DAY)),
       (2, '实验室开放时间与预约规则说明',
        '1. 实验室开放时间为周一至周日 08:00-21:30。\n2. 学生预约需至少提前 1 小时提交，经教师或管理员审批通过后方可使用设备。\n3. 教师预约由管理员审批。\n4. 预约通过后如无法按时使用，请在预约开始前取消；使用结束后请及时归还设备。\n5. 同一时间段设备预约数量不能超过设备可预约总数量。',
        1, 1, DATE_SUB(NOW(), INTERVAL 8 DAY), DATE_SUB(NOW(), INTERVAL 8 DAY)),
       (3, '设备使用安全须知',
        '请在使用设备前仔细阅读设备说明，严格遵守实验室安全管理制度：\n1. 使用激光切割机、3D打印机等设备时，须有指导教师在现场指导；\n2. 严禁私自拆卸设备或更改设备参数；\n3. 发现设备异常应立即停止使用并联系实验室管理员；\n4. 实验结束后请关闭电源、整理台面并确认设备状态正常。',
        2, 1, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY)),
       (4, '关于激光切割机维护的通知',
        '激光切割机（LC-4060）目前处于维护保养状态，暂时无法预约。维护完成后将恢复开放，请关注系统公告。',
        1, 1, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY)),
       (5, '期末实验室设备清点安排（草稿）',
        '期末将至，实验室将于下周开展设备清点工作，具体时间安排另行通知。',
        1, 0, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY));

-- 演示预约数据：状态流转覆盖全部状态
INSERT INTO equipment_booking (booking_no, user_id, equipment_id, quantity, start_time, end_time, purpose, status,
                               approval_comment, approver_id, approve_time, return_time, create_time, update_time)
VALUES (CONCAT('BK', DATE_FORMAT(NOW(), '%Y%m%d'), '0001'), 4, 2, 2,
        TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '09:00:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '12:00:00'),
        '电路分析实验电源使用', 'COMPLETED', '同意，请按时归还', 2,
        DATE_SUB(NOW(), INTERVAL 4 DAY), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '11:50:00'),
        DATE_SUB(NOW(), INTERVAL 5 DAY), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '11:50:00')),
       (CONCAT('BK', DATE_FORMAT(NOW(), '%Y%m%d'), '0002'), 4, 10, 1,
        TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 2 DAY), '09:00:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 2 DAY), '12:00:00'),
        '激光切割机结构加工', 'REJECTED', '设备维护中，暂不可预约', 2,
        DATE_SUB(NOW(), INTERVAL 1 DAY), NULL,
        DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY)),
       (CONCAT('BK', DATE_FORMAT(NOW(), '%Y%m%d'), '0003'), 4, 11, 3,
        TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 3 DAY), '14:00:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 3 DAY), '16:00:00'),
        '万用表测量实验', 'CANCELLED', NULL, NULL, NULL, NULL,
        DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY)),
       (CONCAT('BK', DATE_FORMAT(NOW(), '%Y%m%d'), '0004'), 4, 4, 5,
        TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 1 DAY), '13:00:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 1 DAY), '17:00:00'),
        'Java课程设计联调', 'APPROVED', '同意，请按时归还', 2,
        DATE_SUB(NOW(), INTERVAL 1 DAY), NULL,
        DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY)),
       (CONCAT('BK', DATE_FORMAT(NOW(), '%Y%m%d'), '0005'), 4, 1, 2,
        TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 1 DAY), '09:00:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 1 DAY), '12:00:00'),
        '信号采集实验', 'PENDING', NULL, NULL, NULL, NULL,
        NOW(), NOW()),
       (CONCAT('BK', DATE_FORMAT(NOW(), '%Y%m%d'), '0006'), 2, 7, 1,
        TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 2 DAY), '14:00:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 2 DAY), '17:00:00'),
        '光学测量课程演示', 'PENDING', NULL, NULL, NULL, NULL,
        DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY)),
       (CONCAT('BK', DATE_FORMAT(NOW(), '%Y%m%d'), '0007'), 5, 9, 1,
        TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 1 DAY), '10:00:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 1 DAY), '12:00:00'),
        '3D打印课程作品', 'PENDING', NULL, NULL, NULL, NULL,
        DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY)),
       (CONCAT('BK', DATE_FORMAT(NOW(), '%Y%m%d'), '0008'), 6, 11, 2,
        TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '09:00:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '11:00:00'),
        '电子工艺实验', 'COMPLETED', '同意', 2,
        DATE_SUB(NOW(), INTERVAL 5 DAY), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '10:55:00'),
        DATE_SUB(NOW(), INTERVAL 6 DAY), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '10:55:00')),
       (CONCAT('BK', DATE_FORMAT(NOW(), '%Y%m%d'), '0009'), 5, 13, 3,
        TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '14:00:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '17:00:00'),
        '单片机课程实验', 'COMPLETED', '同意，请按时归还', 2,
        DATE_SUB(NOW(), INTERVAL 3 DAY), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '16:45:00'),
        DATE_SUB(NOW(), INTERVAL 4 DAY), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '16:45:00')),
       (CONCAT('BK', DATE_FORMAT(NOW(), '%Y%m%d'), '0010'), 6, 5, 1,
        TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 4 DAY), '09:00:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 4 DAY), '12:00:00'),
        '网络组网实验', 'CANCELLED', NULL, NULL, NULL, NULL,
        DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY)),
       (CONCAT('BK', DATE_FORMAT(NOW(), '%Y%m%d'), '0011'), 5, 10, 1,
        TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 4 DAY), '14:00:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 4 DAY), '16:00:00'),
        '激光切割机外壳加工', 'REJECTED', '设备维护中，请关注恢复通知', 2,
        DATE_SUB(NOW(), INTERVAL 1 DAY), NULL,
        DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY)),
       (CONCAT('BK', DATE_FORMAT(NOW(), '%Y%m%d'), '0012'), 4, 14, 1,
        TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 3 DAY), '09:00:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 3 DAY), '11:00:00'),
        '射频信号频谱测试', 'PENDING', NULL, NULL, NULL, NULL,
        DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY));
