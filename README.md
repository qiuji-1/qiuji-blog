# 秋霁的博客

这是第一版，在本机用 Docker Compose 跑起来。部署到 hi.qiuji.life 是下一步，这份代码还没有部署。

`main` 就是这一版。

## 二十分钟怎么读

按这个顺序，不要先钻进配置：

1. **先看页面。** `web/src/pages/` 里每个文件开头写着这一页显示什么。
   - `HomePage.vue` 首页：昵称、短介绍、薄荷雾正面、作品、最近笔记
   - `WorksPage.vue` 作品
   - `NotesPage.vue` 笔记列表
   - `LifePage.vue` 生活列表
   - `AboutPage.vue` 关于
   - `ArticlePage.vue` 笔记和生活共用的文章页
2. **再看接口。** 页面通过 `web/src/api.js` 发请求。对应的方法在两个服务里，每个方法上面有一行注释：谁调用、返回什么。
   - 内容服务 `content-service`：笔记、生活、文章、作品
   - 站点服务 `site-service`：首页、关于、皮肤
3. **最后看查询。** 注释下面就是 SQL。
   - `GET /api/notes`、`GET /api/life` 只查标题、日期、摘要，不查正文
   - `GET /api/articles/{id}` 才查正文
   - 编号没有对应文章时，返回「找不到这篇文章」，文章页在原地显示这句
   - 列表按分类过滤、按发表时间倒序，索引是 `article (category, published_on)`

浏览器只访问 Vue。`/api/notes`、`/api/life`、`/api/articles`、`/api/works` 转到内容服务；`/api/home`、`/api/about`、`/api/skin` 转到站点服务。分开写在 `web/vite.config.js`。

两个服务都有 `GET /actuator/health`。

## 本地运行

需要 Docker，以及能用的 `docker compose`。

```bash
docker compose up --build
```

打开 <http://localhost:5173>。

页面：

- 首页 `/`
- 作品 `/works`
- 笔记 `/notes`
- 生活 `/life`
- 关于 `/about`
- 文章 `/articles/1`（笔记和生活共用这一页）

数据库口令 `local` 只在这套本机容器网络里用。

首页的正面图是 Mint Haze（薄荷雾）这套皮肤的正面。皮肤文件在 `web/public/skins/`。

## 下一步

部署到 hi.qiuji.life。`deploy/nginx.conf.sample` 只是一份示例，现在的 compose 不会用它。
