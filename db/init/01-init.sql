SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS content CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS site CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 列表按分类过滤、按发表时间倒序，索引建在 (category, published_on)。
USE content;

CREATE TABLE article (
  id BIGINT PRIMARY KEY,
  category VARCHAR(16) NOT NULL,
  title VARCHAR(200) NOT NULL,
  summary VARCHAR(500) NOT NULL,
  body MEDIUMTEXT NOT NULL,
  published_on DATE NOT NULL,
  KEY idx_article_category_published (category, published_on)
);

CREATE TABLE work (
  id BIGINT PRIMARY KEY,
  title VARCHAR(100) NOT NULL,
  url VARCHAR(500) NOT NULL,
  summary VARCHAR(300) NOT NULL,
  sort_order INT NOT NULL
);

INSERT INTO work (id, title, url, summary, sort_order) VALUES
  (1, '爱聊官网', 'https://web.altel.cn', '现在在用的官网。', 1),
  (2, '日程管理', 'https://qiuji.life/login', '登录之后看安排。', 2);

INSERT INTO article (id, category, title, summary, body, published_on) VALUES
  (1, 'note', '两件作品先放上来', '爱聊官网和日程管理，名字和地址都按现在在用的写。',
   '作品页上先放了两件。\n\n一件是爱聊官网，地址是 https://web.altel.cn 。另一件是日程管理，地址是 https://qiuji.life/login ，进去要登录。\n\n还没做完的，先不往上摆。',
   '2026-11-02'),
  (2, 'note', '列表里不放全文', '笔记和生活的列表只留标题、日期和摘要，点开才看正文。',
   '列表页只给三样：标题、日期、摘要。\n\n正文在单独的文章页。按编号去要。编号没有对应的文章时，页面上就写「找不到这篇文章」，停在原地。',
   '2026-11-20'),
  (3, 'life', '录了一段，还没剪', '游戏录像还在硬盘里，先记一笔。',
   '这周录了一小段游戏。还没剪，文件先留着。\n\n偶尔会把这种录像放上来。这一次只是记下来，免得自己过后想不起来录过。',
   '2026-10-19'),
  (4, 'life', '薄荷雾放在首页', '用的是正面，蓝头发，衣服是薄荷绿。',
   '首页旁边那张是皮肤 Mint Haze，我叫它薄荷雾。\n\n放的是正面。头发是蓝的，衣服是薄荷绿。',
   '2026-12-08');

USE site;

CREATE TABLE page_copy (
  page_key VARCHAR(16) PRIMARY KEY,
  nickname VARCHAR(32) NULL,
  intro TEXT NOT NULL
);

CREATE TABLE skin (
  id BIGINT PRIMARY KEY,
  name VARCHAR(64) NOT NULL,
  title VARCHAR(64) NOT NULL,
  image_path VARCHAR(255) NOT NULL
);

INSERT INTO page_copy (page_key, nickname, intro) VALUES
  ('home', '秋霁', '你好，我是秋霁。这里有我的文章、作品，偶尔也有生活记录和游戏视频。'),
  ('about', NULL, '你们好，我是秋霁，欢迎来到我的个人博客网站，在这里你会看到我平时分享的一些文章以及相关作品，日常生活记录有时也会出现在这里，偶尔也会录制一些有趣的游戏视频，期待你的关注！');

INSERT INTO skin (id, name, title, image_path) VALUES
  (1, 'Mint Haze', '薄荷雾', '/skins/mint-haze-front.png');
