import mysql.connector

try:
    conn = mysql.connector.connect(
        host="gms-db.cvaqgsw6sobh.eu-north-1.rds.amazonaws.com",
        user="admin",
        password="Manthatech2025",
        database="gms_db"
    )
    cursor = conn.cursor()
    
    # Create reviews table
    cursor.execute("""
    CREATE TABLE IF NOT EXISTS reviews (
        id BIGINT AUTO_INCREMENT PRIMARY KEY,
        customer_id BIGINT NOT NULL,
        overall_rating INT NOT NULL,
        advisor_rating INT,
        technician_rating INT,
        comments TEXT,
        branch_name VARCHAR(255),
        service_name VARCHAR(255),
        feedback_date DATE,
        created_at DATETIME DEFAULT CURRENT_TIMESTAMP
    )
    """)
    print("Created reviews table.")
    
    # Create support_tickets table
    cursor.execute("""
    CREATE TABLE IF NOT EXISTS support_tickets (
        id BIGINT AUTO_INCREMENT PRIMARY KEY,
        customer_id BIGINT NOT NULL,
        issue_type VARCHAR(255),
        description TEXT,
        status VARCHAR(50),
        ticket_display_id VARCHAR(100),
        date_created DATE,
        created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
        updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
    )
    """)
    print("Created support_tickets table.")
    
    conn.commit()
    cursor.close()
    conn.close()
except Exception as e:
    print(e)
