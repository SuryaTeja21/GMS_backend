//package com.gms.backend.common;
//
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//@RestController
//public class TestController {
//
//    @GetMapping("/test")
//    public String testApi() {
//        return "Backend is working successfully 🚀";
//    }
//}
package com.gms.backend.common;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/db")
@SuppressWarnings("all")
public class TestController {

    @Autowired
    private TestRepository repo;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/drop-columns")
    public String dropColumns() {
        StringBuilder sb = new StringBuilder();
        try {
            jdbcTemplate.execute("ALTER TABLE organization_master DROP COLUMN city");
            sb.append("city: DROPPED; ");
        } catch (Exception e) {
            sb.append("city: " + e.getMessage() + "; ");
        }
        try {
            jdbcTemplate.execute("ALTER TABLE organization_master DROP COLUMN state");
            sb.append("state: DROPPED; ");
        } catch (Exception e) {
            sb.append("state: " + e.getMessage() + "; ");
        }
        try {
            jdbcTemplate.execute("ALTER TABLE organization_master DROP COLUMN country");
            sb.append("country: DROPPED; ");
        } catch (Exception e) {
            sb.append("country: " + e.getMessage() + "; ");
        }
        return sb.toString();
    }

    @PostMapping("/save")
    public TestEntity save() {
        TestEntity t = new TestEntity();
        t.setId(1L);
        t.setName("Dinesh");
        return repo.save(t);
    }

    @GetMapping("/all")
    public List<TestEntity> getAll() {
        return repo.findAll();
    }

    @GetMapping("/orgs")
    public List<Map<String, Object>> getOrgsFromDb() {
        return jdbcTemplate.queryForList("SELECT * FROM organization_master");
    }

    @GetMapping("/url")
    public String getDbUrl() {
        try {
            return jdbcTemplate.getDataSource().getConnection().getMetaData().getURL();
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    @GetMapping("/conn-info")
    public Map<String, Object> getConnectionInfo() {
        Map<String, Object> info = new HashMap<>();
        try {
            java.sql.Connection conn = jdbcTemplate.getDataSource().getConnection();
            try { info.put("url", conn.getMetaData().getURL()); } catch (Exception e) { info.put("url_err", e.getMessage()); }
            try { info.put("user", conn.getMetaData().getUserName()); } catch (Exception e) { info.put("user_err", e.getMessage()); }
            try { info.put("catalog", conn.getCatalog()); } catch (Exception e) { info.put("catalog_err", e.getMessage()); }
            conn.close();
        } catch (Exception e) {
            info.put("error", e.getMessage());
        }
        return info;
    }

    @GetMapping("/cleanup")
    public String cleanupDeletes() {
        int branches = jdbcTemplate.update("DELETE FROM branch_master WHERE organization_id IN (SELECT organization_id FROM organization_master WHERE status = 'DELETED')");
        int employees = jdbcTemplate.update("DELETE FROM employee_master WHERE organization_id IN (SELECT organization_id FROM organization_master WHERE status = 'DELETED')");
        int revenues = jdbcTemplate.update("DELETE FROM organization_revenue WHERE organization_id IN (SELECT organization_id FROM organization_master WHERE status = 'DELETED')");
        int compliance = jdbcTemplate.update("DELETE FROM compliance_master WHERE organization_id IN (SELECT organization_id FROM organization_master WHERE status = 'DELETED')");
        int settings = jdbcTemplate.update("DELETE FROM organization_settings WHERE organization_id IN (SELECT organization_id FROM organization_master WHERE status = 'DELETED')");
        int orgs = jdbcTemplate.update("DELETE FROM organization_master WHERE status = 'DELETED'");
        return String.format("Cleaned up: %d orgs, %d branches, %d employees, %d revenues, %d compliance, %d settings", orgs, branches, employees, revenues, compliance, settings);
    }
}