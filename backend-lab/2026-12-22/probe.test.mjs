// Day 1 • Build a health probe with a deadline and test it on a real socket.
// Run with node --test probe.test.mjs
import test from 'node:test';
import assert from 'node:assert/strict';
import { once } from 'node:events';
import { createServer } from 'node:http';
import { createApi } from './server.mjs';

async function probe(base, timeoutMs = 1500) {
  const signal = AbortSignal.timeout(timeoutMs);
  const response = await fetch(base + '/health', { signal, redirect: 'error' });
  if (response.status !== 200) {
    await response.body?.cancel();
    throw new Error('HTTP ' + response.status);
  }
  // Keep the deadline active while reading the body too.
  const body = await response.json();
  return body?.status === 'ok';
}

async function listen(t, server) {
  server.listen(0, '127.0.0.1');
  await once(server, 'listening');
  t.after(() => {
    server.close();
    server.closeAllConnections();
  });
  return 'http://127.0.0.1:' + server.address().port;
}

test('the probe accepts a healthy server', async t => {
  assert.equal(await probe(await listen(t, createApi())), true);
});

test('query strings, HEAD and route errors obey the API contract', async t => {
  const base = await listen(t, createApi());
  const response = await fetch(base + '/health?source=monitor');
  assert.equal(response.headers.get('cache-control'), 'no-store');
  assert.deepEqual(await response.json(), { status: 'ok' });
  const head = await fetch(base + '/health', { method: 'HEAD' });
  assert.equal(head.status, 200);
  assert.equal(await head.text(), '');
  const post = await fetch(base + '/health', { method: 'POST' });
  assert.equal(post.status, 405);
  assert.equal(post.headers.get('allow'), 'GET, HEAD');
  await post.text();
  const missing = await fetch(base + '/healthcheck');
  assert.equal(missing.status, 404);
  await missing.text();
});

test('a 503 is visible to the monitor', async t => {
  const base = await listen(t, createServer((req, res) => res.writeHead(503).end()));
  await assert.rejects(probe(base), /HTTP 503/);
});

test('a stalled body cannot tie up the probe indefinitely', async t => {
  const base = await listen(t, createServer((req, res) => res.writeHead(200).write('{')));
  await assert.rejects(probe(base, 100), { name: 'TimeoutError' });
});
