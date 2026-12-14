package life.qiuji.site;

import java.util.Map;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SiteController {
    private final JdbcTemplate jdbc;

    public SiteController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record HomeCopy(String nickname, String intro) {}

    public record AboutCopy(String intro) {}

    public record SkinView(String name, String title, String imagePath) {}

    // 首页调用，返回昵称和短介绍
    @GetMapping("/api/home")
    public ResponseEntity<?> home() {
        try {
            HomeCopy copy = jdbc.queryForObject(
                    """
                    SELECT nickname, intro
                    FROM page_copy
                    WHERE page_key = 'home'
                    """,
                    (rs, row) -> new HomeCopy(rs.getString("nickname"), rs.getString("intro")));
            return ResponseEntity.ok(copy);
        } catch (EmptyResultDataAccessException ex) {
            return ResponseEntity.status(404).body(Map.of("message", "找不到首页"));
        }
    }

    // 关于页调用，返回完整介绍
    @GetMapping("/api/about")
    public ResponseEntity<?> about() {
        try {
            AboutCopy copy = jdbc.queryForObject(
                    """
                    SELECT intro
                    FROM page_copy
                    WHERE page_key = 'about'
                    """,
                    (rs, row) -> new AboutCopy(rs.getString("intro")));
            return ResponseEntity.ok(copy);
        } catch (EmptyResultDataAccessException ex) {
            return ResponseEntity.status(404).body(Map.of("message", "找不到关于页"));
        }
    }

    // 首页调用，返回皮肤名称和正面图路径
    @GetMapping("/api/skin")
    public ResponseEntity<?> skin() {
        try {
            SkinView skin = jdbc.queryForObject(
                    """
                    SELECT name, title, image_path
                    FROM skin
                    WHERE id = 1
                    """,
                    (rs, row) -> new SkinView(
                            rs.getString("name"),
                            rs.getString("title"),
                            rs.getString("image_path")));
            return ResponseEntity.ok(skin);
        } catch (EmptyResultDataAccessException ex) {
            return ResponseEntity.status(404).body(Map.of("message", "找不到这套皮肤"));
        }
    }
}
