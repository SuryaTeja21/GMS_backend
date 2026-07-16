const mysql = require('mysql2/promise');

const config = {
    host: 'gms-db.cvaqgsw6sobh.eu-north-1.rds.amazonaws.com',
    port: 3306,
    user: 'admin',
    password: 'Manthatech2025',
    database: 'gms_db'
};

async function inspect() {
    let connection;
    try {
        connection = await mysql.createConnection(config);
        console.log('Connected to database.');

        const tables = [
            'employee_master',
            'attendance',
            'leaves_master',
            'payroll',
            'grievances',
            'exit_interviews',
            'performance_reviews',
            'training_programs'
        ];

        for (const t of tables) {
            try {
                const [[{ count }]] = await connection.query(`SELECT COUNT(*) as count FROM ${t}`);
                console.log(`Table ${t} has ${count} records.`);
            } catch (err) {
                console.log(`Table ${t} check failed: ${err.message}`);
            }
        }

    } catch (err) {
        console.error('Error:', err.message);
    } finally {
        if (connection) {
            await connection.end();
        }
    }
}

inspect();
