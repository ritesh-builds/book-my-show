// lib/api.ts — Movie Ticket Booking Backend API client with type safety (Default: Java Spring Boot on Port 8080)

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api/v1';

export function getAuthToken(): string | null {
  if (typeof window === 'undefined') return null;
  return localStorage.getItem('bms_jwt_token');
}

function buildAuthHeaders(): Record<string, string> {
  const token = getAuthToken();
  const headers: Record<string, string> = { 'Content-Type': 'application/json' };
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }
  return headers;
}

export async function fetchCities() {
  const res = await fetch(`${API_BASE_URL}/cities`, { cache: 'no-store' });
  if (!res.ok) throw new Error(`Failed to fetch cities: ${res.statusText}`);
  const json = await res.json();
  return json.data;
}

export async function fetchCinemasByCity(cityId: string) {
  const res = await fetch(`${API_BASE_URL}/cities/${cityId}/cinemas`, { cache: 'no-store' });
  if (!res.ok) throw new Error(`Failed to fetch cinemas: ${res.statusText}`);
  const json = await res.json();
  return json.data;
}

export async function fetchShows(trending?: boolean) {
  const url = trending ? `${API_BASE_URL}/shows?trending=true` : `${API_BASE_URL}/shows`;
  const res = await fetch(url, { cache: 'no-store' });
  if (!res.ok) throw new Error(`Failed to fetch shows: ${res.statusText}`);
  const json = await res.json();
  return json.data;
}

export async function fetchTrendingShows() {
  const res = await fetch(`${API_BASE_URL}/shows/trending`, { cache: 'no-store' });
  if (!res.ok) throw new Error(`Failed to fetch trending shows: ${res.statusText}`);
  const json = await res.json();
  return json.data;
}

export async function fetchShowDetails(showId: string) {
  const res = await fetch(`${API_BASE_URL}/shows/${showId}`, { cache: 'no-store' });
  if (!res.ok) throw new Error(`Failed to fetch show details: ${res.statusText}`);
  const json = await res.json();
  return json.data;
}

export async function fetchSeatMap(showId: string) {
  const res = await fetch(`${API_BASE_URL}/shows/${showId}/seats`, {
    cache: 'no-store',
  });
  if (!res.ok) {
    throw new Error(`Failed to fetch seats: ${res.statusText}`);
  }
  const json = await res.json();
  return json.data;
}

export async function lockSeatsApi(showId: string, seatNumbers: string[], _userId?: string) {
  const token = getAuthToken();
  if (!token) {
    return {
      success: false,
      status: 401,
      error: 'Please sign in first (top-right Sign In button) to reserve seats.',
    };
  }

  const res = await fetch(`${API_BASE_URL}/shows/${showId}/lock`, {
    method: 'POST',
    headers: buildAuthHeaders(),
    body: JSON.stringify({ seatNumbers }),
  });

  const json = await res.json().catch(() => ({}));

  if (!res.ok) {
    return {
      success: false,
      status: res.status,
      error:
        res.status === 429
          ? 'Too many requests. Please wait a few seconds and try again.'
          : json.error || 'Failed to reserve seats',
    };
  }

  return {
    success: true,
    status: res.status,
    data: json.data,
  };
}

export async function unlockSeatsApi(showId: string, seatNumbers: string[], _userId?: string) {
  const token = getAuthToken();
  if (!token) {
    return {
      success: false,
      status: 401,
      error: 'Please sign in first to release locked seats.',
    };
  }

  const res = await fetch(`${API_BASE_URL}/shows/${showId}/unlock`, {
    method: 'POST',
    headers: buildAuthHeaders(),
    body: JSON.stringify({ seatNumbers }),
  });

  const json = await res.json().catch(() => ({}));

  if (!res.ok) {
    return {
      success: false,
      status: res.status,
      error:
        res.status === 429
          ? 'Too many requests. Please wait a few seconds and try again.'
          : json.error || 'Failed to release seats',
    };
  }

  return {
    success: true,
    status: res.status,
    data: json.data,
  };
}

export async function fetchPaymentGatewaysApi(): Promise<{ id: string; name: string }[]> {
  const res = await fetch(`${API_BASE_URL}/bookings/gateways`, { cache: 'no-store' });
  if (!res.ok) {
    return [
      { id: 'RAZORPAY', name: 'Razorpay (UPI / Cards / NetBanking)' },
      { id: 'STRIPE', name: 'Stripe (Cards / Wallets)' },
    ];
  }
  const json = await res.json();
  return json.data || [];
}

export async function createPaymentOrderApi(showId: string, seatNumbers: string[], gateway?: string) {
  const token = getAuthToken();
  if (!token) {
    return {
      success: false,
      status: 401,
      error: 'Please sign in first to initiate payment.',
    };
  }

  const res = await fetch(`${API_BASE_URL}/bookings/order`, {
    method: 'POST',
    headers: buildAuthHeaders(),
    body: JSON.stringify({ showId, seatNumbers, gateway }),
  });

  const json = await res.json().catch(() => ({}));
  if (!res.ok) {
    return {
      success: false,
      status: res.status,
      error:
        res.status === 429
          ? 'Too many payment attempts. Please wait a moment and try again.'
          : json.error || 'Failed to create payment order',
    };
  }

  return {
    success: true,
    status: res.status,
    data: json.data,
  };
}

export async function confirmBookingApi(input: {
  showId: string;
  seatNumbers: string[];
  userId?: string;
  paymentId: string;
  orderId: string;
  signature: string;
  gateway?: string;
  paymentMethod?: string;
  customerEmail?: string;
  customerPhone?: string;
}) {
  const token = getAuthToken();
  if (!token) {
    return {
      success: false,
      status: 401,
      error: 'Please sign in first to confirm your booking.',
    };
  }

  const res = await fetch(`${API_BASE_URL}/bookings/confirm`, {
    method: 'POST',
    headers: buildAuthHeaders(),
    body: JSON.stringify(input),
  });

  const json = await res.json().catch(() => ({}));

  if (!res.ok) {
    return {
      success: false,
      status: res.status,
      error:
        res.status === 429
          ? 'Too many requests. Please wait a few seconds and try again.'
          : json.error || 'Failed to confirm booking',
    };
  }

  return {
    success: true,
    status: res.status,
    data: json.data,
  };
}

export async function registerUserApi(input: {
  name: string;
  email: string;
  password: string;
  phone?: string;
}) {
  const res = await fetch(`${API_BASE_URL}/auth/register`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(input),
  });

  const json = await res.json();
  if (!res.ok) {
    throw new Error(json.error || 'Failed to register');
  }
  return json.data;
}

export async function loginUserApi(input: {
  email: string;
  password: string;
}) {
  const res = await fetch(`${API_BASE_URL}/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(input),
  });

  const json = await res.json();
  if (!res.ok) {
    throw new Error(json.error || 'Failed to sign in');
  }
  return json.data;
}

export async function fetchUserProfileApi(token: string) {
  const res = await fetch(`${API_BASE_URL}/auth/me`, {
    headers: {
      Authorization: `Bearer ${token}`,
    },
    cache: 'no-store',
  });

  const json = await res.json();
  if (!res.ok) {
    throw new Error(json.error || 'Failed to fetch user profile');
  }
  return json.data;
}
