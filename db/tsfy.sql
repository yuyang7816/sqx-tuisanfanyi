/*
 Navicat Premium Dump SQL

 Source Server         : shuju.xianmxkj.com
 Source Server Type    : MySQL
 Source Server Version : 50744 (5.7.44-log)
 Source Host           : shuju.xianmxkj.com:3306
 Source Schema         : tsfy

 Target Server Type    : MySQL
 Target Server Version : 50744 (5.7.44-log)
 File Encoding         : 65001

 Date: 02/11/2026 17:21:10
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for activity
-- ----------------------------
DROP TABLE IF EXISTS `activity`;
CREATE TABLE `activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '活动菜单id',
  `activity_name` varchar(255) DEFAULT NULL COMMENT '活动菜单名称',
  `background_image` varchar(255) DEFAULT NULL COMMENT '背景图',
  `create_at` varchar(255) DEFAULT NULL COMMENT '创建时间',
  `image_url` varchar(255) DEFAULT NULL COMMENT '图片',
  `sort` int(11) DEFAULT NULL COMMENT '排序',
  `state` varchar(255) DEFAULT NULL COMMENT '类型',
  `title` varchar(255) DEFAULT NULL COMMENT '标题',
  `type` varchar(255) DEFAULT NULL COMMENT '小程序是否显示 1是',
  `url` varchar(255) DEFAULT NULL COMMENT '跳转地址',
  PRIMARY KEY (`id`)
) ENGINE=MyISAM AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COMMENT='活动菜单';

-- ----------------------------
-- Table structure for address
-- ----------------------------
DROP TABLE IF EXISTS `address`;
CREATE TABLE `address` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '地址id',
  `consignee` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '收货人',
  `create_at` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '创建时间',
  `detail` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '详细地址',
  `mobile` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '电话',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  `is_default` int(11) DEFAULT NULL COMMENT '是否是默认地址 0普通 1默认',
  `provinces` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '省',
  `latitude` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '纬度',
  `longitude` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '经度',
  `city` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '市',
  `district` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '区',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=411 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='用户地址';

-- ----------------------------
-- Table structure for admin_info
-- ----------------------------
DROP TABLE IF EXISTS `admin_info`;
CREATE TABLE `admin_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '管理员id',
  `address` varchar(255) DEFAULT NULL COMMENT '地址',
  `create_at` varchar(255) DEFAULT NULL COMMENT '创建时间',
  `image_url` varchar(255) DEFAULT NULL COMMENT '头像',
  `phone` varchar(255) DEFAULT NULL COMMENT '电话',
  `pwd` varchar(255) DEFAULT NULL COMMENT '密码',
  `state` varchar(255) DEFAULT '1' COMMENT '状态',
  `user_name` varchar(64) CHARACTER SET utf8 COLLATE utf8_unicode_ci DEFAULT NULL COMMENT '用户名',
  `grade` int(11) DEFAULT '0' COMMENT '等级',
  `character_id` bigint(20) DEFAULT NULL COMMENT '暂未使用',
  `character_names` varchar(255) DEFAULT NULL COMMENT '暂未使用',
  `merchant_id` bigint(20) DEFAULT NULL COMMENT '暂未使用',
  `store_id` bigint(20) DEFAULT NULL COMMENT '暂未使用',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=88 DEFAULT CHARSET=big5 COMMENT='管理员列表';

-- ----------------------------
-- Table structure for adverti
-- ----------------------------
DROP TABLE IF EXISTS `adverti`;
CREATE TABLE `adverti` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '轮播id',
  `create_at` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '创建时间',
  `img_url` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '图片地址',
  `link_url` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '跳转地址',
  `type` int(11) DEFAULT NULL COMMENT '类型 1用户端 2pc',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='轮播图';

-- ----------------------------
-- Table structure for app
-- ----------------------------
DROP TABLE IF EXISTS `app`;
CREATE TABLE `app` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '版本id',
  `android_wgt_url` varchar(600) CHARACTER SET utf8 COLLATE utf8_unicode_ci DEFAULT NULL COMMENT '安卓地址',
  `create_at` varchar(600) DEFAULT NULL COMMENT '创建时间',
  `des` varchar(600) CHARACTER SET utf8 COLLATE utf8_unicode_ci DEFAULT NULL COMMENT '描述',
  `ios_wgt_url` varchar(600) CHARACTER SET utf8 COLLATE utf8_unicode_ci DEFAULT NULL COMMENT '苹果升级地址',
  `method` varchar(600) DEFAULT NULL COMMENT '是否强制升级',
  `version` varchar(600) DEFAULT NULL COMMENT '版本号',
  `wgt_url` varchar(600) CHARACTER SET utf8 COLLATE utf8_unicode_ci DEFAULT NULL COMMENT '通用生成地址',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=big5 COMMENT='app升级配置';

-- ----------------------------
-- Table structure for apply
-- ----------------------------
DROP TABLE IF EXISTS `apply`;
CREATE TABLE `apply` (
  `apply_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '申请id',
  `create_time` varchar(255) DEFAULT NULL COMMENT '创建时间',
  `address` varchar(255) DEFAULT NULL COMMENT '地址',
  `apply_name` varchar(255) DEFAULT NULL COMMENT '申请人姓名',
  `apply_phone` varchar(255) DEFAULT NULL COMMENT '申请人电话',
  `status` int(11) DEFAULT NULL COMMENT '状态',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  PRIMARY KEY (`apply_id`)
) ENGINE=MyISAM DEFAULT CHARSET=utf8mb4 COMMENT='申请';

-- ----------------------------
-- Table structure for article
-- ----------------------------
DROP TABLE IF EXISTS `article`;
CREATE TABLE `article` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '文章id',
  `classify_id` bigint(20) DEFAULT NULL COMMENT '分类id',
  `content` text COLLATE utf8mb4_bin COMMENT '内容',
  `article_url` varchar(2000) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '链接',
  `create_time` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '创建时间',
  `picture` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '图片',
  `state` int(11) DEFAULT NULL COMMENT '状态',
  `title` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '标题',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=26 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='文章';

-- ----------------------------
-- Table structure for article_browsing_history
-- ----------------------------
DROP TABLE IF EXISTS `article_browsing_history`;
CREATE TABLE `article_browsing_history` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '文章浏览记录',
  `article_id` bigint(20) DEFAULT NULL COMMENT '文章id',
  `create_time` datetime DEFAULT NULL COMMENT '时间',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='文章浏览记录';

-- ----------------------------
-- Table structure for article_classify
-- ----------------------------
DROP TABLE IF EXISTS `article_classify`;
CREATE TABLE `article_classify` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '文章分类id',
  `classify_name` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '分类名称',
  `create_time` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '创建时间',
  `remark` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  `sort` int(11) DEFAULT NULL COMMENT '排序',
  `state` int(11) DEFAULT NULL COMMENT '状态',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='文章分类';

-- ----------------------------
-- Table structure for article_collect
-- ----------------------------
DROP TABLE IF EXISTS `article_collect`;
CREATE TABLE `article_collect` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '收藏',
  `article_id` bigint(20) DEFAULT NULL COMMENT '文章id',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='收藏文章';

-- ----------------------------
-- Table structure for banner
-- ----------------------------
DROP TABLE IF EXISTS `banner`;
CREATE TABLE `banner` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '轮播图id',
  `create_at` varchar(255) DEFAULT NULL COMMENT '创建时间',
  `image_url` varchar(255) DEFAULT NULL COMMENT '图片地址',
  `state` varchar(255) DEFAULT NULL COMMENT '状态',
  `url` varchar(255) CHARACTER SET utf8 COLLATE utf8_unicode_ci DEFAULT NULL COMMENT '跳转地址',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=big5 COMMENT='轮播图';

-- ----------------------------
-- Table structure for cargo_class
-- ----------------------------
DROP TABLE IF EXISTS `cargo_class`;
CREATE TABLE `cargo_class` (
  `class_id` int(11) DEFAULT NULL COMMENT '配送类型id',
  `class_name` varchar(60) DEFAULT NULL COMMENT '类型名称',
  `parent_id` int(11) DEFAULT NULL COMMENT '上级id',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配送类型';

-- ----------------------------
-- Table structure for cash_out
-- ----------------------------
DROP TABLE IF EXISTS `cash_out`;
CREATE TABLE `cash_out` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '提现id',
  `create_at` varchar(255) DEFAULT NULL COMMENT '添加时间',
  `is_out` bit(1) DEFAULT NULL COMMENT '是否转账',
  `money` varchar(255) DEFAULT NULL COMMENT '提现金额',
  `out_at` varchar(255) DEFAULT NULL COMMENT '转账/拒绝时间',
  `relation_id` varchar(255) DEFAULT NULL COMMENT '会员编号',
  `user_id` varchar(255) DEFAULT NULL COMMENT '用户ID',
  `zhifubao` varchar(255) DEFAULT NULL COMMENT '支付宝账号',
  `zhifubao_name` varchar(64) CHARACTER SET utf8 COLLATE utf8_unicode_ci DEFAULT NULL COMMENT '支付宝名称',
  `order_number` varchar(255) DEFAULT NULL COMMENT '提现订单',
  `state` int(11) DEFAULT '0' COMMENT '状态 0 待转账 1已转账 -1退款',
  `refund` varchar(255) CHARACTER SET utf8 COLLATE utf8_bin DEFAULT NULL COMMENT '拒绝原因',
  `merchant_id` bigint(20) DEFAULT NULL COMMENT '商户id',
  `rate` double DEFAULT NULL COMMENT '手续费',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `index_name` (`relation_id`,`user_id`) USING BTREE,
  KEY `user_id` (`user_id`),
  KEY `id` (`id`),
  KEY `merchant_id` (`merchant_id`)
) ENGINE=InnoDB AUTO_INCREMENT=186 DEFAULT CHARSET=big5 COMMENT='提现记录';

-- ----------------------------
-- Table structure for character_info
-- ----------------------------
DROP TABLE IF EXISTS `character_info`;
CREATE TABLE `character_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '编号',
  `create_at` varchar(255) DEFAULT NULL COMMENT '创建时间',
  `lable` varchar(255) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '名称',
  `menu_ids` varchar(255) DEFAULT NULL COMMENT '菜单编号',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=big5 COMMENT='暂未使用';

-- ----------------------------
-- Table structure for chat
-- ----------------------------
DROP TABLE IF EXISTS `chat`;
CREATE TABLE `chat` (
  `chat_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '聊天id',
  `create_time` varchar(255) DEFAULT NULL COMMENT '时间',
  `store_head` varchar(255) DEFAULT NULL COMMENT '商户头像',
  `store_id` bigint(20) DEFAULT NULL COMMENT '商户id',
  `store_name` varchar(255) DEFAULT NULL COMMENT '商户名称',
  `user_head` varchar(255) DEFAULT NULL COMMENT '用户头像',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  `user_name` varchar(255) DEFAULT NULL COMMENT '用户昵称',
  `store_count` int(11) DEFAULT '0' COMMENT '商户未读条数',
  `user_count` int(11) DEFAULT '0' COMMENT '用户未读条数',
  PRIMARY KEY (`chat_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2119 DEFAULT CHARSET=utf8 COMMENT='聊天会话';

-- ----------------------------
-- Table structure for chat_content
-- ----------------------------
DROP TABLE IF EXISTS `chat_content`;
CREATE TABLE `chat_content` (
  `chat_content_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '聊天内容id',
  `chat_id` bigint(20) DEFAULT NULL COMMENT '聊天id',
  `content` text COMMENT '内容id',
  `create_time` varchar(255) DEFAULT NULL COMMENT '时间',
  `status` int(11) DEFAULT '1' COMMENT '是否已读(1未读 2已读)',
  `store_id` bigint(20) DEFAULT NULL COMMENT '商户id',
  `type` int(11) DEFAULT NULL COMMENT '类型（1文字 2图片 3订单 4商品）',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  `send_type` int(11) DEFAULT NULL COMMENT '消息来源（1用户消息 2商户消息）',
  PRIMARY KEY (`chat_content_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='聊天内容';

-- ----------------------------
-- Table structure for common_info
-- ----------------------------
DROP TABLE IF EXISTS `common_info`;
CREATE TABLE `common_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '配置文件',
  `create_at` varchar(255) DEFAULT NULL COMMENT '时间',
  `max` varchar(255) DEFAULT NULL COMMENT '暂未使用',
  `min` varchar(2000) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '描述',
  `type` int(11) DEFAULT NULL COMMENT '类型',
  `value` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin COMMENT '对应值',
  `condition_from` varchar(255) DEFAULT NULL COMMENT '分类',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=403 DEFAULT CHARSET=big5 COMMENT='系统配置';

-- ----------------------------
-- Table structure for goods
-- ----------------------------
DROP TABLE IF EXISTS `goods`;
CREATE TABLE `goods` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '商品id',
  `create_at` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '创建时间',
  `descrition` text COLLATE utf8mb4_bin COMMENT '商品描述',
  `img` text COLLATE utf8mb4_bin COMMENT '商品图片',
  `price` decimal(18,2) DEFAULT NULL COMMENT '价格',
  `sales` int(11) DEFAULT NULL COMMENT '商品销量',
  `status` int(11) DEFAULT '0' COMMENT '商品状态(默认1正常 2下架)',
  `title` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '标题',
  `type` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '商品类型id',
  `member_price` decimal(18,2) DEFAULT NULL COMMENT '会员价格',
  `original_price` decimal(18,2) DEFAULT NULL COMMENT '商品原价',
  `commission_price` decimal(18,2) DEFAULT NULL COMMENT '商品佣金',
  `home_goods` int(11) DEFAULT NULL COMMENT '首页商品(0默认 1是首页商品)',
  `is_select` int(11) DEFAULT NULL COMMENT '精选好物(0默认 1精选好物)',
  `buy_reason` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '必买理由',
  `cover_img` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '商品封面图片',
  `is_express` int(11) DEFAULT NULL COMMENT '是否需要发货(1普通商品需要发货 2虚拟商品无需发货)',
  `is_recommend` int(11) DEFAULT NULL COMMENT '每日推荐(0默认 1推荐商品)',
  `postage_price` decimal(18,2) DEFAULT NULL COMMENT '邮费',
  `type_id` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '商品类型id',
  `merchant_id` bigint(20) DEFAULT NULL COMMENT '商户id',
  `merchants` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '商户号',
  `brand_id` varchar(200) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '品牌id',
  `store_id` bigint(20) DEFAULT NULL COMMENT '店铺id',
  `store_type_id` bigint(20) DEFAULT NULL COMMENT '店铺类型id',
  `browse` int(11) DEFAULT '0' COMMENT '浏览次数',
  `is_ji_fen_goods` int(11) DEFAULT NULL COMMENT '是否是积分商品 1是',
  `activity_ids` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '活动id',
  `is_help_goods` int(11) DEFAULT NULL COMMENT '是否是助力商品 1是',
  `agency_price` decimal(18,2) DEFAULT NULL COMMENT '代理商价格',
  `is_tsfy` int(11) DEFAULT '1' COMMENT '是否参与推三返一 1是0否',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `type_id` (`type_id`) USING BTREE,
  KEY `merchant_id` (`merchant_id`) USING BTREE,
  KEY `brand_id` (`brand_id`) USING BTREE,
  KEY `store_id` (`store_id`) USING BTREE,
  KEY `store_type_id` (`store_type_id`) USING BTREE,
  KEY `price` (`price`,`title`) USING BTREE,
  KEY `type` (`type`,`type_id`) USING BTREE,
  KEY `title` (`title`,`type`,`home_goods`) USING BTREE,
  KEY `is_recommend` (`is_recommend`,`postage_price`,`type_id`,`merchant_id`,`merchants`,`brand_id`,`store_id`,`store_type_id`,`browse`) USING BTREE,
  KEY `title_2` (`title`) USING BTREE,
  KEY `type_2` (`type`) USING BTREE,
  KEY `create_at` (`create_at`,`price`,`sales`,`title`,`member_price`,`original_price`) USING BTREE,
  KEY `brand_id_2` (`brand_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=162 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='商品';

-- ----------------------------
-- Table structure for goods_type
-- ----------------------------
DROP TABLE IF EXISTS `goods_type`;
CREATE TABLE `goods_type` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '商品类型id',
  `create_at` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '时间',
  `name` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '名称',
  `img` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '图片',
  `parent_id` bigint(20) DEFAULT NULL COMMENT '上级id',
  `sort` int(11) DEFAULT NULL COMMENT '排序',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `parent_id` (`parent_id`) USING BTREE,
  KEY `id` (`id`,`parent_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=141 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='商品类型';

-- ----------------------------
-- Table structure for help_goods
-- ----------------------------
DROP TABLE IF EXISTS `help_goods`;
CREATE TABLE `help_goods` (
  `help_goods_id` bigint(20) NOT NULL COMMENT '助力商品id',
  `create_time` varchar(255) DEFAULT NULL COMMENT '创建时间',
  `goods_id` bigint(20) DEFAULT NULL COMMENT '商品id',
  `is_open` int(11) DEFAULT NULL COMMENT '是否开启活动 1开启 2关闭',
  `people_num` int(11) DEFAULT NULL COMMENT '所需人数',
  `sales_num` int(11) DEFAULT NULL COMMENT '销量',
  `status` int(11) DEFAULT NULL COMMENT '状态 1上架 2下架',
  `store_id` bigint(20) DEFAULT NULL COMMENT '店铺id',
  `time_limit` int(11) DEFAULT NULL COMMENT '限时',
  PRIMARY KEY (`help_goods_id`)
) ENGINE=MyISAM DEFAULT CHARSET=utf8mb4 COMMENT='助力商品';

-- ----------------------------
-- Table structure for helps
-- ----------------------------
DROP TABLE IF EXISTS `helps`;
CREATE TABLE `helps` (
  `help_id` bigint(20) NOT NULL COMMENT '助力id',
  `classify` int(11) DEFAULT NULL COMMENT '1发起助力 2帮助助力',
  `consignee` varchar(255) DEFAULT NULL COMMENT '收货人',
  `create_time` varchar(255) DEFAULT NULL COMMENT '创建时间',
  `descrition` varchar(255) DEFAULT NULL COMMENT '订单备注',
  `detail` varchar(255) DEFAULT NULL COMMENT '详细地址',
  `detail_json` varchar(255) DEFAULT NULL COMMENT '商品sku信息',
  `goods_id` bigint(20) DEFAULT NULL COMMENT '商品id',
  `help_goods_id` bigint(20) DEFAULT NULL COMMENT '助力商品id',
  `mobile` varchar(255) DEFAULT NULL COMMENT '电话',
  `parent_id` bigint(20) DEFAULT NULL COMMENT '如果是助力 则为发起人的id',
  `people_num` int(11) DEFAULT NULL COMMENT '需要人数',
  `provinces` varchar(255) DEFAULT NULL COMMENT '省市区',
  `sku_id` bigint(20) DEFAULT NULL COMMENT '商品skuid',
  `status` int(11) DEFAULT NULL COMMENT '状态 1待成功 2已成功 3已失效',
  `time_limit` varchar(255) DEFAULT NULL COMMENT '限时',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  PRIMARY KEY (`help_id`)
) ENGINE=MyISAM DEFAULT CHARSET=utf8mb4 COMMENT='助力';

-- ----------------------------
-- Table structure for hibernate_sequence
-- ----------------------------
DROP TABLE IF EXISTS `hibernate_sequence`;
CREATE TABLE `hibernate_sequence` (
  `next_val` bigint(20) DEFAULT NULL
) ENGINE=MyISAM DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for invitation
-- ----------------------------
DROP TABLE IF EXISTS `invitation`;
CREATE TABLE `invitation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '编号',
  `relation_id` varchar(255) DEFAULT NULL COMMENT '渠道id',
  `user_ids` varchar(255) DEFAULT NULL COMMENT '用户集合id',
  `user_number` bigint(20) DEFAULT NULL COMMENT '用户数量',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='邀请记录';

-- ----------------------------
-- Table structure for ji_fen
-- ----------------------------
DROP TABLE IF EXISTS `ji_fen`;
CREATE TABLE `ji_fen` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '积分明细id',
  `content` varchar(2000) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '内容',
  `create_at` varchar(255) DEFAULT NULL COMMENT '时间',
  `des` varchar(255) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '描述',
  `number` varchar(255) DEFAULT NULL COMMENT '数量',
  `user_id` varchar(255) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '用户id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=5567 DEFAULT CHARSET=big5 COMMENT='积分记录';

-- ----------------------------
-- Table structure for member
-- ----------------------------
DROP TABLE IF EXISTS `member`;
CREATE TABLE `member` (
  `member_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '会员特权id',
  `member_img` varchar(255) DEFAULT NULL COMMENT '特权图标',
  `member_name` varchar(255) DEFAULT NULL COMMENT '特权名称',
  `sort` varchar(255) DEFAULT NULL COMMENT '排序',
  PRIMARY KEY (`member_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8 COMMENT='会员特权图片';

-- ----------------------------
-- Table structure for member_grade
-- ----------------------------
DROP TABLE IF EXISTS `member_grade`;
CREATE TABLE `member_grade` (
  `member_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '会员等级id',
  `create_time` varchar(255) DEFAULT NULL COMMENT '创建时间',
  `fei_rate` varchar(255) DEFAULT NULL COMMENT '二级佣金',
  `grade` int(11) DEFAULT NULL COMMENT '等级',
  `people_num` int(11) DEFAULT NULL COMMENT '所需人数',
  `rate` varchar(255) DEFAULT NULL COMMENT '佣金',
  `zhi_rate` varchar(255) DEFAULT NULL COMMENT '一级佣金',
  `classify` int(11) DEFAULT NULL COMMENT '两个条件 1并且 2或者',
  `orders_money` decimal(19,2) DEFAULT NULL COMMENT '所需订单金额',
  `pay_money` decimal(10,2) DEFAULT NULL COMMENT '售价',
  PRIMARY KEY (`member_id`)
) ENGINE=MyISAM AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COMMENT='会员等级';

-- ----------------------------
-- Table structure for menu_info
-- ----------------------------
DROP TABLE IF EXISTS `menu_info`;
CREATE TABLE `menu_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '编号',
  `create_at` varchar(255) DEFAULT NULL COMMENT '创建时间',
  `menu_list` varchar(255) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '菜单集合',
  `menu_name` varchar(255) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '菜单名称',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=big5 COMMENT='暂未使用';

-- ----------------------------
-- Table structure for message_info
-- ----------------------------
DROP TABLE IF EXISTS `message_info`;
CREATE TABLE `message_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '消息id',
  `content` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '内容',
  `create_at` varchar(600) DEFAULT NULL COMMENT '创建时间',
  `image` varchar(600) DEFAULT NULL COMMENT '图片',
  `is_see` varchar(600) DEFAULT NULL COMMENT '0未读 2已读',
  `send_state` varchar(600) DEFAULT NULL COMMENT '暂未使用',
  `send_time` varchar(600) DEFAULT NULL COMMENT '暂未使用',
  `state` varchar(600) DEFAULT NULL COMMENT '状态',
  `title` varchar(600) CHARACTER SET utf8 COLLATE utf8_unicode_ci DEFAULT NULL COMMENT '标题',
  `url` varchar(600) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '暂未使用',
  `type` varchar(600) DEFAULT NULL COMMENT '分类',
  `platform` varchar(255) DEFAULT NULL COMMENT '来源',
  `user_id` varchar(255) DEFAULT NULL COMMENT '用户id',
  `user_name` varchar(255) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '用户名称',
  `to_user_name` varchar(255) DEFAULT NULL COMMENT '暂未使用',
  `from_user_name` varchar(255) DEFAULT NULL COMMENT '暂未使用',
  `open_id` varchar(255) DEFAULT NULL COMMENT '暂未使用',
  `wx_biz_msg_crypt` text COMMENT '暂未使用',
  `money` decimal(10,2) DEFAULT NULL COMMENT '暂未使用',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=43371 DEFAULT CHARSET=big5 COMMENT='用户消息';

-- ----------------------------
-- Table structure for money_details
-- ----------------------------
DROP TABLE IF EXISTS `money_details`;
CREATE TABLE `money_details` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '钱包明细id',
  `user_id` int(11) DEFAULT NULL COMMENT '用户id',
  `type` int(11) DEFAULT NULL COMMENT '类型 1增加 2减少',
  `classify` int(11) DEFAULT NULL COMMENT '分类 1结算 2积分 3任务 4提现',
  `title` varchar(255) DEFAULT NULL COMMENT '标题',
  `content` varchar(1000) DEFAULT NULL COMMENT '内容',
  `money` decimal(10,2) DEFAULT NULL COMMENT '金额',
  `create_time` varchar(64) DEFAULT NULL COMMENT '时间',
  `merchant_id` bigint(20) DEFAULT NULL COMMENT '商户id',
  `by_user_id` bigint(20) DEFAULT NULL COMMENT '对方用户id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2151 DEFAULT CHARSET=utf8 COMMENT='钱包明细';

-- ----------------------------
-- Table structure for msg
-- ----------------------------
DROP TABLE IF EXISTS `msg`;
CREATE TABLE `msg` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '验证码id',
  `code` varchar(255) DEFAULT NULL COMMENT '验证码',
  `phone` varchar(255) DEFAULT NULL COMMENT '手机号',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `index_name` (`code`,`phone`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=71 DEFAULT CHARSET=big5 COMMENT='验证码';

-- ----------------------------
-- Table structure for mystery_box
-- ----------------------------
DROP TABLE IF EXISTS `mystery_box`;
CREATE TABLE `mystery_box` (
  `mystery_box_id` bigint(20) NOT NULL COMMENT '盲盒id',
  `mystery_box_type_id` int(11) DEFAULT NULL COMMENT '盲盒分类id',
  `create_time` varchar(255) DEFAULT NULL COMMENT '创建时间',
  `goods_id` bigint(20) DEFAULT NULL COMMENT '商品id',
  `sales_num` int(11) DEFAULT NULL COMMENT '销量',
  `status` int(11) DEFAULT NULL COMMENT '状态 1上架  2下架',
  `cover_img` varchar(255) DEFAULT NULL COMMENT '封面图',
  `title` varchar(255) DEFAULT NULL COMMENT '标题',
  `price` decimal(19,2) DEFAULT NULL COMMENT '售价',
  `money` decimal(19,2) DEFAULT NULL COMMENT '盲盒价格',
  `user_ids` varchar(255) DEFAULT NULL COMMENT '特殊用户',
  PRIMARY KEY (`mystery_box_id`)
) ENGINE=MyISAM DEFAULT CHARSET=utf8mb4 COMMENT='盲盒';

-- ----------------------------
-- Table structure for mystery_box_type
-- ----------------------------
DROP TABLE IF EXISTS `mystery_box_type`;
CREATE TABLE `mystery_box_type` (
  `mystery_box_type_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '盲盒分类id',
  `mystery_box_type_name` varchar(255) DEFAULT NULL COMMENT '盲盒分类名称',
  `mystery_box_type_image` varchar(2000) DEFAULT NULL COMMENT '盲盒分类图片',
  `mystery_box_type_price` decimal(10,2) DEFAULT NULL COMMENT '盲盒分类价格',
  `commission_price` decimal(10,2) DEFAULT NULL COMMENT '佣金',
  `status` int(11) DEFAULT NULL COMMENT '状态 1上架 2下架',
  `create_time` varchar(64) DEFAULT NULL COMMENT '创建时间',
  `sort` int(11) DEFAULT NULL COMMENT '排序',
  PRIMARY KEY (`mystery_box_type_id`)
) ENGINE=InnoDB AUTO_INCREMENT=23 DEFAULT CHARSET=utf8mb4 COMMENT='盲盒分类';

-- ----------------------------
-- Table structure for orders
-- ----------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `consignee` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '收货人',
  `create_at` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '创建时间',
  `descrition` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '订单备注',
  `detail` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '详细地址',
  `img` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '商品图片',
  `mobile` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '电话',
  `number` int(11) DEFAULT NULL COMMENT '商品个数',
  `order_num` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '订单号',
  `pay_money` decimal(18,2) DEFAULT NULL COMMENT '支付金额',
  `price` decimal(18,2) DEFAULT NULL COMMENT '价格',
  `status` int(11) DEFAULT NULL COMMENT '订单状态（1待付款 2已付款 3已发货 4已收货 5已取消 6退款中 7已退款 8拒绝退款 9拼团中 10已评价）',
  `title` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '标题',
  `type` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '类型',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  `finish_time` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '完成时间',
  `pay_time` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '支付时间',
  `pay_way` int(11) DEFAULT NULL COMMENT '支付方式（1app微信 2微信公众号 3微信小程序 4app支付宝 5H5支付宝 6零钱）',
  `user_coupons_id` bigint(20) DEFAULT NULL COMMENT '用户优惠券id',
  `commission_price` decimal(18,2) DEFAULT NULL COMMENT '订单佣金',
  `relation_id` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '会员邀请码id',
  `provinces` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '省市区',
  `express_name` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '快递名称',
  `express_number` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '快递单号',
  `refund` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '退款理由',
  `goods_id` bigint(20) DEFAULT NULL COMMENT '商品id',
  `is_express` int(11) DEFAULT NULL COMMENT '是否需要发货(1需要发货 2无需发货)',
  `is_refund` int(11) DEFAULT NULL COMMENT '是否可以退款（2不可退款）',
  `refused_refund` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '拒绝退款理由',
  `sku_id` bigint(20) DEFAULT NULL COMMENT 'skuid',
  `pay_num` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '支付单号',
  `detail_json` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '商品sku信息',
  `group_sku_id` bigint(20) DEFAULT NULL COMMENT '拼团商品skuId',
  `pink_id` bigint(20) DEFAULT NULL COMMENT '拼团id',
  `seckill_id` bigint(20) DEFAULT NULL COMMENT '秒杀id',
  `pink_status` int(11) DEFAULT NULL COMMENT '拼团状态',
  `postage_price` decimal(18,2) DEFAULT NULL COMMENT '邮费',
  `group_pink_id` bigint(20) DEFAULT NULL COMMENT '加入拼团团体id',
  `order_type` int(11) DEFAULT NULL COMMENT '订单类型（1普通订单 2拼团 3秒杀）',
  `group_id` bigint(20) DEFAULT NULL COMMENT '拼团商品Id',
  `sec_kill_id` bigint(20) DEFAULT NULL COMMENT '秒杀商品id',
  `merchant_id` bigint(20) DEFAULT NULL COMMENT '商户id',
  `express_time` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '发货时间',
  `coupon_money` decimal(18,2) DEFAULT NULL COMMENT '优惠券金额',
  `virtual_id` bigint(20) DEFAULT NULL COMMENT '虚拟商品id',
  `store_id` bigint(20) DEFAULT NULL COMMENT '店铺d',
  `store_name` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '店铺名称',
  `is_repeat` int(11) DEFAULT NULL COMMENT '是否复购（1普通购买 2复购）',
  `pay_nums` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '暂未使用',
  `is_cart` int(11) DEFAULT NULL COMMENT '购物车订单 1',
  `send_way` int(11) DEFAULT NULL COMMENT '1自提 2配送',
  `start_time` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '配送时间',
  `is_third_party` int(11) DEFAULT NULL COMMENT '是否是第三方配送 0:不是 1是',
  `latitude` double DEFAULT NULL COMMENT '经度',
  `longitude` double DEFAULT NULL COMMENT '未读',
  `details` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '详细地址 包括省市区',
  `distance` varchar(64) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '距离',
  `fei_money` decimal(19,2) DEFAULT NULL COMMENT '二级佣金',
  `fei_user_id` bigint(20) DEFAULT NULL COMMENT '二级用户id',
  `refund_goods_status` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '仅退款货物状态 1收到货 2未收到货',
  `refund_img` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '退款图片',
  `refund_money` decimal(19,2) DEFAULT NULL COMMENT '退款金额',
  `refund_order_num` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '退货订单号',
  `refund_phone` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '退货手机号',
  `refund_reason` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '仅退款申请原因',
  `refund_type` int(11) DEFAULT NULL COMMENT '退款方式 1退货退款 2仅退款',
  `zhi_money` decimal(19,2) DEFAULT NULL COMMENT '一级佣金',
  `zhi_user_id` bigint(20) DEFAULT NULL COMMENT '一级用户',
  `mystery_box_type_id` bigint(20) DEFAULT NULL COMMENT '盲盒id',
  `old_status` int(11) DEFAULT NULL COMMENT '退货前状态',
  `city` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '城市',
  `district` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '区',
  `fei_user_name` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '二级用户名称',
  `zhi_user_name` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '一级用户名称',
  `tsfy_campaign_id` bigint(20) DEFAULT NULL COMMENT '推三返一活动单ID',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `user_id` (`user_id`),
  KEY `user_coupons_id` (`user_coupons_id`),
  KEY `seckill_id` (`seckill_id`),
  KEY `group_id` (`group_id`),
  KEY `virtual_id` (`virtual_id`),
  KEY `store_id` (`store_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3033 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='订单';

-- ----------------------------
-- Table structure for pay_details
-- ----------------------------
DROP TABLE IF EXISTS `pay_details`;
CREATE TABLE `pay_details` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '充值记录id',
  `classify` int(11) DEFAULT NULL COMMENT '分类（1微信 2支付宝）',
  `order_id` varchar(64) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '订单id',
  `money` decimal(10,2) DEFAULT NULL COMMENT '充值金额',
  `user_id` int(11) DEFAULT NULL COMMENT '用户id',
  `state` int(11) DEFAULT '0' COMMENT '0待支付 1支付成功 2失败',
  `create_time` varchar(100) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '创建时间',
  `pay_time` varchar(100) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '支付时间',
  `member` int(11) DEFAULT NULL COMMENT '会员id',
  `type` int(11) DEFAULT NULL COMMENT '类型',
  `remark` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=401 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='充值记录';

-- ----------------------------
-- Table structure for self_activity
-- ----------------------------
DROP TABLE IF EXISTS `self_activity`;
CREATE TABLE `self_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自营菜单id',
  `create_at` varchar(255) DEFAULT NULL COMMENT '时间',
  `image_url` varchar(255) DEFAULT NULL COMMENT '图片',
  `state` varchar(255) DEFAULT NULL COMMENT '分类',
  `url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '地址',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '标题',
  `content` varchar(500) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '内容',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=41 DEFAULT CHARSET=big5 ROW_FORMAT=DYNAMIC COMMENT='自营菜单';

-- ----------------------------
-- Table structure for self_banner
-- ----------------------------
DROP TABLE IF EXISTS `self_banner`;
CREATE TABLE `self_banner` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自营轮播图',
  `create_at` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '时间',
  `img_url` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '图片',
  `link_url` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '地址',
  `sort` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '排序',
  `type` int(11) DEFAULT NULL COMMENT '类型',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='自营轮播图';

-- ----------------------------
-- Table structure for self_cart
-- ----------------------------
DROP TABLE IF EXISTS `self_cart`;
CREATE TABLE `self_cart` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '购物车',
  `goods_id` bigint(20) DEFAULT NULL COMMENT '商品id',
  `number` int(11) DEFAULT NULL COMMENT '数量',
  `sku_id` bigint(20) DEFAULT NULL COMMENT 'skuId',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  `merchant_id` bigint(20) DEFAULT NULL COMMENT '商户id',
  `store_id` bigint(20) DEFAULT NULL COMMENT '店铺id',
  `store_name` varchar(255) DEFAULT NULL COMMENT '店铺名称',
  `create_time` varchar(255) DEFAULT NULL COMMENT '时间',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `goods_id` (`goods_id`),
  KEY `sku_id` (`sku_id`),
  KEY `user_id` (`user_id`),
  KEY `store_id` (`store_id`),
  KEY `merchant_id` (`merchant_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1289 DEFAULT CHARSET=utf8 COMMENT='自营购物车';

-- ----------------------------
-- Table structure for self_coupon
-- ----------------------------
DROP TABLE IF EXISTS `self_coupon`;
CREATE TABLE `self_coupon` (
  `coupon_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '优惠券id',
  `coupon_name` varchar(255) DEFAULT NULL COMMENT '优惠券名称',
  `create_time` varchar(255) DEFAULT NULL COMMENT '创建时间',
  `goods_ids` varchar(255) DEFAULT NULL COMMENT '商品id多个',
  `goods_images` text COMMENT '商品图片',
  `less_money` varchar(255) DEFAULT NULL COMMENT '优惠券面值',
  `min_money` varchar(255) DEFAULT NULL COMMENT '优惠券最低消费',
  `sort` int(11) DEFAULT NULL COMMENT '排序',
  `status` int(11) DEFAULT NULL COMMENT '状态（1开启 2关闭）',
  `type` int(11) DEFAULT NULL COMMENT '优惠券类型（1通用券 2商品券）',
  `valid_day` int(11) DEFAULT NULL COMMENT '优惠券有效期限(天)',
  `store_id` bigint(20) DEFAULT NULL COMMENT '店铺id',
  `merchant_id` bigint(20) DEFAULT NULL COMMENT '商户id',
  `store_name` varchar(255) DEFAULT NULL COMMENT '店铺名称',
  PRIMARY KEY (`coupon_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=41 DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='优惠券';

-- ----------------------------
-- Table structure for self_coupon_issue
-- ----------------------------
DROP TABLE IF EXISTS `self_coupon_issue`;
CREATE TABLE `self_coupon_issue` (
  `coupon_issue_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '优惠券发布id',
  `coupon_id` bigint(20) DEFAULT NULL COMMENT '优惠券id',
  `coupon_name` varchar(255) DEFAULT NULL COMMENT '优惠券名称',
  `create_time` varchar(255) DEFAULT NULL COMMENT '创建时间',
  `end_time` varchar(255) DEFAULT NULL COMMENT '结束时间',
  `is_limit` int(11) DEFAULT NULL COMMENT '是否限量（1限量 2不限量）',
  `issue_number` int(11) DEFAULT NULL COMMENT '发布数量',
  `remain_number` int(11) DEFAULT NULL COMMENT '剩余数量',
  `start_time` varchar(255) DEFAULT NULL COMMENT '开始时间',
  `status` int(11) DEFAULT NULL COMMENT '状态（1开启 2关闭）',
  `type` int(11) DEFAULT NULL COMMENT '优惠券类型（1通用券 2商品券）',
  `goods_ids` varchar(255) DEFAULT NULL COMMENT '商品id 多个',
  `store_id` bigint(20) DEFAULT NULL COMMENT '店铺id',
  `merchant_id` bigint(20) DEFAULT NULL COMMENT '商户id',
  `store_name` varchar(255) DEFAULT NULL COMMENT '店铺名称',
  `goods_images` varchar(255) DEFAULT NULL COMMENT '商品图片',
  `less_money` varchar(255) DEFAULT NULL COMMENT '抵扣金额',
  `min_money` varchar(255) DEFAULT NULL COMMENT '最低使用金额',
  PRIMARY KEY (`coupon_issue_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='优惠券发布';

-- ----------------------------
-- Table structure for self_coupon_user
-- ----------------------------
DROP TABLE IF EXISTS `self_coupon_user`;
CREATE TABLE `self_coupon_user` (
  `coupon_user_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户优惠券id',
  `coupon_id` bigint(20) DEFAULT NULL COMMENT '优惠券id',
  `coupon_issue_id` bigint(20) DEFAULT NULL COMMENT '领取优惠券id',
  `coupon_name` varchar(255) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '优惠券名称',
  `create_time` varchar(255) DEFAULT NULL COMMENT '创建时间',
  `failure_time` varchar(255) DEFAULT NULL COMMENT '失效时间',
  `goods_ids` varchar(255) DEFAULT NULL COMMENT '商品id 多个',
  `less_money` varchar(255) DEFAULT NULL COMMENT '面值',
  `min_money` varchar(255) DEFAULT NULL COMMENT '最低使用金额',
  `nick_name` varchar(255) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '用户昵称',
  `status` int(11) DEFAULT NULL COMMENT '状态（1未使用 2已使用 3已过期）',
  `type` int(11) DEFAULT NULL COMMENT '优惠券类型（1通用券 2商品券）',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  `store_id` bigint(20) DEFAULT NULL COMMENT '店铺id',
  `merchant_id` bigint(20) DEFAULT NULL COMMENT '商户id',
  `store_name` varchar(255) DEFAULT NULL COMMENT '店铺名称',
  `goods_images` varchar(255) DEFAULT NULL COMMENT '商品图片',
  PRIMARY KEY (`coupon_user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=587 DEFAULT CHARSET=utf8 COMMENT='用户优惠券';

-- ----------------------------
-- Table structure for self_goods_attr
-- ----------------------------
DROP TABLE IF EXISTS `self_goods_attr`;
CREATE TABLE `self_goods_attr` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '规格id',
  `attr_name` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '规格名称',
  `goods_id` bigint(20) DEFAULT NULL COMMENT '商品id',
  `rule_id` bigint(20) DEFAULT NULL COMMENT '规格模板id',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `goods_id` (`goods_id`) USING BTREE,
  KEY `rule_id` (`rule_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=248 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='商品规格';

-- ----------------------------
-- Table structure for self_goods_attr_value
-- ----------------------------
DROP TABLE IF EXISTS `self_goods_attr_value`;
CREATE TABLE `self_goods_attr_value` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '规格值',
  `detail` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '属性值组合:{尺寸: "7寸", 颜色: "红底"}',
  `goods_id` bigint(20) DEFAULT NULL COMMENT '商品id',
  `attr_id` bigint(20) DEFAULT NULL COMMENT '规格id',
  `value` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '规格属性名称',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `id` (`id`,`goods_id`,`attr_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=959 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='商品规格值';

-- ----------------------------
-- Table structure for self_goods_brand
-- ----------------------------
DROP TABLE IF EXISTS `self_goods_brand`;
CREATE TABLE `self_goods_brand` (
  `brand_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '品牌id',
  `brand_name` varchar(255) DEFAULT NULL COMMENT '品牌名称',
  `create_time` varchar(255) DEFAULT NULL COMMENT '创建时间',
  `names` varchar(255) DEFAULT NULL COMMENT '品牌别名',
  PRIMARY KEY (`brand_id`) USING BTREE,
  UNIQUE KEY `brand_id` (`brand_id`) USING BTREE,
  KEY `brand_id_2` (`brand_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='商品品牌';

-- ----------------------------
-- Table structure for self_goods_comment
-- ----------------------------
DROP TABLE IF EXISTS `self_goods_comment`;
CREATE TABLE `self_goods_comment` (
  `comment_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '评论id',
  `content` text COMMENT '内容',
  `create_time` varchar(255) DEFAULT NULL COMMENT '创建时间',
  `goods_id` bigint(20) DEFAULT NULL COMMENT '商品id',
  `img` text COMMENT '图片',
  `sku` varchar(255) DEFAULT NULL COMMENT '商品规格名称',
  `user_header` varchar(255) DEFAULT NULL COMMENT '用户头像',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  `user_name` varchar(255) DEFAULT NULL COMMENT '用户昵称',
  `order_id` bigint(20) DEFAULT NULL COMMENT '订单id',
  `sku_id` varchar(255) DEFAULT NULL COMMENT 'skuId',
  `reply` varchar(255) DEFAULT NULL COMMENT '回复',
  `score` int(11) DEFAULT NULL COMMENT '评分',
  `score_type` int(11) DEFAULT NULL COMMENT '分数类型（1好评 2中评 3差评）',
  PRIMARY KEY (`comment_id`) USING BTREE,
  KEY `comment_id` (`comment_id`,`goods_id`,`user_id`,`order_id`,`sku_id`,`score_type`)
) ENGINE=InnoDB AUTO_INCREMENT=51 DEFAULT CHARSET=utf8 COMMENT='商品评论';

-- ----------------------------
-- Table structure for self_goods_rule
-- ----------------------------
DROP TABLE IF EXISTS `self_goods_rule`;
CREATE TABLE `self_goods_rule` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '模板id',
  `create_time` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '时间',
  `rule_name` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '模板名称',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `id` (`id`,`rule_name`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=49 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='商品规格模板';

-- ----------------------------
-- Table structure for self_goods_rule_value
-- ----------------------------
DROP TABLE IF EXISTS `self_goods_rule_value`;
CREATE TABLE `self_goods_rule_value` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '模板规格id',
  `detail` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '模板规格',
  `rule_id` bigint(20) DEFAULT NULL COMMENT '模板id',
  `value` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '模板规格名称',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `id` (`id`,`rule_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=176 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='商品规格模板值';

-- ----------------------------
-- Table structure for self_goods_sku
-- ----------------------------
DROP TABLE IF EXISTS `self_goods_sku`;
CREATE TABLE `self_goods_sku` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '商品skuId',
  `goods_id` bigint(20) DEFAULT NULL COMMENT '商品id',
  `sku_img` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '图片',
  `sku_original_price` double DEFAULT NULL COMMENT '原价',
  `sku_price` double DEFAULT NULL COMMENT '现价',
  `member_price` double DEFAULT NULL COMMENT '会员价',
  `detail_json` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT 'sku信息，json封装',
  `sales` int(11) DEFAULT NULL COMMENT '销量',
  `stock` int(11) DEFAULT NULL COMMENT '库存',
  `help_goods_id` bigint(20) DEFAULT NULL COMMENT '助力商品id',
  `mystery_box_id` bigint(20) DEFAULT NULL COMMENT '盲盒商品id',
  `agency_price` double DEFAULT NULL COMMENT '代理商价格',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `goods_id` (`goods_id`) USING BTREE,
  KEY `goods_id_2` (`goods_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=8563 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='商品sku';

-- ----------------------------
-- Table structure for self_goods_virtual
-- ----------------------------
DROP TABLE IF EXISTS `self_goods_virtual`;
CREATE TABLE `self_goods_virtual` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '虚拟商品',
  `content` varchar(255) DEFAULT NULL COMMENT '内容',
  `create_time` varchar(255) DEFAULT NULL COMMENT '时间',
  `goods_id` bigint(20) DEFAULT NULL COMMENT '商品id',
  `status` varchar(255) DEFAULT NULL COMMENT '状态（1正常 2关闭 3已使用）',
  `cover_img` varchar(255) DEFAULT NULL COMMENT '封面图',
  `title` varchar(255) DEFAULT NULL COMMENT '标题',
  `link_url` varchar(255) DEFAULT NULL COMMENT '地址',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='虚拟商品';

-- ----------------------------
-- Table structure for self_group
-- ----------------------------
DROP TABLE IF EXISTS `self_group`;
CREATE TABLE `self_group` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '拼团id',
  `commission_price` double DEFAULT NULL COMMENT '佣金',
  `cover_img` varchar(255) DEFAULT NULL COMMENT '封面图',
  `create_time` varchar(255) DEFAULT NULL COMMENT '时间',
  `descrition` text COMMENT '描述',
  `end_time` varchar(255) DEFAULT NULL COMMENT '结束时间',
  `goods_id` bigint(20) DEFAULT NULL COMMENT '商品id',
  `group_number` int(11) DEFAULT NULL COMMENT '成团数量',
  `hours` int(11) DEFAULT NULL COMMENT '时效  小时',
  `img` text COMMENT '图片',
  `member_price` double DEFAULT NULL COMMENT '会员价',
  `number` int(11) DEFAULT NULL COMMENT '参团人数',
  `original_price` double DEFAULT NULL COMMENT '原价',
  `postage_price` double DEFAULT NULL COMMENT '邮费',
  `price` double DEFAULT NULL COMMENT '现价',
  `start_time` varchar(255) DEFAULT NULL COMMENT '开始时间',
  `status` int(11) DEFAULT NULL COMMENT '状态（1上架 2下架）',
  `title` varchar(255) DEFAULT NULL COMMENT '标题',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `id` (`id`,`goods_id`,`status`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='拼团';

-- ----------------------------
-- Table structure for self_group_pink
-- ----------------------------
DROP TABLE IF EXISTS `self_group_pink`;
CREATE TABLE `self_group_pink` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '拼团团体id',
  `count_number` int(11) DEFAULT NULL COMMENT '拼团人数',
  `create_time` varchar(255) DEFAULT NULL COMMENT '时间',
  `end_time` varchar(255) DEFAULT NULL COMMENT '结束时间',
  `group_id` bigint(20) DEFAULT NULL COMMENT '拼团id',
  `need_number` int(11) DEFAULT NULL COMMENT '需要人数',
  `start_time` varchar(255) DEFAULT NULL COMMENT '开始时间',
  `status` int(11) DEFAULT NULL COMMENT '拼团状态（1拼团中 2已完成 3未完成）',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `create_time` (`create_time`,`end_time`,`group_id`,`start_time`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='拼团团体';

-- ----------------------------
-- Table structure for self_group_pink_user
-- ----------------------------
DROP TABLE IF EXISTS `self_group_pink_user`;
CREATE TABLE `self_group_pink_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '拼团用户',
  `create_time` varchar(255) DEFAULT NULL COMMENT '创建时间',
  `group_pink_id` bigint(20) DEFAULT NULL COMMENT '拼团团体id',
  `header_img` varchar(255) DEFAULT NULL COMMENT '头像',
  `mobile` varchar(255) DEFAULT NULL COMMENT '电话',
  `nick_name` varchar(255) DEFAULT NULL COMMENT '昵称',
  `order_id` varchar(255) DEFAULT NULL COMMENT '订单id',
  `user_id` varchar(255) DEFAULT NULL COMMENT '用户id',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `group_pink_id` (`group_pink_id`,`order_id`,`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='拼团用户';

-- ----------------------------
-- Table structure for self_group_sku
-- ----------------------------
DROP TABLE IF EXISTS `self_group_sku`;
CREATE TABLE `self_group_sku` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '拼团skuId',
  `detail_json` varchar(255) DEFAULT NULL COMMENT 'skuJson封装',
  `goods_id` bigint(20) DEFAULT NULL COMMENT '商品id',
  `member_price` double DEFAULT NULL COMMENT '会员价',
  `pink_price` double DEFAULT NULL COMMENT '拼团价格',
  `pink_stock` int(11) DEFAULT NULL COMMENT '拼团库存id',
  `sales` int(11) DEFAULT NULL COMMENT '销量',
  `sku_img` varchar(255) DEFAULT NULL COMMENT '图片',
  `sku_original_price` double DEFAULT NULL COMMENT '原价',
  `sku_price` double DEFAULT NULL COMMENT '现价',
  `stock` int(11) DEFAULT NULL COMMENT '库存',
  `group_id` bigint(20) DEFAULT NULL COMMENT '拼团id',
  `sec_kill_price` double DEFAULT NULL COMMENT '秒杀现价',
  `sec_kill_stock` int(11) DEFAULT NULL COMMENT '秒杀库存',
  `sec_kill_id` bigint(20) DEFAULT NULL COMMENT '秒杀id',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `goods_id` (`goods_id`,`group_id`,`sec_kill_id`) USING BTREE,
  KEY `id` (`id`,`goods_id`,`group_id`,`sec_kill_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=46 DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='拼团sku';

-- ----------------------------
-- Table structure for self_order_relation
-- ----------------------------
DROP TABLE IF EXISTS `self_order_relation`;
CREATE TABLE `self_order_relation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '订单分销id',
  `commission_price` decimal(18,2) DEFAULT NULL COMMENT '佣金',
  `create_at` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '时间',
  `order_id` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '订单id',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  `detail` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '分销明细',
  `phone` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '手机号',
  `status` int(11) DEFAULT NULL COMMENT '1未到账 2已到账',
  `finish_time` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '收货时间',
  `goods_id` bigint(20) DEFAULT NULL COMMENT '商品id',
  `goods_img` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '商品图片',
  `goods_title` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '商品图片',
  `lower_user_id` bigint(20) DEFAULT NULL COMMENT '下级用户id',
  `lower_user_name` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '下级用户昵称',
  `money_from` int(11) DEFAULT NULL COMMENT '佣金来源（1直属 2自己 3非直属）',
  `pay_money` decimal(18,2) DEFAULT NULL COMMENT '支付金额',
  `commission_money` decimal(18,2) DEFAULT NULL COMMENT '代理佣金/团长佣金',
  `user_name` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '用户昵称',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `order_id` (`order_id`,`user_id`,`goods_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1364 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='订单分佣';

-- ----------------------------
-- Table structure for self_order_remind
-- ----------------------------
DROP TABLE IF EXISTS `self_order_remind`;
CREATE TABLE `self_order_remind` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '发货提醒 ',
  `create_time` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '时间',
  `orders_id` bigint(20) DEFAULT NULL COMMENT '订单id',
  `status` int(11) DEFAULT NULL COMMENT '状态（1提醒 2收到）',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `orders_id` (`orders_id`)
) ENGINE=InnoDB AUTO_INCREMENT=529 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='发货提醒';

-- ----------------------------
-- Table structure for self_prize
-- ----------------------------
DROP TABLE IF EXISTS `self_prize`;
CREATE TABLE `self_prize` (
  `prize_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '奖品id',
  `add_ji_fen` int(11) DEFAULT NULL COMMENT '中奖积分',
  `create_time` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '创建时间',
  `name` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '奖品展示名称',
  `prize_image` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '奖品图片',
  `prize_rule_id` bigint(20) DEFAULT NULL COMMENT '抽奖规则id',
  `type` int(11) DEFAULT NULL COMMENT '类型',
  `weight` int(11) DEFAULT NULL COMMENT '权重（1-100）',
  PRIMARY KEY (`prize_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='奖品';

-- ----------------------------
-- Table structure for self_prize_rule
-- ----------------------------
DROP TABLE IF EXISTS `self_prize_rule`;
CREATE TABLE `self_prize_rule` (
  `prize_rule_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '奖池id',
  `create_time` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '创建时间',
  `detail` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '活动规则',
  `ji_fen` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '消耗积分',
  `name` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '抽奖名称',
  `number` int(11) DEFAULT NULL COMMENT '每日抽取次数',
  `status` int(11) DEFAULT NULL COMMENT '状态（1开启 2关闭）',
  PRIMARY KEY (`prize_rule_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='奖池';

-- ----------------------------
-- Table structure for self_prize_user
-- ----------------------------
DROP TABLE IF EXISTS `self_prize_user`;
CREATE TABLE `self_prize_user` (
  `prize_user_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '抽奖记录id',
  `add_ji_fen` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '增加的积分',
  `create_time` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '创建时间',
  `less_ji_fen` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '减少的积分',
  `nick_name` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '昵称',
  `prize_id` bigint(20) DEFAULT NULL COMMENT '奖品id',
  `prize_rule_id` bigint(20) DEFAULT NULL COMMENT '奖池id',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  PRIMARY KEY (`prize_user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=72 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='抽奖记录';

-- ----------------------------
-- Table structure for self_sec_kill
-- ----------------------------
DROP TABLE IF EXISTS `self_sec_kill`;
CREATE TABLE `self_sec_kill` (
  `sec_kill_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '秒杀id',
  `commission_price` double DEFAULT NULL COMMENT '佣金',
  `cover_img` varchar(255) DEFAULT NULL COMMENT '封面图',
  `create_time` varchar(255) DEFAULT NULL COMMENT '时间',
  `descrition` text COMMENT '描述',
  `end_time` varchar(255) DEFAULT NULL COMMENT '结束时间',
  `goods_id` bigint(20) DEFAULT NULL COMMENT '商品id',
  `img` text COMMENT '图片',
  `member_price` double DEFAULT NULL COMMENT '会员价',
  `number` int(11) DEFAULT NULL COMMENT '数量',
  `original_price` double DEFAULT NULL COMMENT '原价',
  `postage_price` double DEFAULT NULL COMMENT '邮费',
  `price` double DEFAULT NULL COMMENT '现价',
  `sec_kill_time_id` bigint(20) DEFAULT NULL COMMENT '秒杀时间段id',
  `start_time` varchar(255) DEFAULT NULL COMMENT '开始时间',
  `status` int(11) DEFAULT NULL COMMENT '状态（1上架 2下架）',
  `title` varchar(255) DEFAULT NULL COMMENT '标题',
  `agency_price` double DEFAULT NULL,
  PRIMARY KEY (`sec_kill_id`) USING BTREE,
  KEY `goods_id` (`goods_id`) USING BTREE,
  KEY `sec_kill_id` (`sec_kill_id`,`goods_id`,`sec_kill_time_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for self_sec_kill_time
-- ----------------------------
DROP TABLE IF EXISTS `self_sec_kill_time`;
CREATE TABLE `self_sec_kill_time` (
  `sec_kill_time_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '秒杀时间段id',
  `start_hour` varchar(64) DEFAULT NULL COMMENT '秒杀结束时间',
  `status` int(11) DEFAULT NULL COMMENT '状态(1开启 2关闭)',
  PRIMARY KEY (`sec_kill_time_id`) USING BTREE,
  KEY `sec_kill_time_id` (`sec_kill_time_id`)
) ENGINE=InnoDB AUTO_INCREMENT=41 DEFAULT CHARSET=utf8 COMMENT='秒杀时间';

-- ----------------------------
-- Table structure for self_user_browse
-- ----------------------------
DROP TABLE IF EXISTS `self_user_browse`;
CREATE TABLE `self_user_browse` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '浏览记录',
  `cover_img` varchar(255) DEFAULT NULL COMMENT '封面图',
  `create_time` varchar(255) DEFAULT NULL COMMENT '时间',
  `goods_id` bigint(20) DEFAULT NULL COMMENT '商品id',
  `price` double DEFAULT NULL COMMENT '价格',
  `title` varchar(255) DEFAULT NULL COMMENT '标题',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `goods_id` (`goods_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2935 DEFAULT CHARSET=utf8 COMMENT='浏览记录';

-- ----------------------------
-- Table structure for self_user_collect
-- ----------------------------
DROP TABLE IF EXISTS `self_user_collect`;
CREATE TABLE `self_user_collect` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '收藏id',
  `cover_img` varchar(255) DEFAULT NULL COMMENT '封面图',
  `create_time` varchar(255) DEFAULT NULL COMMENT '时间',
  `goods_id` bigint(20) DEFAULT NULL COMMENT '商品id',
  `price` double DEFAULT NULL COMMENT '价格',
  `title` varchar(255) DEFAULT NULL COMMENT '标题',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `goods_id` (`goods_id`,`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=381 DEFAULT CHARSET=utf8 COMMENT='自营收藏';

-- ----------------------------
-- Table structure for sys_captcha
-- ----------------------------
DROP TABLE IF EXISTS `sys_captcha`;
CREATE TABLE `sys_captcha` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '图形验证码id',
  `code` varchar(255) DEFAULT NULL COMMENT '验证码',
  `expire_time` datetime DEFAULT NULL COMMENT '结束时间',
  `uuid` varchar(255) DEFAULT NULL COMMENT '标识',
  PRIMARY KEY (`id`)
) ENGINE=MyISAM AUTO_INCREMENT=3259 DEFAULT CHARSET=utf8mb4 COMMENT='增加验证码';

-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu` (
  `menu_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `parent_id` bigint(20) DEFAULT NULL COMMENT '父菜单ID，一级菜单为0',
  `name` varchar(50) DEFAULT NULL COMMENT '菜单名称',
  `url` varchar(200) DEFAULT NULL COMMENT '菜单URL',
  `perms` varchar(500) DEFAULT NULL COMMENT '授权(多个用逗号分隔，如：user:list,user:create)',
  `type` int(11) DEFAULT NULL COMMENT '类型   0：目录   1：菜单   2：按钮',
  `icon` varchar(50) DEFAULT NULL COMMENT '菜单图标',
  `order_num` int(11) DEFAULT NULL COMMENT '排序',
  PRIMARY KEY (`menu_id`) USING BTREE,
  KEY `menu_id` (`menu_id`,`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=292 DEFAULT CHARSET=utf8mb4 COMMENT='菜单管理';

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `role_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `role_name` varchar(100) DEFAULT NULL COMMENT '角色名称',
  `remark` varchar(100) DEFAULT NULL COMMENT '备注',
  `create_user_id` bigint(20) DEFAULT NULL COMMENT '创建者ID',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`role_id`) USING BTREE,
  KEY `role_id` (`role_id`,`create_user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COMMENT='角色';

-- ----------------------------
-- Table structure for sys_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `role_id` bigint(20) DEFAULT NULL COMMENT '角色ID',
  `menu_id` bigint(20) DEFAULT NULL COMMENT '菜单ID',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `role_id` (`role_id`,`menu_id`)
) ENGINE=InnoDB AUTO_INCREMENT=14407 DEFAULT CHARSET=utf8mb4 COMMENT='角色与菜单对应关系';

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户ID',
  `role_id` bigint(20) DEFAULT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `user_id` (`user_id`,`role_id`)
) ENGINE=InnoDB AUTO_INCREMENT=160 DEFAULT CHARSET=utf8mb4 COMMENT='用户与角色对应关系';

-- ----------------------------
-- Table structure for third_party_order
-- ----------------------------
DROP TABLE IF EXISTS `third_party_order`;
CREATE TABLE `third_party_order` (
  `id` bigint(20) NOT NULL COMMENT 'id',
  `buyer_address` varchar(255) DEFAULT NULL COMMENT '收货地址',
  `buyer_phone` varchar(255) DEFAULT NULL COMMENT '买家手机号',
  `couponfee` decimal(19,2) DEFAULT NULL COMMENT '优惠券费用(单位：元)',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `deliverfee` decimal(19,2) DEFAULT NULL COMMENT '运费(单位：元)',
  `delivery_id` varchar(255) DEFAULT NULL COMMENT '配送方式标识(标识不可更改)',
  `delivery_order_number` varchar(255) DEFAULT NULL COMMENT '配送方订单号',
  `dispatch_duration` int(11) DEFAULT NULL COMMENT '预计骑手接单时间',
  `distance` int(11) DEFAULT NULL COMMENT '配送距离(整数单位：米)',
  `fee` decimal(19,2) DEFAULT NULL COMMENT '实际运费(单位：元)',
  `finish_code` int(11) DEFAULT NULL COMMENT '收货码',
  `insurancefee` decimal(19,2) DEFAULT NULL COMMENT '保价费(单位：元)',
  `name` varchar(255) DEFAULT NULL COMMENT '骑手姓名',
  `order_number` varchar(255) DEFAULT NULL COMMENT '本地订单号',
  `order_status` int(11) DEFAULT NULL COMMENT '状态(这里存储的是配送方订单状态)',
  `phone` varchar(255) DEFAULT NULL COMMENT '骑手电话',
  `pickup_code` int(11) DEFAULT NULL COMMENT '取货码',
  `reach_time` int(11) DEFAULT NULL COMMENT '预计送达(秒级)',
  `seller_address` varchar(255) DEFAULT NULL COMMENT '发货地址',
  `shop_name` varchar(255) DEFAULT NULL COMMENT '商户名称',
  `status_explain` varchar(255) DEFAULT NULL COMMENT '订单状态说明',
  `tips` decimal(19,2) DEFAULT NULL COMMENT '小费(单位：元)',
  `weight` bigint(20) DEFAULT NULL COMMENT '总重量',
  PRIMARY KEY (`id`)
) ENGINE=MyISAM DEFAULT CHARSET=utf8mb4 COMMENT='第三方配送';

-- ----------------------------
-- Table structure for token
-- ----------------------------
DROP TABLE IF EXISTS `token`;
CREATE TABLE `token` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'tokenid',
  `user_id` varchar(255) DEFAULT NULL COMMENT '用户id',
  `uuid` varchar(255) DEFAULT NULL COMMENT 'token值',
  `admin_id` varchar(255) DEFAULT NULL COMMENT '管理员id',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `index_name` (`user_id`) USING BTREE,
  KEY `idx_token_uuid` (`uuid`),
  KEY `idx_token_user_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=17873 DEFAULT CHARSET=big5 COMMENT='用户和管理员token';

-- ----------------------------
-- Table structure for tsfy_campaign
-- ----------------------------
DROP TABLE IF EXISTS `tsfy_campaign`;
CREATE TABLE `tsfy_campaign` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `promoter_user_id` bigint(20) NOT NULL,
  `source_order_id` bigint(20) NOT NULL,
  `goods_id` bigint(20) NOT NULL,
  `title` varchar(255) DEFAULT NULL,
  `img` varchar(512) DEFAULT NULL,
  `goods_price` decimal(18,2) NOT NULL DEFAULT '0.00',
  `progress_count` int(11) NOT NULL DEFAULT '0',
  `completed_rounds` int(11) NOT NULL DEFAULT '0',
  `total_reward_amount` decimal(18,2) NOT NULL DEFAULT '0.00',
  `status` tinyint(4) NOT NULL DEFAULT '0' COMMENT '0进行中 1已关闭',
  `create_at` varchar(32) DEFAULT NULL,
  `close_at` varchar(32) DEFAULT NULL,
  `reward_pending_at` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_source_order` (`source_order_id`),
  KEY `idx_promoter` (`promoter_user_id`),
  KEY `idx_goods` (`goods_id`),
  KEY `idx_tsfy_campaign_source_order` (`source_order_id`),
  KEY `idx_tsfy_campaign_promoter` (`promoter_user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for tsfy_config
-- ----------------------------
DROP TABLE IF EXISTS `tsfy_config`;
CREATE TABLE `tsfy_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `enable` tinyint(4) NOT NULL DEFAULT '1' COMMENT '总开关 1开0关',
  `need_count` int(11) NOT NULL DEFAULT '3' COMMENT '每轮达标人数',
  `reward_price_source` varchar(32) NOT NULL DEFAULT 'goods_price' COMMENT '返现口径',
  `settle_on` varchar(32) NOT NULL DEFAULT 'receive' COMMENT '结算节点',
  `clawback_enable` tinyint(4) NOT NULL DEFAULT '1' COMMENT '追回开关',
  `update_at` varchar(32) DEFAULT NULL,
  `reward_delay_days` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for tsfy_invite
-- ----------------------------
DROP TABLE IF EXISTS `tsfy_invite`;
CREATE TABLE `tsfy_invite` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `campaign_id` bigint(20) NOT NULL,
  `invitee_user_id` bigint(20) NOT NULL,
  `order_id` bigint(20) DEFAULT NULL,
  `status` tinyint(4) NOT NULL DEFAULT '1' COMMENT '1待收货 2已收货 3已退款作废',
  `counted` tinyint(4) NOT NULL DEFAULT '0',
  `bind_from` varchar(32) NOT NULL DEFAULT 'scan',
  `create_at` varchar(32) DEFAULT NULL,
  `receive_at` varchar(32) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_campaign_invitee` (`campaign_id`,`invitee_user_id`),
  KEY `idx_order` (`order_id`),
  KEY `idx_invitee` (`invitee_user_id`),
  KEY `idx_tsfy_invite_campaign` (`campaign_id`),
  KEY `idx_tsfy_invite_order` (`order_id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for tsfy_reward_log
-- ----------------------------
DROP TABLE IF EXISTS `tsfy_reward_log`;
CREATE TABLE `tsfy_reward_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `campaign_id` bigint(20) NOT NULL,
  `round_no` int(11) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `amount` decimal(18,2) NOT NULL,
  `type` tinyint(4) NOT NULL COMMENT '1发放 2追回',
  `wallet_detail_id` bigint(20) DEFAULT NULL,
  `related_invite_ids` varchar(255) DEFAULT NULL,
  `create_at` varchar(32) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_campaign` (`campaign_id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for user_info
-- ----------------------------
DROP TABLE IF EXISTS `user_info`;
CREATE TABLE `user_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `address` varchar(255) CHARACTER SET utf8 COLLATE utf8_unicode_ci DEFAULT NULL COMMENT '地址',
  `create_at` varchar(255) DEFAULT NULL COMMENT '创建时间',
  `gender` varchar(255) DEFAULT NULL COMMENT '性别',
  `image_url` varchar(255) DEFAULT NULL COMMENT '头像',
  `jifen` decimal(18,2) DEFAULT NULL COMMENT '零钱',
  `name` varchar(255) CHARACTER SET utf8 COLLATE utf8_unicode_ci DEFAULT NULL COMMENT '姓名',
  `nick_name` varchar(2000) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '昵称',
  `open_id` varchar(255) DEFAULT NULL COMMENT 'open_id',
  `open_uid` varchar(255) DEFAULT NULL COMMENT '微信openId',
  `phone` varchar(255) DEFAULT NULL COMMENT '手机号',
  `pwd` varchar(255) DEFAULT NULL COMMENT '密码',
  `relation_id` varchar(255) DEFAULT NULL COMMENT '邀请码',
  `state` varchar(255) DEFAULT NULL COMMENT '状态',
  `zhifubao` varchar(255) DEFAULT NULL COMMENT '支付宝账号',
  `zhifubao_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_unicode_ci DEFAULT NULL COMMENT '支付宝昵称',
  `grade` varchar(255) DEFAULT NULL COMMENT '分销比例',
  `invitation` varchar(255) DEFAULT NULL COMMENT '邀请人邀请码',
  `balance` int(11) DEFAULT '0' COMMENT '邀请结算状态',
  `is_invitation` int(11) DEFAULT '0' COMMENT '暂未使用',
  `order_jifen` decimal(18,2) DEFAULT NULL COMMENT '积分',
  `platform` varchar(255) DEFAULT NULL COMMENT '来源',
  `jd` varchar(255) DEFAULT NULL COMMENT '京东pid',
  `pdd` varchar(255) DEFAULT NULL COMMENT '拼多多pid',
  `mp_id` varchar(255) DEFAULT NULL COMMENT '小程序id',
  `is_relation` int(11) DEFAULT '0' COMMENT '是否是会员',
  `is_tuan` int(11) DEFAULT '0' COMMENT '是否是团长',
  `grade_des` varchar(255) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '等级描述',
  `grade_index` varchar(255) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '邀请了几人',
  `grade_number` varchar(255) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '还差几人',
  `tb_openid` varchar(255) DEFAULT NULL COMMENT '淘宝id',
  `unionid` varchar(255) DEFAULT NULL COMMENT '微信公众id',
  `clientid` varchar(255) DEFAULT NULL COMMENT '消息推送id',
  `invitation_code` varchar(255) DEFAULT NULL COMMENT '六位邀请码',
  `end_time` varchar(255) DEFAULT NULL COMMENT '会员到期时间',
  `member` int(11) DEFAULT NULL COMMENT '是否是会员 1是',
  `is_new_user` int(11) DEFAULT NULL COMMENT '是否是新用户 1是',
  `fei_rate` varchar(255) DEFAULT NULL COMMENT '二级佣金',
  `zhi_rate` varchar(255) DEFAULT NULL COMMENT '一级佣金',
  `is_agency` int(11) DEFAULT NULL COMMENT '是否是代理商 1是',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `is_mystery_box` int(11) DEFAULT NULL COMMENT '如果为1 则不是新盲盒用户',
  `is_help_goods` int(11) DEFAULT NULL COMMENT '如果为1 则不是助力新用户',
  `clawback_debt` decimal(18,2) DEFAULT '0.00' COMMENT '推三返一待追回欠款',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `index_name` (`open_id`,`phone`,`relation_id`,`invitation`) USING BTREE,
  KEY `open_id` (`open_id`,`open_uid`,`relation_id`,`invitation`,`invitation_code`)
) ENGINE=InnoDB AUTO_INCREMENT=9425 DEFAULT CHARSET=big5 COMMENT='用户表';

-- ----------------------------
-- Table structure for user_money
-- ----------------------------
DROP TABLE IF EXISTS `user_money`;
CREATE TABLE `user_money` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '钱包id',
  `money` decimal(10,2) DEFAULT NULL COMMENT '钱包金额',
  `user_id` int(11) DEFAULT NULL COMMENT '用户id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=293 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='用户钱包';

-- ----------------------------
-- Table structure for user_money_details
-- ----------------------------
DROP TABLE IF EXISTS `user_money_details`;
CREATE TABLE `user_money_details` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '钱包详情id',
  `user_id` int(11) DEFAULT NULL COMMENT '用户id',
  `title` varchar(255) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '标题',
  `type` int(11) DEFAULT '1' COMMENT '类别（1充值2支出）',
  `money` decimal(10,2) DEFAULT NULL COMMENT '金额',
  `content` varchar(255) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '内容',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='钱包明细';

-- ----------------------------
-- Table structure for word_info
-- ----------------------------
DROP TABLE IF EXISTS `word_info`;
CREATE TABLE `word_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '公众号关键字回复',
  `create_at` varchar(200) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '时间',
  `lable` varchar(2000) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '关键字',
  `value` varchar(2000) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '回复值',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=big5 COMMENT='公众号关键词';

SET FOREIGN_KEY_CHECKS = 1;
