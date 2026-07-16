import mysql.connector

try:
    conn = mysql.connector.connect(
        host="gms-db.cvaqgsw6sobh.eu-north-1.rds.amazonaws.com",
        user="admin",
        password="Manthatech2025",
        database="gms_db"
    )
    cursor = conn.cursor()

    cursor.execute("DESCRIBE employee_master;")
    rows = cursor.fetchall()
    
    print("Columns:")
    for row in rows:
        print(row[0])

    cursor.execute("SELECT email, password, role FROM employee_master LIMIT 5;")
    rows = cursor.fetchall()
    
    print("\nEmployees:")
    for row in rows:
        print(row)

except Exception as e:
    print(f"Error: {e}")
finally:
    if 'conn' in locals() and conn.is_connected():
        cursor.close()
        conn.close()
