-- 创建数据库
CREATE DATABASE IF NOT EXISTS caipu DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE caipu;

-- 分类表
CREATE TABLE IF NOT EXISTS `category` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `icon` VARCHAR(200) COMMENT '分类图标URL',
  `sort` INT NOT NULL DEFAULT 0 COMMENT '排序',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品分类';

-- 菜品表
CREATE TABLE IF NOT EXISTS `dish` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `category_id` BIGINT COMMENT '分类ID',
  `name` VARCHAR(100) NOT NULL COMMENT '菜品名称',
  `description` TEXT COMMENT '菜品描述',
  `price` DECIMAL(10,2) COMMENT '参考价格',
  `image_url` VARCHAR(500) COMMENT '菜品图片',
  `ingredients` TEXT COMMENT '食材列表(JSON)',
  `steps` TEXT COMMENT '步骤列表(JSON)',
  `tags` VARCHAR(200) COMMENT '标签，逗号分隔',
  `is_available` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否上架',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX `idx_category_id` (`category_id`),
  INDEX `idx_is_available` (`is_available`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品';

-- 购物车表
CREATE TABLE IF NOT EXISTS `cart_item` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `dish_id` BIGINT NOT NULL COMMENT '菜品ID',
  `quantity` INT NOT NULL DEFAULT 1 COMMENT '数量',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '添加时间',
  INDEX `idx_dish_id` (`dish_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车';

-- 初始化分类数据
INSERT INTO `category` (`name`, `sort`) VALUES
('川菜', 1),
('粤菜', 2),
('江浙菜', 3),
('家常菜', 4),
('汤品', 5),
('素食', 6);

-- 初始化菜品数据
INSERT INTO `dish` (`category_id`, `name`, `description`, `price`, `tags`, `ingredients`, `steps`, `is_available`) VALUES
(1, '麻婆豆腐', '经典川菜，麻辣鲜香，嫩滑豆腐配上香浓的肉末酱汁，下饭神器', 18.00, '麻辣,下饭,经典',
 '[{"name":"嫩豆腐","amount":"500g"},{"name":"猪肉末","amount":"100g"},{"name":"豆瓣酱","amount":"2勺"},{"name":"花椒粉","amount":"适量"},{"name":"葱花","amount":"适量"}]',
 '[{"step":1,"desc":"豆腐切块，入沸水中焯烫1分钟，捞出备用"},{"step":2,"desc":"锅热油，下肉末炒散变色"},{"step":3,"desc":"加入豆瓣酱炒出红油，加入适量水烧开"},{"step":4,"desc":"下豆腐轻轻翻炒，勾芡"},{"step":5,"desc":"撒花椒粉和葱花出锅"}]',
 1),
(1, '回锅肉', '肥而不腻的经典川菜，猪肉与青蒜的完美搭配', 28.00, '川菜,家常,经典',
 '[{"name":"猪五花肉","amount":"300g"},{"name":"青蒜","amount":"2根"},{"name":"豆瓣酱","amount":"1勺"},{"name":"甜面酱","amount":"1勺"}]',
 '[{"step":1,"desc":"猪肉冷水下锅，加姜葱煮熟，捞出切片"},{"step":2,"desc":"锅中少油，下肉片煸炒出油脂"},{"step":3,"desc":"加豆瓣酱和甜面酱炒香"},{"step":4,"desc":"下青蒜翻炒均匀即可"}]',
 1),
(4, '番茄炒蛋', '最经典的家常菜，简单好吃，老少皆宜', 12.00, '家常,简单,快手',
 '[{"name":"番茄","amount":"2个"},{"name":"鸡蛋","amount":"3个"},{"name":"盐","amount":"适量"},{"name":"糖","amount":"少许"}]',
 '[{"step":1,"desc":"番茄切块，鸡蛋打散加少许盐"},{"step":2,"desc":"热锅热油，鸡蛋液倒入快速翻炒成块，盛出"},{"step":3,"desc":"同锅下番茄翻炒出汁，加盐和少许糖"},{"step":4,"desc":"倒入炒好的鸡蛋翻炒均匀即可"}]',
 1),
(5, '西红柿蛋花汤', '清爽鲜美的家常汤品，简单易做', 8.00, '汤,清淡,快手',
 '[{"name":"番茄","amount":"1个"},{"name":"鸡蛋","amount":"2个"},{"name":"葱花","amount":"适量"},{"name":"盐","amount":"适量"}]',
 '[{"step":1,"desc":"番茄切块，鸡蛋打散"},{"step":2,"desc":"锅中水烧开，下番茄煮2分钟"},{"step":3,"desc":"淋入蛋液，边淋边搅成蛋花"},{"step":4,"desc":"加盐调味，撒葱花出锅"}]',
 1),
(6, '清炒西兰花', '营养健康的素食菜肴，清脆爽口', 15.00, '素食,健康,快手',
 '[{"name":"西兰花","amount":"300g"},{"name":"蒜末","amount":"适量"},{"name":"盐","amount":"适量"},{"name":"生抽","amount":"少许"}]',
 '[{"step":1,"desc":"西兰花切小朵，入沸水焯烫1分钟，捞出"},{"step":2,"desc":"热锅热油，下蒜末爆香"},{"step":3,"desc":"下西兰花大火翻炒"},{"step":4,"desc":"加盐和少许生抽调味出锅"}]',
 1);
