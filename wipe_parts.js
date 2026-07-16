const http = require('http');

http.get('http://localhost:8081/api/parts-requests', (res) => {
  let data = '';
  res.on('data', chunk => data += chunk);
  res.on('end', () => {
    const items = JSON.parse(data);
    items.forEach(item => {
      // 1. Set to Pending
      const req1 = http.request(`http://localhost:8081/api/parts-requests/${item.id}/status`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' }
      }, (res1) => {
        // 2. Delete
        const req2 = http.request(`http://localhost:8081/api/parts-requests/${item.id}`, { method: 'DELETE' });
        req2.end();
      });
      req1.write(JSON.stringify({ status: 'Pending' }));
      req1.end();
    });
  });
});
