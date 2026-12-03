-- -------------------------------------
-- CREATE DB zekundb_server
-- -------------------------------------
DROP DATABASE IF EXISTS `zekundb_server`;

CREATE DATABASE `zekundb_server`;

USE `zekundb_server`;

-- -------------------------------------
-- Table structure for t_account
-- -------------------------------------
DROP TABLE IF EXISTS `t_account`;

CREATE TABLE `t_account`
(
    `account_id`    varchar(32)  NOT NULL COMMENT '帐号ID，映射到一个真实用户帐号，即用户ID',
    `tenant_id`     varchar(32)  NOT NULL COMMENT '集成方租户ID',
    `tenant_name`   varchar(256) NOT NULL COMMENT '集成方租户名，如果没有使用tenant_id填充',
    `user_id`       varchar(32)  NOT NULL COMMENT '集成方用户ID',
    `user_name`     varchar(256) NOT NULL COMMENT '集成方用户名',
    `email`         varchar(256) COMMENT '集成方用户邮箱',
    `phone_number`  varchar(256) COMMENT '集成方用户手机号',
    `account_type`  varchar(32)  NOT NULL DEFAULT 'DEVELOPER' COMMENT '帐号类型，可以取值 DEVELOPER/ADMIN，ADMIN角色当前预置，新建的用户角色是 DEVELOPER',
    `account_class` varchar(32)           DEFAULT NULL COMMENT 'ACCOUNT_TYPE = DEVELOPER 时，CLASS的取值如下: PERSONAL; ENTERPRISE; GOVERNMENT(暂不支持); Media(暂不支持);其他组织（暂不支持）',
    `status`        varchar(32)           DEFAULT NULL COMMENT '账户的状态，取值范围如下：\r\n            ACTIVE：有效\r\n            INACTIVE：失效',
    `status_time`   datetime              DEFAULT NULL COMMENT '最后一次状态变更时间。',
    `create_time`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `modify_time`   datetime              DEFAULT NULL COMMENT '修改时间',
    PRIMARY KEY (`account_id`) USING BTREE,
    UNIQUE KEY `idx_tenant_user_id` (`tenant_id`,`user_id`) USING BTREE,
    KEY `idx_tenant_account_id` (`tenant_id`,`account_id`) USING BTREE
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin
    ROW_FORMAT = DYNAMIC
    COMMENT ='帐号表';

-- ----------------------------------------
-- Table structure for t_miniapp
-- ----------------------------------------
DROP TABLE IF EXISTS `t_miniapp`;
CREATE TABLE `t_miniapp`
(
    `mapp_id`              varchar(32)   NOT NULL COMMENT '小程序ID',
    `tenant_id`            varchar(32)   NOT NULL COMMENT '租户ID',
    `owner_account_id`     varchar(32)   NOT NULL COMMENT '所属账户ID',
    `mapp_name`            varchar(64)   NOT NULL COMMENT '小程序NAME',
    `mapp_slogan`          varchar(2048) COMMENT '小程序简介',
    `mapp_desc`            varchar(2048) COMMENT '小程序描述信息',
    `mapp_storage_id`      varchar(32) NOT NULL COMMENT '小程序文件存储ID',
    `service_region_type`  varchar(32) COMMENT '服务区域类型，GLOBLE：全球； CHINA: 中国；LOCATION：特定区域；',
    `mini_sdk_version_id`  varchar(32) COMMENT '基础库最低版本号ID',
    `suspend_service`      int           NOT NULL DEFAULT 0 COMMENT '0：未暂停服务 1：系统更新维护 2：系统故障 3：其他原因',
    `suspend_service_date` datetime COMMENT '暂停服务时间，SUSPEND_SERVICE 设置为 1,2,3 时必须更新时间，设置为0时，该字段清空',
    `status`               varchar(32)   NOT NULL DEFAULT 'ACTIVE' COMMENT '应用状态: \n ACTIVE: 有效 \n INACTIVE: 无效 \n DEPRECATED 废弃',
    `status_time`          datetime               DEFAULT NULL COMMENT '最后一次状态变更时间。',
    `create_time`          datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `modify_time`          datetime               DEFAULT NULL COMMENT '修改时间',
    `release_status`       int           NOT NULL DEFAULT 0 COMMENT '是否已发布，0：否；1：是',
    `endpoint`             int                    DEFAULT NULL COMMENT '0:通用 1：C端 2：B端',
    `mapp_average_ratings` double NOT NULL DEFAULT 5.0 COMMENT '小程序平均分',
    PRIMARY KEY (`mapp_id`) USING BTREE,
    KEY `mapp_name` (`mapp_name`) USING BTREE,
    KEY `idx_mapp_name_id` (`mapp_name`,`mapp_id`) USING BTREE,
    KEY `idx_tenant_owner_account_id` (`tenant_id`,`owner_account_id`) USING BTREE,
    KEY `idx_mapp_tenant_id` (`mapp_id`,`tenant_id`) USING BTREE,
    KEY `idx_mapp_owner_account_id` (`mapp_id`,`owner_account_id`) USING BTREE
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin
    ROW_FORMAT = DYNAMIC
    COMMENT ='小程序基本信息表';

-- ---------------------------------------------
-- Table structure for t_host_app
-- ---------------------------------------------
DROP TABLE IF EXISTS `t_host_app`;
CREATE TABLE `t_host_app`
(
    `host_app_id`   varchar(32) NOT NULL COMMENT '宿主APP ID',
    `tenant_id`     varchar(32) NOT NULL COMMENT '租户ID',
    `site_id`       varchar(32) COMMENT '站点ID',
    `host_app_name` varchar(64) NOT NULL COMMENT '宿主APP NAME',
    `status`        varchar(32) NOT NULL DEFAULT 'ACTIVE' COMMENT '宿主APP状态: \n ACTIVE: 有效 \n INACTIVE: 无效',
    `host_app_type` varchar(32) NOT NULL DEFAULT 'BUSINESS' COMMENT '宿主APP类型: \n BUSINESS: 商用类型 \n TEST: 测试类型',
    `enterprise_name` varchar(256) NOT NULL COMMENT '企业信息',
    `host_app_desc`   varchar(2048) COMMENT '宿主应用描述',
    `host_app_storage_id` varchar(32) NOT NULL COMMENT '宿主应用LOGO存储Id',
    `status_time`   datetime             DEFAULT NULL COMMENT '最后一次状态变更时间。',
    `create_time`   datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `modify_time`   datetime             DEFAULT NULL COMMENT '修改时间',
    PRIMARY KEY (`host_app_id`) USING BTREE
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin
    ROW_FORMAT = DYNAMIC
    COMMENT ='宿主表';

-- ---------------------------------------------
-- Table structure for t_miniapp_host
-- ---------------------------------------------
DROP TABLE IF EXISTS `t_miniapp_host`;
CREATE TABLE `t_miniapp_host`
(
    `id`          varchar(32) NOT NULL COMMENT '自动ID',
    `tenant_id`   varchar(32) NOT NULL COMMENT '租户ID',
    `mapp_id`     varchar(32) NOT NULL COMMENT '小程序ID',
    `host_app_id` varchar(32) NOT NULL COMMENT '宿主APP ID',
    `status`      varchar(32) NOT NULL DEFAULT 'ACTIVE' COMMENT '关联关系: \n ACTIVE: 有效 \n INACTIVE: 无效',
    `test_version_id` varchar(32) DEFAULT NULL COMMENT '关联该宿主的测试版本ID',
    `trial_version_id` varchar(32) DEFAULT NULL COMMENT '关联该宿主的体验版本ID',
    `status_time` datetime             DEFAULT NULL COMMENT '最后一次状态变更时间。',
    `create_time` datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `modify_time` datetime             DEFAULT NULL COMMENT '修改时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `idx_mapp_host_app` (`tenant_id`, `mapp_id`, `host_app_id`) USING BTREE,
    KEY `idx_mapp_id` (`tenant_id`, `mapp_id`) USING BTREE,
    KEY `idx_host_app_id` (`tenant_id`, `host_app_id`) USING BTREE
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin
    ROW_FORMAT = DYNAMIC
    COMMENT ='小程序宿主关联表';

-- ---------------------------------------------------
-- Table structure for t_miniapp_version
-- ---------------------------------------------------
DROP TABLE IF EXISTS `t_miniapp_version`;
CREATE TABLE `t_miniapp_version`
(
    `mapp_version_id`     varchar(32) NOT NULL COMMENT '小程序版本ID',
    `tenant_id`           varchar(32) NOT NULL COMMENT '租户ID',
    `mapp_id`             varchar(32) NOT NULL COMMENT '小程序ID',
    `version_status`      varchar(32) COMMENT '版本类型 DEVELOP：开发版本;TRIAL：体验版本;AUDIT：审核版本;GRAY：灰度版本;ONLINE：正式版本;OFFLINE：线下版本;TEST：测试版本',
    `version`             varchar(32) COMMENT '版本号，格式X.Y.Z，X,Y,Z为>=0整数，不超过10位长度',
    `version_unique_flag` varchar(32) COMMENT '版本记录唯一标志，VERSION_TYPE = AUDIT 、GRAY、ONLINE时 填写。其他情况置空
通过该标志控制仅有一个审核、灰度、在线版本',
    `last_version_id`     varchar(32) COMMENT '前一个上架版本ID;VERSION_TYPE = ONLINE/OFFLINE时更新',
    `upload_account_id`   varchar(32) NOT NULL COMMENT '开发版本提交账户ID',
    `trial_s_date`        datetime COMMENT '体验版本开始时间',
    `trial_e_date`        datetime COMMENT '体验版本结束时间',
    `audit_s_date`        datetime COMMENT '发起审核申请时间',
    `audit_e_date`        datetime COMMENT '审核结束时间，审核版本转上架/转开发版本算是审核版本结束时间',
    `gray_s_date`         datetime COMMENT '灰度版本开始时间',
    `gray_e_date`         datetime COMMENT '灰度版本结束时间',
    `test_s_date`         datetime COMMENT '测试版本开始时间',
    `test_e_date`         datetime COMMENT '测试版本结束时间',
    `online_date`         datetime COMMENT '版本上线时间',
    `offline_date`        datetime COMMENT '版本下线时间',
    `revert_date`         datetime COMMENT '下线版本版本被回滚时间',
    `modify_date`         datetime COMMENT '最近一次更新时间',
    `modify_account_id`   varchar(32) COMMENT '最近一次修改版本状态者ID 跟随版本状态变化 审核、线上、体验、下架、灰度',
    `version_desc`        varchar(2048) COMMENT '版本描述信息',
    `offline_reason`      varchar(2048) COMMENT '下架原因',
    `create_time`         datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`mapp_version_id`) USING BTREE,
    UNIQUE KEY `idx_version_mapp_id` (`version`, `mapp_id`) USING BTREE,
    KEY `idx_mapp_tenant_version` (`mapp_id`,`tenant_id`,`version`) USING BTREE
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin
    ROW_FORMAT = DYNAMIC
    COMMENT ='小程序版本表';

-- ---------------------------------------------------
-- Table structure for t_his_miniapp_version
-- ---------------------------------------------------
DROP TABLE IF EXISTS `t_his_miniapp_version`;
CREATE TABLE `t_his_miniapp_version`
(
    `his_id`             varchar(32) NOT NULL COMMENT '日志记录表ID',
    `tenant_id`          varchar(32) NOT NULL COMMENT '租户ID',
    `mapp_version_id`    varchar(32) NOT NULL COMMENT '版本ID',
    `src_version_status` varchar(32) NOT NULL COMMENT '原始版本状态，INITIAL：初始上传版本，DEVELOP：开发版本，TRIAL：体验版本，AUDIT：审核版本，GRAY：灰度版本，ONLINE：正式版本，OFFLINE：线下版本',
    `dst_version_status` varchar(32) NOT NULL COMMENT '变更后的版本状态，INITIAL：初始上传版本，DEVELOP：开发版本，TRIAL：体验版本，AUDIT：审核版本，GRAY：灰度版本，ONLINE：正式版本，OFFLINE：线下版本',
    `create_time`        datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY `uniq_idx_his_id` (`his_id`) USING BTREE,
    KEY `idx_mapp_version` (`mapp_version_id`) USING BTREE
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin
    ROW_FORMAT = DYNAMIC
    COMMENT ='小程序版本状态变更历史表';

-- ---------------------------------------------
-- Table structure for t_miniapp_package
-- ---------------------------------------------
DROP TABLE IF EXISTS `t_miniapp_package`;
CREATE TABLE `t_miniapp_package`
(
    `mapp_file_id`      varchar(32) NOT NULL COMMENT '小程序文件ID',
    `tenant_id`         varchar(32) NOT NULL COMMENT '租户ID',
    `mapp_id`           varchar(32) NOT NULL COMMENT '小程序ID',
    `mapp_version_id`   varchar(32) NOT NULL COMMENT '版本ID',
    `create_account_id` varchar(32) NOT NULL COMMENT '创建者ID',
    `file_name`         varchar(128) COMMENT '文件名',
    `mapp_storage_id`   varchar(32) NOT NULL COMMENT '小程序文件存储ID',
    `file_size`         int         NOT NULL COMMENT '单位字节',
    `file_type`         int         NOT NULL DEFAULT 0 COMMENT '文件类型，0: 主包；1: 子包',
    `root`              varchar(2048) COMMENT '分包根路径',
    `digest`            varchar(4096) COMMENT '摘要',
    `public_key`        varchar(4096) COMMENT '公钥信息',
    `create_time`       datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建开发版本时间',
    PRIMARY KEY (`mapp_file_id`) USING BTREE,
    KEY `idx_mapp_version` (`mapp_version_id`) USING BTREE,
    KEY `idx_mapp_tenant_id` (`mapp_id`,`tenant_id`) USING BTREE
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin
    ROW_FORMAT = DYNAMIC
    COMMENT ='小程序包文件表';

-- ---------------------------------------------
-- Table structure for t_miniapp_member
-- ---------------------------------------------
DROP TABLE IF EXISTS `t_miniapp_member`;
CREATE TABLE `t_miniapp_member`
(
    `mapp_member_id`    varchar(32) NOT NULL COMMENT '小程序成员ID',
    `member_account_id` varchar(32) NOT NULL COMMENT '帐号ID',
    `mapp_id`           varchar(32) NOT NULL COMMENT '小程序ID',
    `tenant_id`         varchar(32) NOT NULL COMMENT '租户ID',
    `member_role`       varchar(32) NOT NULL COMMENT '成员角色，DEV: 开发者；EXP: 体验者；OPER: 运营者；OWNER: 管理者',
    `status`            varchar(32) NOT NULL COMMENT '成员状态，NORMAL: 正常；FORBIDDEN: 禁用',
    `create_time`       datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    PRIMARY KEY (`mapp_member_id`) USING BTREE,
    UNIQUE KEY `idx_mapp_account` (`tenant_id`, `mapp_id`, `member_account_id`) USING BTREE,
    KEY `idx_member_account_tenant_id` (`member_account_id`, `tenant_id`) USING BTREE,
    KEY `idx_member_account_mapp_id` (`member_account_id`, `mapp_id`) USING BTREE
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin
    ROW_FORMAT = DYNAMIC
    COMMENT ='小程序成员表';

-- -----------------------------------------------------
-- Table structure for t_miniapp_audit_application
-- -----------------------------------------------------
DROP TABLE IF EXISTS `t_miniapp_audit_application`;
CREATE TABLE `t_miniapp_audit_application`
(
    `mapp_application_id`  varchar(32) NOT NULL COMMENT '申请ID',
    `mapp_version_id`      varchar(32) NOT NULL COMMENT '版本ID',
    `tenant_id`            varchar(32) NOT NULL COMMENT '租户ID',
    `approve_version_desc` varchar(2048) COMMENT '审核版本描述',
    `change_log`           varchar(2048) COMMENT '版本更新说明',
    `test_account`         varchar(256) COMMENT '测试账号',
    `test_pwd`             varchar(256) COMMENT '测试账号',
    `test_desc`            varchar(2048) COMMENT '测试备注描述',
    `urgent_flag`          int COMMENT '是否加急标志，0: 否 1：是',
    `create_time`          datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    `approver_id`          varchar(32) COMMENT '审核人ID,	目前仅支持系统管理员审批',
    `approve_time`         datetime COMMENT '审核时间',
    `pass_flag`            varchar(1) COMMENT '审核结果，Y：通过 N：不通过',
    `auto_release_flag`    varchar(1) COMMENT '自动发布，Y：自动 N：用户手动',
    `approve_opinion`      varchar(2048) COMMENT '审核意见',
    `approve_status`       varchar(32) COMMENT '审核状态： NEW：新建 FINISH：审核完成 CANCEL：审核取消',
    `applicant_id`         varchar(32) NOT NULL COMMENT '申请人ID',
    PRIMARY KEY (`mapp_application_id`) USING BTREE,
    KEY `idx_mapp_version_tenant_id` (`mapp_version_id`,`tenant_id`) USING BTREE
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin
    ROW_FORMAT = DYNAMIC
    COMMENT ='小程序审核申请表';

-- -----------------------------------------------------
-- Table structure for t_his_miniapp_audit_application
-- -----------------------------------------------------
DROP TABLE IF EXISTS `t_his_miniapp_audit_application`;
CREATE TABLE `t_his_miniapp_audit_application`
(
    `his_id`               varchar(32) NOT NULL COMMENT '历史记录ID',
    `mapp_application_id`  varchar(32) NOT NULL COMMENT '申请ID',
    `applicant_id`         varchar(32) NOT NULL COMMENT '申请人ID',
    `mapp_id`              varchar(32) NOT NULL COMMENT '小程序ID',
    `mapp_name`            varchar(64) NOT NULL COMMENT '小程序NAME',
    `version`              varchar(32) NOT NULL COMMENT '版本号，格式X.Y.Z，X,Y,Z为>=0整数，不超过10位长度',
    `tenant_id`            varchar(32) NOT NULL COMMENT '租户ID',
    `approve_version_desc` varchar(2048) COMMENT '审核版本描述',
    `change_log`           varchar(2048) COMMENT '版本更新说明',
    `urgent_flag`          int COMMENT '是否加急标志，0: 否 1：是',
    `application_time`     datetime COMMENT '申请时间',
    `approver_id`          varchar(32) COMMENT '审核人ID,	目前仅支持系统管理员审批',
    `pass_flag`            Varchar(1) COMMENT '审核结果，Y：通过 N：不通过',
    `approve_opinion`      varchar(2048) COMMENT '审核意见',
    `create_time`          datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '入库时间',
    UNIQUE KEY `uniq_idx_audit_his_id` (`his_id`) USING BTREE,
    KEY `idx_mapp_version_tenant_id` (`version`,`tenant_id`) USING BTREE
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin
    ROW_FORMAT = DYNAMIC
    COMMENT ='小程序审核申请历史表';

-- -----------------------------------------------------
-- Table structure for t_miniapp_audit_resource
-- -----------------------------------------------------
DROP TABLE IF EXISTS `t_miniapp_audit_resource`;
CREATE TABLE `t_miniapp_audit_resource`
(
    `mapp_resource_id`    varchar(32)  NOT NULL COMMENT '审核申请资源ID',
    `mapp_application_id` varchar(32)  NOT NULL COMMENT '申请ID',
    `mapp_version_id`     varchar(32)  NOT NULL COMMENT '小程序版本ID',
    `tenant_id`           varchar(32)  NOT NULL COMMENT '租户ID',
    `resource_type`       int          NOT NULL COMMENT '资源类型,1：应用截图 2：使用视频',
    `mapp_storage_id`        varchar(256) NOT NULL COMMENT '存储ID',
    `create_time`         datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '入库时间',
    PRIMARY KEY (`mapp_resource_id`) USING BTREE,
    KEY `idx_mapp_version_tenant_id` (`mapp_version_id`,`tenant_id`) USING BTREE,
    KEY `idx_mapp_application_id` (`mapp_application_id`) USING BTREE
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin
    ROW_FORMAT = DYNAMIC
    COMMENT ='小程序审核资源表';

-- ---------------------------------------------
-- Table structure for t_miniapp_storage_info
-- ---------------------------------------------
DROP TABLE IF EXISTS `t_miniapp_storage_info`;
CREATE TABLE `t_miniapp_storage_info`
(
    `mapp_storage_id`      varchar(32) NOT NULL COMMENT '小程序文件存储ID',
    `mapp_object_key`      varchar(1024) NOT NULL COMMENT '文件key',
    `bucket_name`          varchar(32) NOT NULL COMMENT '桶名称',
    `object_url`           varchar(1024) NOT NULL COMMENT '资源地址',
    `create_time`          datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '入库时间',
    PRIMARY KEY (`mapp_storage_id`) USING BTREE
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin
    ROW_FORMAT = DYNAMIC
    COMMENT ='小程序文件存储信息记录表';

-- ---------------------------------------------
-- Table structure for t_miniapp_feedback
-- ---------------------------------------------
DROP TABLE IF EXISTS `t_miniapp_feedback`;
CREATE TABLE `t_miniapp_feedback`
(
    `mapp_feedback_id`     varchar(32)   NOT NULL COMMENT '小程序评分反馈ID',
    `mapp_id`              varchar(32)   NOT NULL COMMENT '小程序ID',
    `tenant_id`            varchar(32)   NOT NULL COMMENT '小程序租户ID',
    `mapp_rating`          int NOT NULL DEFAULT 5 COMMENT '小程序评分',
    `mapp_comment`         varchar(256) COMMENT '小程序意见反馈',
    `create_time`          datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `modify_time`          datetime     DEFAULT NULL COMMENT '修改时间',
    PRIMARY KEY (`mapp_feedback_id`) USING BTREE,
    KEY `idx_feedback_mapp_id_rating` (`mapp_id`,`mapp_rating`) USING BTREE
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin
    ROW_FORMAT = DYNAMIC
    COMMENT ='小程序评分意见反馈记录表';

-- ---------------------------------------------
-- Table structure for t_config_info
-- ---------------------------------------------
DROP TABLE IF EXISTS `t_config_info`;
CREATE TABLE `t_config_info`
(
    `config_name`          varchar(128)  NOT NULL COMMENT '配置名称',
    `config_value`         varchar(4096)  NOT NULL COMMENT '配置值',
    `is_encrypted`         int           NOT NULL COMMENT '是否加密，0：未加密，1：加密',
    `description`          varchar(128)  NOT NULL COMMENT '配置描述',
    `create_time`          datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `modify_time`          datetime      COMMENT '更新时间' ,
    PRIMARY KEY (`config_name`) USING BTREE
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin
    ROW_FORMAT = DYNAMIC
    COMMENT ='配置信息表';

-- ---------------------------------------------
-- Table structure for t_white_list
-- ---------------------------------------------
DROP TABLE IF EXISTS t_white_list;

CREATE TABLE t_white_list
(
    `mapp_id`           varchar(32) NOT NULL COMMENT '小程序ID',
    `white_list`        TEXT        NOT NULL COMMENT '白名单',
    PRIMARY KEY (`mapp_id`) USING BTREE
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin
    ROW_FORMAT = DYNAMIC
    COMMENT ='小程序白名单列表';

-- ---------------------------------------------
-- Table structure for t_message
-- ---------------------------------------------
DROP TABLE IF EXISTS `t_message`;
CREATE TABLE `t_message`
(
    `message_id`           varchar(32)  NOT NULL COMMENT '消息ID',
    `account_id`           varchar(32)  NOT NULL COMMENT '接收人的账号ID',
    `tenant_id`            varchar(32)  NOT NULL COMMENT '接收人的租户ID',
    `message_title`        varchar(256)  NOT NULL COMMENT '消息标题',
    `message_content`      TEXT   NOT NULL COMMENT '消息内容',
    `message_parameter`    TEXT  NOT NULL COMMENT '消息参数',
    `message_type`         int    NOT NULL COMMENT '消息类型,1：事务提醒 2：系统通知',
    `read_flag`            varchar(5)     NOT NULL DEFAULT 'NO' COMMENT '读取标识,YES：已读 NO：未读',
    `notice_time`          datetime       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '消息通知时间' ,
    PRIMARY KEY (`message_id`) USING BTREE,
    KEY `idx_message_account_id_read` (`account_id`,`read_flag`) USING BTREE
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin
    ROW_FORMAT = DYNAMIC
    COMMENT ='消息通知表';

-- ---------------------------------------------
-- Table structure for t_message_template
-- ---------------------------------------------
DROP TABLE IF EXISTS `t_message_template`;
CREATE TABLE `t_message_template`
(
    `template_id`         varchar(32)   NOT NULL COMMENT '消息模板ID',
    `template_type`       int  NOT NULL COMMENT '模板类型,1：提交审核 2：撤回审核 3：审核通过 4：审核不通过',
    `template_content`    varchar(2048)  NOT NULL COMMENT '模板内容',
    PRIMARY KEY (`template_id`) USING BTREE
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin
    ROW_FORMAT = DYNAMIC
    COMMENT ='消息模板表';

INSERT INTO t_message_template (template_id, template_type, template_content) values (REPLACE(UUID(),"-",""), 1, "{\"title\":\"ZEKUN.MESSAGE.AUDIT.TITLE\",\"content\":\"ZEKUN.MESSAGE.AUDIT\"}");
INSERT INTO t_message_template (template_id, template_type, template_content) values (REPLACE(UUID(),"-",""), 2, "{\"title\":\"ZEKUN.MESSAGE.AUDIT.CANCEL.TITLE\",\"content\":\"ZEKUN.MESSAGE.AUDIT.CANCEL\"}");
INSERT INTO t_message_template (template_id, template_type, template_content) values (REPLACE(UUID(),"-",""), 3, "{\"title\":\"ZEKUN.MESSAGE.AUDIT.APPROVED.TITLE\",\"content\":\"ZEKUN.MESSAGE.AUDIT.APPROVED\"}");
INSERT INTO t_message_template (template_id, template_type, template_content) values (REPLACE(UUID(),"-",""), 4, "{\"title\":\"ZEKUN.MESSAGE.AUDIT.REFUSED.TITLE\",\"content\":\"ZEKUN.MESSAGE.AUDIT.REFUSED\"}");

-- ---------------------------------------------
-- Table structure for t_host_bundle
-- ---------------------------------------------
DROP TABLE IF EXISTS `t_host_bundle`;
CREATE TABLE `t_host_bundle`
(
    `id`             varchar(32) NOT NULL COMMENT '自动ID',
    `bundle_id`      varchar(256) NOT NULL COMMENT 'BUNDLE ID',
    `platform`       varchar(32) NOT NULL COMMENT '对应平台',
    `host_app_id`    varchar(32) NOT NULL COMMENT '宿主应用 ID ',
    `third_party_id` varchar(256) NOT NULL COMMENT '宿主标识',
    `status`         varchar(32) NOT NULL DEFAULT 'ENABLED' COMMENT 'BUNDLE状态: \n ENABLED: 已启用 \n DISABLED: 未启用',
    `status_time`    datetime             DEFAULT NULL COMMENT '最后一次状态变更时间。',
    `create_time`    datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `modify_time`    datetime             DEFAULT NULL COMMENT '修改时间',
    PRIMARY KEY (`id`) USING BTREE ,
    UNIQUE KEY `idx_bundle_third_party_id` (`third_party_id`) USING BTREE
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin
    ROW_FORMAT = DYNAMIC
    COMMENT ='bundle表';

-- ---------------------------------------------
-- Table structure for t_host_association
-- ---------------------------------------------
DROP TABLE IF EXISTS `t_host_association`;
CREATE TABLE `t_host_association`
(
    `id`                      varchar(32) NOT NULL COMMENT '自动 ID',
    `associated_tenant_id`    varchar(32) NOT NULL COMMENT '与宿主应用关联绑定的租户 ID',
    `host_app_id`             varchar(32) NOT NULL COMMENT '宿主应用 ID ',
    `create_time`             datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`) USING BTREE ,
    UNIQUE KEY `idx_tenant_host` (`associated_tenant_id`,`host_app_id`) USING BTREE
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin
    ROW_FORMAT = DYNAMIC
    COMMENT ='宿主应用关联绑定表';

-- ---------------------------------------------
-- Table structure for t_site_tenant
-- ---------------------------------------------
DROP TABLE IF EXISTS `t_site_tenant`;
CREATE TABLE `t_site_tenant`
(
    `id`          varchar(32) NOT NULL COMMENT '自动ID',
    `site_id`     varchar(32) NOT NULL COMMENT '站点ID',
    `tenant_id`   varchar(32) NOT NULL COMMENT '租户ID',
    `status`      varchar(32) NOT NULL DEFAULT 'ACTIVE' COMMENT '关联关系: \n ACTIVE: 有效 \n INACTIVE: 无效 \n DEPRECATED: 废弃',
    `status_time` datetime             DEFAULT NULL COMMENT '最后一次状态变更时间',
    `create_time` datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`) USING BTREE ,
    UNIQUE KEY `idx_site` (`site_id`) USING BTREE
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin
    ROW_FORMAT = DYNAMIC
    COMMENT ='站点租户关联表';

-- ---------------------------------------------
-- Table structure for t_site_join
-- ---------------------------------------------
DROP TABLE IF EXISTS `t_site_join`;
CREATE TABLE `t_site_join`
(
    `id`          varchar(32) NOT NULL COMMENT '自动ID',
    `tenant_id`   varchar(32) NOT NULL COMMENT '请求加盟的租户ID',
    `site_id`     varchar(32) NOT NULL COMMENT '被加盟的站点ID',
    `status`      varchar(32) NOT NULL DEFAULT 'ACTIVE' COMMENT '关联关系: \n ACTIVE: 有效 \n INACTIVE: 无效 \n DEPRECATED: 废弃',
    `status_time` datetime             DEFAULT NULL COMMENT '最后一次状态变更时间',
    `create_time` datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`) USING BTREE ,
    UNIQUE KEY `idx_tenant_site` (`tenant_id`, `site_id`) USING BTREE
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin
    ROW_FORMAT = DYNAMIC
    COMMENT ='站点加盟表';

-- --------------------------------------------------------
-- Table structure for t_miniapp_version_config
-- --------------------------------------------------------
DROP TABLE IF EXISTS `t_miniapp_version_config`;
CREATE TABLE `t_miniapp_version_config`
(
    `id`              varchar(32)  NOT NULL COMMENT '自动ID',
    `config_name`     varchar(255) NOT NULL COMMENT '参数名',
    `config_value`    varchar(4000) NOT NULL COMMENT '参数值',
    `mapp_version_id` varchar(32)  NOT NULL COMMENT '小程序版本ID',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`) USING BTREE
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin
    ROW_FORMAT = DYNAMIC
    COMMENT ='小程序版本启动参数表';

-- --------------------------------------------------------
-- Table structure for t_device
-- --------------------------------------------------------
DROP TABLE IF EXISTS t_device;
CREATE TABLE t_device
(
    `id`             varchar(32)  NOT NULL COMMENT '自动ID',
    `tenant_id`      varchar(32)  NOT NULL COMMENT '宿主应用的租户ID',
    `mapp_id`        varchar(32)  NOT NULL COMMENT '小程序ID',
    `device_id`      varchar(256)  NOT NULL COMMENT '设备ID',
    `platform`       varchar(32)  NOT NULL COMMENT '对应平台(目前只有Android和IOS)',
    `last_time`      datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '最后一次使用时间',
    PRIMARY KEY (`id`) USING BTREE ,
    KEY `idx_device_platform` (`tenant_id`, `device_id`, `platform`) USING BTREE,
    UNIQUE KEY `idx_mapp_device` (`mapp_id`, `device_id`, `platform`) USING BTREE
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin
    ROW_FORMAT = DYNAMIC
    COMMENT ='设备存储表';

-- --------------------------------------------------------
-- Table structure for t_qr_code
-- --------------------------------------------------------
DROP TABLE IF EXISTS t_qr_code;
CREATE TABLE t_qr_code
(
    `id`              varchar(32)  NOT NULL COMMENT '自动ID',
    `label`           varchar(128) COMMENT '二维码描述标识',
    `mapp_id`         varchar(32)  NOT NULL COMMENT '小程序ID',
    `qr_code_type`    int          NOT NULL COMMENT '二维码类型: \n 0: MAPP_CODE \n 1: TRIAL_CODE \n 2: TEST_CODE \n 3: PROMOTION_CODE',
    `version`         varchar(32)  COMMENT '版本号，格式X.Y.Z，X,Y,Z为>=0整数，不超过10位长度',
    `mapp_version_id` varchar(32)  NOT NULL COMMENT '小程序版本ID',
    `launch_page`     varchar(512) COMMENT '启动页',
    `launch_params`   varchar(512) COMMENT '启动参数',
    `expire_time`     bigint       COMMENT '二维码失效时间',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `modify_time`     datetime     DEFAULT NULL COMMENT '修改时间',
    PRIMARY KEY (`id`) USING BTREE ,
    KEY `idx_t_qr_code` (`id`, `mapp_id`, `version`) USING BTREE
)
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_bin
    ROW_FORMAT = DYNAMIC
    COMMENT ='二维码表';
