import mysql.connector

try:
    conn = mysql.connector.connect(
        host="gms-db.cvaqgsw6sobh.eu-north-1.rds.amazonaws.com",
        user="admin",
        password="Manthatech2025",
        database="gms_db"
    )
    cursor = conn.cursor(dictionary=True)
    
    cursor.execute("SHOW TABLES LIKE 'customer_feedback'")
    tables = cursor.fetchall()
    print("customer_feedback exists?", len(tables) > 0)
    
    if len(tables) > 0:
        cursor.execute("SELECT * FROM customer_feedback LIMIT 5")
        for row in cursor.fetchall():
            print(row)
            
    cursor.close()
    conn.close()
except Exception as e:
    print(e)
