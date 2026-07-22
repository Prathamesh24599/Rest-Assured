import http from "k6/http";
import { check, sleep } from "k6";

export const options = {
  vus: 5,
  duration: "1m",
  thresholds: {
    http_req_failed: ["rate<0.05"],
    http_req_duration: ["p(95)<1500"]
  }
};

const BASE_URI = __ENV.API_BASE_URI || "https://restful-booker.herokuapp.com";

export default function () {
  const pingResponse = http.get(`${BASE_URI}/ping`);

  check(pingResponse, {
    "ping status is 201": response => response.status === 201,
    "ping duration below 1500ms": response => response.timings.duration < 1500
  });

  const bookingResponse = http.get(`${BASE_URI}/booking`);

  check(bookingResponse, {
    "booking list status is 200": response => response.status === 200,
    "booking list duration below 1500ms": response => response.timings.duration < 1500
  });

  sleep(1);
}
