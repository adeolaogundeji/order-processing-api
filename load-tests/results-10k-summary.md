# 10K Load Test Results

Test target:

```text
GET http://localhost:8081/api/orders?page=0&size=20
```

Tool:

```text
k6 v2.0.0-rc1
```

Scenario:

```text
50 virtual users
10,000 shared iterations
0 interrupted iterations
```

Recorded result:

```text
Total requests: 10,000
Successful checks: 10,000 / 10,000
Failed checks: 0 / 10,000
HTTP request failure rate: 0.00%
Average response time: 5.71 ms
Median response time: 3.41 ms
90th percentile response time: 7.7 ms
95th percentile response time: 12.19 ms
Max response time: 195.65 ms
Throughput: 465.21 requests/second
Total duration: 21.5 seconds
```

Threshold results:

```text
http_req_failed rate < 1%: PASSED
http_req_duration p(95) < 500 ms: PASSED
```

Resume evidence:

```text
Simulated production-style API traffic with k6 by running 10,000 requests across 50 virtual users, achieving 0% request failures and a 12.19 ms p95 response time.
```
