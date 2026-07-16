import mysql.connector

try:
    conn = mysql.connector.connect(
        host="gms-db.cvaqgsw6sobh.eu-north-1.rds.amazonaws.com",
        user="admin",
        password="Manthatech2025",
        database="gms_db"
    )
    cursor = conn.cursor()

    cursor.execute("SELECT id, employee_id, employee_name, exit_status, created_at FROM employee_exits;")
    rows = cursor.fetchall()
    
    print("\nExits in employee_exits:")
    for row in rows:
        print(row)

except Exception as e:
    print(f"Error: {e}")
finally:
    if 'conn' in locals() and conn.is_connected():
        cursor.close()
        conn.close()
