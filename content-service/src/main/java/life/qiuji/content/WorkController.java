package life.qiuji.content;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WorkController {
    private final JdbcTemplate jdbc;

    public WorkController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record Work(long id, String title, String url, String summary) {}

    // 作品页和首页调用，返回作品名、链接和一句说明
    @GetMapping("/api/works")
    public List<Work> works() {
        return jdbc.query(
                """
                SELECT id, title, url, summary
                FROM work
                ORDER BY sort_order, id
                """,
                (rs, row) -> new Work(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getString("url"),
                        rs.getString("summary")));
    }
}
