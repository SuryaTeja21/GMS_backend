const mysql = require('mysql2/promise');

const config = {
    host: 'gms-db.cvaqgsw6sobh.eu-north-1.rds.amazonaws.com',
    port: 3306,
    user: 'admin',
    password: 'Manthatech2025',
    database: 'gms_db'
};

async function clearHR() {
    let connection;
    try {
        connection = await mysql.createConnection(config);
        console.log('Connected to database.');

        await connection.query("SET FOREIGN_KEY_CHECKS = 0;");
        console.log('Disabled foreign key checks.');

        const tables = [
            'attendance',
            'leave_requests',
            'payroll',
            'grievances',
            'exit_interviews',
            'performance_reviews',
            'training_participants',
            'training_feedback',
            'employee_exits',
            'final_settlements',
            'employee_master'
        ];

        for (const t of tables) {
            try {
                const [res] = await connection.query(`DELETE FROM ${t}`);
                console.log(`Cleared all records from table ${t} (${res.affectedRows} rows affected).`);
            } catch (err) {
                console.log(`Failed to clear table ${t}: ${err.message}`);
            }
        }

        await connection.query("SET FOREIGN_KEY_CHECKS = 1;");
        console.log('Enabled foreign key checks.');

    } catch (err) {
        console.error('Error:', err.message);
    } finally {
        if (connection) {
            await connection.end();
        }
    }
}

clearHR();
