import mysql.connector

try:
    conn = mysql.connector.connect(
        host="gms-db.cvaqgsw6sobh.eu-north-1.rds.amazonaws.com",
        user="admin",
        password="Manthatech2025",
        database="gms_db"
    )
    cursor = conn.cursor()

    cursor.execute("SHOW TABLES;")
    for row in cursor.fetchall():
        print(row[0])

    cursor.execute("SELECT * FROM users WHERE email='mechanicuser@gms.com';")
    print("\nUsers:")
    for row in cursor.fetchall():
        print(row)

except Exception as e:
    print(f"Error: {e}")
finally:
    if 'conn' in locals() and conn.is_connected():
        cursor.close()
        conn.close()
