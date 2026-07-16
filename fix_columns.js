const fs = require('fs');
const path = require('path');

function toSnakeCase(str) {
    return str.replace(/[A-Z]/g, letter => `_${letter.toLowerCase()}`);
}

function processDirectory(dir) {
    const files = fs.readdirSync(dir);
    for (const file of files) {
        const fullPath = path.join(dir, file);
        if (fs.statSync(fullPath).isDirectory()) {
            processDirectory(fullPath);
        } else if (fullPath.endsWith('.java')) {
            let content = fs.readFileSync(fullPath, 'utf8');
            let lines = content.split('\n');
            let updated = false;
            
            for (let i = 0; i < lines.length - 1; i++) {
                let match = lines[i].match(/@Column\s*\([^)]*name\s*=\s*"([^"]+)"[^)]*\)/);
                if (match) {
                    let columnName = match[1];
                    // Look ahead for the field name
                    for (let j = i + 1; j < Math.min(i + 5, lines.length); j++) {
                        let fieldMatch = lines[j].match(/(?:private|protected|public)\s+[\w<>]+\s+(\w+)\s*;/);
                        if (fieldMatch) {
                            let fieldName = fieldMatch[1];
                            if (toSnakeCase(fieldName) === columnName) {
                                // The explicitly provided column name is exactly what Hibernate would generate!
                                // Remove the name parameter to avoid logical name conflicts.
                                console.log(`Removing @Column(name="${columnName}") for field ${fieldName} in ${path.basename(fullPath)}`);
                                
                                // Replace name="xyz" with empty string. If it's the only parameter, remove the whole annotation.
                                let newAnnotation = lines[i].replace(/\s*name\s*=\s*"[^"]+"\s*,?/, '');
                                // cleanup dangling commas or empty parenthesis
                                newAnnotation = newAnnotation.replace(/\(\s*\)/, '');
                                if (newAnnotation.trim() === '@Column') {
                                    lines[i] = ''; // Remove the line if it's just @Column now (since defaults apply anyway)
                                } else {
                                    lines[i] = newAnnotation;
                                }
                                updated = true;
                            }
                            break;
                        }
                    }
                }
            }

            if (updated) {
                fs.writeFileSync(fullPath, lines.join('\n'), 'utf8');
            }
        }
    }
}

processDirectory(path.join(__dirname, 'src', 'main', 'java'));
console.log('Column cleanup complete.');
