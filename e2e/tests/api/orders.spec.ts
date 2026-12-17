import { test, expect } from '@playwright/test';

const customerId = '202310812';

test('valid order returns 201 with id, status and total', async ({ request }) => {
  const res = await request.post('/api/orders', {
    data: { customerId, quantity: 2, unitPrice: 30 }
  });
  expect(res.status()).toBe(201);
  const body = await res.json();
  expect(body.id).toBeTruthy();
  expect(body.status).toBe('PAID');
  expect(body.total).toBe(60);
});

test('subtotal above 100 gets 10% discount', async ({ request }) => {
  const res = await request.post('/api/orders', {
    data: { customerId, quantity: 2, unitPrice: 60 }
  });
  expect(res.status()).toBe(201);
  expect((await res.json()).total).toBe(108);
});

test('subtotal of exactly 100 has no discount', async ({ request }) => {
  const res = await request.post('/api/orders', {
    data: { customerId, quantity: 2, unitPrice: 50 }
  });
  expect(res.status()).toBe(201);
  expect((await res.json()).total).toBe(100);
});

test('empty customer id returns 400', async ({ request }) => {
  const res = await request.post('/api/orders', {
    data: { customerId: '', quantity: 1, unitPrice: 10 }
  });
  expect(res.status()).toBe(400);
  expect(await res.text()).toContain('Customer id is required');
});

test('zero quantity returns 400', async ({ request }) => {
  const res = await request.post('/api/orders', {
    data: { customerId, quantity: 0, unitPrice: 10 }
  });
  expect(res.status()).toBe(400);
  expect(await res.text()).toContain('Quantity must be positive');
});

test('unknown order id returns 404', async ({ request }) => {
  const res = await request.get('/api/orders/does-not-exist');
  expect(res.status()).toBe(404);
});

test('created order can be read back', async ({ request }) => {
  const created = await request.post('/api/orders', {
    data: { customerId, quantity: 3, unitPrice: 10 }
  });
  const order = await created.json();

  const res = await request.get(`/api/orders/${order.id}`);
  expect(res.status()).toBe(200);
  expect(await res.json()).toEqual(order);
});