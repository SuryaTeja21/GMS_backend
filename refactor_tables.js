const fs = require('fs');
const path = require('path');

const VALID_TABLES = [
    "add_vehicle", "admin", "allocated_parts", "appointment_services", "appointments", "appraisal_cycles", "appraisals", "approval", "approvals", "attendance", "audit_log", "audit_logs", "book_appointment", "booking_services", "bookings", "branch_booking", "branch_expenses", "branch_master", "branch_metrics_summary", "branch_targets", "categories", "certifications", "communication", "communication_logs", "complaints", "compliance_master", "create_jobcard", "customer_feedback", "customer_preferences", "customers", "dashboard_approval", "dashboard_metric", "dashboard_organization", "dashboard_summary", "delivery_logs", "employee", "employee_exits", "employee_master", "employees", "estimation_items", "estimations", "exit_interviews", "export_logs", "final_settlements", "grievances", "inventory", "inventory_categories", "inventory_items", "inventory_stock", "invoice", "invoices", "items", "job_card_photos", "job_cards", "job_checklist_responses", "job_details", "job_feedback", "job_progress_logs", "job_status", "job_timer_logs", "job_tracking", "jobcards", "jobs", "leave_requests", "live_operation", "login_sessions", "loyalty_transactions", "mechanic_performance", "mechanic_training", "mechanics", "notification", "notifications", "org_notifications", "organization", "organization_master", "organization_revenue", "organization_settings", "organizations", "parts_requests", "payment", "payments", "payroll", "performance_reviews", "profile_details", "progress_photos", "progress_updates", "promotion", "purchase_order_items", "purchase_orders", "qc_checklist", "quality_check_submissions", "register_complaint", "register_customer", "report_email_logs", "reports_metadata", "reviews", "roles", "sales_order_items", "sales_orders", "security_configs", "service_booking", "service_breakdown", "service_estimation", "service_history", "services", "spending_history", "staff", "staff_branch_access", "staff_certifications", "staff_login_sessions", "staff_roles", "staff_trainings", "stock_audits", "stock_batches", "stock_movements", "support_tickets", "system_alert", "system_settings", "technicians", "test_entity", "trainers", "training_feedback", "training_materials", "training_participants", "training_programs", "trainings", "user", "user_branch_access", "user_roles", "users", "vehicles", "vendor_invoices", "vendors"
];

const PREFIXES = ['admin_', 'superadmin_', 'technician_', 'serviceadvisor_', 'inventory_', 'hr_'];

function findBestMatch(originalName) {
    let parts = originalName.split('_');
    
    // Try progressively shorter suffixes
    // e.g. admin_customer_appointments_appointments -> try appointments
    for (let i = 1; i < parts.length; i++) {
        let suffix = parts.slice(i).join('_');
        if (VALID_TABLES.includes(suffix)) return suffix;
        if (VALID_TABLES.includes(suffix + 's')) return suffix + 's';
        if (suffix.endsWith('s') && VALID_TABLES.includes(suffix.slice(0, -1))) return suffix.slice(0, -1);
    }
    
    // If exact match not found, just return the last part, might be pluralized
    let last = parts[parts.length - 1];
    if (VALID_TABLES.includes(last)) return last;
    if (VALID_TABLES.includes(last + 's')) return last + 's';
    
    // Fallback: return the last part
    return last;
}

function processDirectory(dir) {
    const files = fs.readdirSync(dir);
    for (const file of files) {
        const fullPath = path.join(dir, file);
        if (fs.statSync(fullPath).isDirectory()) {
            processDirectory(fullPath);
        } else if (fullPath.endsWith('.java')) {
            let content = fs.readFileSync(fullPath, 'utf8');
            let updated = false;
            
            // Match @Table(name = "some_table")
            content = content.replace(/@Table\s*\(\s*name\s*=\s*"([^"]+)"\s*\)/g, (match, tableName) => {
                if (PREFIXES.some(p => tableName.startsWith(p)) && !VALID_TABLES.includes(tableName)) {
                    let newName = findBestMatch(tableName);
                    console.log(`Mapping ${tableName} -> ${newName} in ${path.basename(fullPath)}`);
                    updated = true;
                    return `@Table(name = "${newName}")`;
                }
                return match;
            });

            if (updated) {
                fs.writeFileSync(fullPath, content, 'utf8');
            }
        }
    }
}

processDirectory(path.join(__dirname, 'src', 'main', 'java'));
console.log('Refactoring complete.');
