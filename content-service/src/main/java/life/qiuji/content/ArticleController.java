package life.qiuji.content;

import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ArticleController {
    private final JdbcTemplate jdbc;

    public ArticleController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record ListItem(long id, String title, String publishedOn, String summary) {}

    public record Article(long id, String category, String title, String publishedOn, String body) {}

    // 笔记列表页和首页调用，只返回标题、日期、摘要
    @GetMapping("/api/notes")
    public List<ListItem> notes() {
        return list("note");
    }

    // 生活列表页调用，只返回标题、日期、摘要
    @GetMapping("/api/life")
    public List<ListItem> life() {
        return list("life");
    }

    // 文章页调用，按 id 返回正文；没有这条就返回明确错误
    @GetMapping("/api/articles/{id}")
    public ResponseEntity<?> article(@PathVariable long id) {
        List<Article> found = jdbc.query(
                """
                SELECT id, category, title,
                       DATE_FORMAT(published_on, '%Y-%m-%d') AS published_on,
                       body
                FROM article
                WHERE id = ?
                """,
                (rs, row) -> new Article(
                        rs.getLong("id"),
                        rs.getString("category"),
                        rs.getString("title"),
                        rs.getString("published_on"),
                        rs.getString("body")),
                id);
        if (found.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("message", "找不到这篇文章"));
        }
        return ResponseEntity.ok(found.get(0));
    }

    private List<ListItem> list(String category) {
        return jdbc.query(
                """
                SELECT id, title,
                       DATE_FORMAT(published_on, '%Y-%m-%d') AS published_on,
                       summary
                FROM article
                WHERE category = ?
                ORDER BY published_on DESC, id DESC
                """,
                (rs, row) -> new ListItem(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getString("published_on"),
                        rs.getString("summary")),
                category);
    }
}
