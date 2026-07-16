# GMS Project AI Guidelines

This workspace consists of three related projects. Refer to this mapping instead of searching the entire drive:

1. **Frontend Project**: `C:\Users\SAIRAM\OneDrive\Desktop\GMS_react-frontend`
   - Framework: React (Vite)
   - State management: `DashboardContext.jsx` maps backend payloads to frontend objects.
   
2. **Backend Project**: `C:\Users\SAIRAM\OneDrive\Desktop\GMS_backend`
   - Framework: Spring Boot (Java 17/25)
   - DB Access: Spring JdbcTemplate queries are configured under `BranchServiceImpl.java`.

3. **Database Scripts**: `D:\GMS Responsive\db_check`
   - Technology: Node.js scripts using the `mysql2/promise` driver.
   - Database Connection details: Refer to `check_connection.js`. Always disable and re-enable `FOREIGN_KEY_CHECKS` when deleting database records to avoid constraint errors.

## Token Saving Best Practices
- Never execute search operations on `node_modules` or `target` (handled by `.antigravityignore`).
- When writing DB cleanup scripts, use existing scripts in `D:\GMS Responsive\db_check` as templates.
- Make targeted modifications instead of rewriting whole files.
