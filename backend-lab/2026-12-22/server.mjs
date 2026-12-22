// Day 1 • Implement a tiny HTTP API. Run with node server.mjs
import { createServer } from 'node:http';

export function createApi() {
  return createServer((req, res) => {
    const path = req.url.split('?')[0];
    function reply(status, body, headers = {}) {
      res.writeHead(status, {
        'Content-Type': 'application/json; charset=utf-8',
        'Cache-Control': 'no-store',
        ...headers
      });
      res.end(JSON.stringify(body));
    }

    if (path !== '/health') return reply(404, { error: 'Unknown route' });
    if (req.method !== 'GET' && req.method !== 'HEAD') {
      return reply(405, { error: 'Method not allowed' }, { Allow: 'GET, HEAD' });
    }
    // Liveness only. A database outage should not trigger a restart loop.
    reply(200, { status: 'ok' });
  });
}

import { pathToFileURL } from 'node:url';
if (process.argv[1] && import.meta.url === pathToFileURL(process.argv[1]).href) {
  createApi().listen(3000, '127.0.0.1', () => {
    console.log('Try curl -i http://127.0.0.1:3000/health');
  });
}
