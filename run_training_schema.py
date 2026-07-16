import mysql.connector

try:
    conn = mysql.connector.connect(
        host="gms-db.cvaqgsw6sobh.eu-north-1.rds.amazonaws.com",
        user="admin",
        password="Manthatech2025",
        database="gms_db"
    )
    cursor = conn.cursor()

    print("Connected to database.")

    cursor.execute("SET FOREIGN_KEY_CHECKS = 0")

    tables_to_drop = [
        "training_participants",
        "training_feedback",
        "training_materials",
        "trainers",
        "training_programs",
        "trainings",
        "hr_training_programs"
    ]

    for table in tables_to_drop:
        cursor.execute(f"DROP TABLE IF EXISTS `{table}`")
        print(f"Dropped table: {table}")

    cursor.execute("SET FOREIGN_KEY_CHECKS = 1")

    cursor.execute("""
    CREATE TABLE hr_training_programs (
        id BIGINT AUTO_INCREMENT PRIMARY KEY,
        title VARCHAR(255),
        type VARCHAR(100),
        trainer VARCHAR(255),
        start_date DATE,
        end_date DATE,
        cost DOUBLE,
        location VARCHAR(255),
        participants JSON,
        status VARCHAR(50),
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
    )
    """)
    print("Created table: hr_training_programs")

    conn.commit()
    cursor.close()
    conn.close()
    print("Done.")

except Exception as e:
    print(f"Error: {e}")
