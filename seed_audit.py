import mysql.connector

try:
    conn = mysql.connector.connect(
        host="gms-db.cvaqgsw6sobh.eu-north-1.rds.amazonaws.com",
        user="admin",
        password="Manthatech2025",
        database="gms_db"
    )
    cursor = conn.cursor()
    
    # Check if empty
    cursor.execute("SELECT COUNT(*) FROM audit_logs")
    count = cursor.fetchone()[0]
    
    if count == 0:
        queries = [
            "INSERT INTO audit_logs (action, action_type, resource_type, entity_name, performed_by, result, description, ip_address, device_info, timestamp, created_at) VALUES ('LOGIN', 'LOGIN', 'AUTH', 'AUTH', 'superadmin@manthatech.com', 'Success', 'User login successful', '192.168.1.101', 'Chrome 120.0 / Windows 11', NOW() - INTERVAL 2 HOUR, NOW() - INTERVAL 2 HOUR)",
            "INSERT INTO audit_logs (action, action_type, resource_type, entity_name, performed_by, result, description, ip_address, device_info, timestamp, created_at) VALUES ('LOGOUT', 'LOGOUT', 'AUTH', 'AUTH', 'superadmin@manthatech.com', 'Success', 'Logged out successfully', '192.168.1.101', 'Chrome 120.0 / Windows 11', NOW() - INTERVAL 1 HOUR, NOW() - INTERVAL 1 HOUR)",
            "INSERT INTO audit_logs (action, action_type, resource_type, entity_name, performed_by, result, description, ip_address, device_info, timestamp, created_at) VALUES ('LOGIN', 'LOGIN', 'AUTH', 'AUTH', 'mechanic@manthatech.com', 'Failed', 'User login attempt: Failed - Invalid Password', '10.0.0.55', 'Safari 16.0 / macOS', NOW() - INTERVAL 30 MINUTE, NOW() - INTERVAL 30 MINUTE)",
            "INSERT INTO audit_logs (action, action_type, resource_type, entity_name, performed_by, result, description, ip_address, device_info, timestamp, created_at) VALUES ('LOGIN', 'LOGIN', 'AUTH', 'AUTH', 'mechanic@manthatech.com', 'Success', 'User login successful', '10.0.0.55', 'Safari 16.0 / macOS', NOW() - INTERVAL 25 MINUTE, NOW() - INTERVAL 25 MINUTE)"
        ]
        for q in queries:
            cursor.execute(q)
        conn.commit()
        print("Successfully seeded audit_logs table with 4 records.")
    else:
        print(f"Table already has {count} records. No seeding needed.")
        
    cursor.close()
    conn.close()
except Exception as e:
    print(e)
