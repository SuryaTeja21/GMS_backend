import mysql.connector

try:
    conn = mysql.connector.connect(
        host="gms-db.cvaqgsw6sobh.eu-north-1.rds.amazonaws.com",
        user="admin",
        password="Manthatech2025",
        database="gms_db"
    )
    cursor = conn.cursor()
    
    # Create customer_feedback table
    cursor.execute("""
    CREATE TABLE IF NOT EXISTS customer_feedback (
        id BIGINT AUTO_INCREMENT PRIMARY KEY,
        customer_id VARCHAR(50),
        overall_rating INT,
        advisor_rating INT,
        technician_rating INT,
        comments TEXT,
        photos TEXT,
        branch_name VARCHAR(255),
        service_name VARCHAR(255),
        feedback_date DATE,
        created_at DATETIME DEFAULT CURRENT_TIMESTAMP
    )
    """)
    print("Created customer_feedback table.")
    
    conn.commit()
    cursor.close()
    conn.close()
except Exception as e:
    print(e)
