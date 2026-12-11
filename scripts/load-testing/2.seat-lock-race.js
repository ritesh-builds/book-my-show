import http from 'k6/http';
import { Counter } from 'k6/metrics';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const SHOW_ID = __ENV.SHOW_ID || 's1';
const SEAT = __ENV.SEAT || 'B6';
const VUS = Number(__ENV.VUS || 200);

const lockWinners = new Counter('seat_lock_winners');
const lockConflicts = new Counter('seat_lock_conflicts');
const unexpectedErrors = new Counter('seat_lock_errors');

export const options = {
  scenarios: {
    seat_race_condition: {
      executor: 'per-vu-iterations',
      vus: VUS,
      iterations: 1,
      maxDuration: '15s',
    },
  },
};

export function setup() {
  const loginRes = http.post(
    `${BASE_URL}/api/v1/auth/login`,
    JSON.stringify({
      email: 'customer@movieticketbooking.com',
      password: 'password123',
    }),
    { headers: { 'Content-Type': 'application/json' } }
  );

  const parsed = loginRes.json();
  if (loginRes.status !== 200 || !parsed?.data?.accessToken) {
    throw new Error(`Failed to authenticate k6 race script: ${loginRes.status}`);
  }
  return { token: parsed.data.accessToken };
}

export default function (data) {
  const url = `${BASE_URL}/api/v1/shows/${SHOW_ID}/lock`;
  const userId = `User_${__VU}`;
  const payload = JSON.stringify({
    seatNumbers: [SEAT],
  });

  const params = {
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${data.token}`,
    },
  };

  const res = http.post(url, payload, params);

  if (res.status === 200) {
    lockWinners.add(1);
    console.log(`WINNER: ${userId} locked seat ${SEAT} (200 OK)`);
  } else if (res.status === 409) {
    lockConflicts.add(1);
  } else {
    unexpectedErrors.add(1);
    console.log(`ERROR: ${userId} got unexpected status ${res.status} - ${res.body}`);
  }
}
