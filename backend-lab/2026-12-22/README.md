# Day 1 · Can a healthy server be unreachable?

A customer in Delhi gets a timeout opening https://api.example.com/health. The server's local check returns 200. How would you design monitoring to find the failing step?

## Follow one request

Assume a fresh HTTPS connection using HTTP/1.1 over TCP.

```mermaid
sequenceDiagram
    participant C as Client
    participant D as DNS resolver
    participant E as Load balancer
    participant N as Node.js
    C->>D: Resolve api.example.com
    D-->>C: IP address and cache lifetime
    C->>E: TCP handshake on port 443
    C->>E: TLS handshake and certificate validation
    C->>E: GET /health
    E->>N: Forward over internal connection
    N-->>E: 200 JSON
    E-->>C: Encrypted response
```

1. DNS maps a name to an address. On a cache miss the recursive resolver may follow referrals from root to top-level domain to authoritative server. A cached address can survive a deployment.
2. The device sends packets toward its gateway over Wi-Fi or Ethernet. The ISP and other networks forward them hop by hop using destination IP prefixes. Each router chooses its next hop. The return route can differ.
3. TCP establishes an ordered byte stream with SYN, SYN-ACK and ACK. Lost packets can trigger retransmission. TLS then authenticates the hostname via the certificate and protects the HTTP exchange.
4. The load balancer selects a ready instance. Node parses the request, runs the route handler and writes JSON. A busy event loop can delay the handler even with a working TCP connection.

**Latency estimate.** Assume 20 ms DNS, 60 ms round-trip time to the edge, one round trip each for TCP, full TLS 1.3 and the HTTP exchange, and 10 ms for internal forwarding and processing. First byte takes roughly 20 + 3 × 60 + 10 = **210 ms**. With a reused connection it could take 70 ms. These are illustrative figures without loss or queueing.

## Design the checks

| Check | What it tells us | Tradeoff |
| --- | --- | --- |
| Local liveness | Can the process respond? | Cheap, misses public routing failures |
| Internal readiness | Should the balancer send traffic here? | Checking every shared dependency can remove the entire fleet during one outage |
| External HTTPS probe | Can a client reach the expected response through DNS and TLS? | Covers more failures, depends on probe location and network |
| Synthetic read of a known record | Does the application actually work? | Higher coverage, adds database traffic and needs controlled test data |

Run one external check every 30 seconds from three regions with staggered starts. That is 3 × 86,400 / 30 = **8,640 checks per day** per endpoint. Alert on three consecutive failures in two regions for a widespread outage. Keep a separate regional warning so Delhi-only failures stay visible. Three failed checks take about 60–90 seconds to detect plus the final timeout. Shorter intervals improve detection at higher cost.

## Debug the Delhi timeout

Compare DNS answers across regions first. If resolution succeeds but TCP times out, inspect routing and listener availability. If TLS fails, check hostname and certificate validity. For an HTTP 502, inspect upstream connection errors at the balancer. For a slow 200, compare edge timing with application traces, event-loop delay and dependency timings. Record DNS, connect, TLS and first-byte durations separately. A missing application log alone cannot prove the request never arrived.

## Coding exercise

Implement a liveness route and a client that stops waiting even when the server returns headers and stalls halfway through JSON.

- [Server solution](server.mjs) handles GET, HEAD, 404 and 405. It binds to loopback for practice.
- [Probe and tests](probe.test.mjs) use a deadline covering both fetch and body consumption. A status-only check would miss a stalled body.

Run from this directory with Node.js 24. No packages are required.

```sh
node --test probe.test.mjs
node server.mjs
# In another terminal
curl -i http://127.0.0.1:3000/health
```

The local demo exercises HTTP over loopback. It skips public DNS, the ISP, TLS and the load balancer. That is exactly why a passing local check cannot settle the customer's report.

**Interview follow-up.** Should a database outage restart all Node processes? Usually no. Keep liveness independent, expose dependency health separately and decide which requests can still be served in degraded mode.

**Next question.** How can DNS caching keep sending clients to an old server after failover?
