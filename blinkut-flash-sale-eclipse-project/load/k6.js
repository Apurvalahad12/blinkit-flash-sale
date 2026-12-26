import http from 'k6/http';
import { check } from 'k6';
import { Rate, Trend } from 'k6/metrics';
export const errorRate = new Rate('http_errors');
export const latency = new Trend('request_latency', true);
export const options = { vus: 100, duration: '30s', thresholds: { http_errors: ['rate<0.05'], http_req_duration: ['p(95)<1000'] } };
const base = __ENV.BASE_URL || 'http://localhost:8080';
const store = __ENV.STORE_ID || 'store-1';
const product = __ENV.PRODUCT_ID || 'p-1';
export default function () {
  const res = http.get(`${base}/api/stores/${store}/products`);
  check(res, { 'catalog responds': r => r.status === 200 });
  errorRate.add(res.status >= 400); latency.add(res.timings.duration);
}
