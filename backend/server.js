"use strict";

const http = require("http");
const { CustomerAuthService } = require("./authService");

/**
 * Minimal standalone Node.js HTTP server exposing the customer authentication,
 * OTP verification, session/CSRF, password recovery, and order-tracking endpoints.
 *
 * Deploy behind HTTPS in production with:
 * - NODE_ENV=production
 * - OTP_HMAC_SECRET=<strong random secret>
 * - Firestore Admin SDK store adapter
 * - Authorized Iranian SMS provider adapter
 */
function parseCookies(header) {
  const out = {};
  if (!header) return out;
  for (const part of header.split(";")) {
    const idx = part.indexOf("=");
    if (idx <= 0) continue;
    out[part.slice(0, idx).trim()] = decodeURIComponent(part.slice(idx + 1).trim());
  }
  return out;
}

function readJson(req) {
  return new Promise((resolve, reject) => {
    let body = "";
    req.on("data", (chunk) => {
      body += chunk;
      if (body.length > 64 * 1024) {
        reject(new Error("Payload too large"));
        req.destroy();
      }
    });
    req.on("end", () => {
      try {
        resolve(body ? JSON.parse(body) : {});
      } catch {
        reject(new Error("Invalid JSON"));
      }
    });
    req.on("error", reject);
  });
}

function sendJson(res, status, payload, cookies) {
  const headers = { "Content-Type": "application/json; charset=utf-8" };
  if (cookies && cookies.length) headers["Set-Cookie"] = cookies;
  res.writeHead(status, headers);
  res.end(JSON.stringify(payload));
}

function createAppServer(service = new CustomerAuthService()) {
  return http.createServer(async (req, res) => {
    const url = new URL(req.url || "/", "http://localhost");
    const method = (req.method || "GET").toUpperCase();
    const cookies = parseCookies(req.headers.cookie);
    const sessionCtx = service.validateSession(cookies.aw_session);
    const ipKey = req.socket.remoteAddress || "local";

    try {
      if (method === "POST" && url.pathname === "/api/auth/register") {
        const body = await readJson(req);
        const result = await service.register({ ...body, ipKey });
        return sendJson(res, result.status, result);
      }

      if (method === "POST" && url.pathname === "/api/auth/verify-otp") {
        const body = await readJson(req);
        const result = service.verifyMobileOtp(body);
        if (!result.ok) return sendJson(res, result.status, result);
        return sendJson(
          res,
          result.status,
          { ok: true, customer: result.customer, csrfToken: result.csrfToken },
          result.cookies
        );
      }

      if (method === "POST" && url.pathname === "/api/auth/login") {
        const body = await readJson(req);
        const result = service.login({ ...body, ipKey });
        if (!result.ok) return sendJson(res, result.status, result);
        return sendJson(
          res,
          result.status,
          { ok: true, customer: result.customer, csrfToken: result.csrfToken },
          result.cookies
        );
      }

      if (method === "POST" && url.pathname === "/api/auth/forgot-password") {
        const body = await readJson(req);
        const result = await service.requestPasswordReset({ ...body, ipKey });
        return sendJson(res, result.status, result);
      }

      if (method === "POST" && url.pathname === "/api/auth/reset-password") {
        const body = await readJson(req);
        const result = service.resetPassword(body);
        return sendJson(res, result.status, result, result.ok ? service.buildClearCookies() : undefined);
      }

      // Authenticated routes below require valid HttpOnly session + CSRF header on mutations
      if (!sessionCtx) {
        return sendJson(res, 401, { ok: false, error: "UNAUTHORIZED" });
      }
      if (method !== "GET" && !service.verifyCsrf(sessionCtx.session, req.headers["x-csrf-token"])) {
        return sendJson(res, 403, { ok: false, error: "CSRF_INVALID" });
      }

      if (method === "GET" && url.pathname === "/api/auth/me") {
        return sendJson(res, 200, {
          ok: true,
          customer: service._publicCustomer(sessionCtx.customer),
          csrfToken: sessionCtx.session.csrfToken,
        });
      }

      if (method === "POST" && url.pathname === "/api/auth/logout") {
        service.revokeSession(cookies.aw_session);
        return sendJson(res, 200, { ok: true }, service.buildClearCookies());
      }

      if (method === "POST" && url.pathname === "/api/auth/change-password") {
        const body = await readJson(req);
        const result = service.changePassword({ session: sessionCtx.session, ...body });
        return sendJson(res, result.status, result, result.ok ? service.buildClearCookies() : undefined);
      }

      if (method === "POST" && url.pathname === "/api/orders") {
        const body = await readJson(req);
        const result = service.createOrderForAuthenticatedCustomer({
          customer: sessionCtx.customer,
          items: body.items,
          shipping: body.shipping,
        });
        return sendJson(res, result.status, result);
      }

      if (method === "GET" && url.pathname.startsWith("/api/orders/")) {
        const orderId = url.pathname.slice("/api/orders/".length);
        const result = service.getOrderForCustomer({ customer: sessionCtx.customer, orderId });
        return sendJson(res, result.status, result);
      }

      return sendJson(res, 404, { ok: false, error: "NOT_FOUND" });
    } catch (err) {
      const msg = err && err.message ? err.message : "INTERNAL_ERROR";
      const status = msg.startsWith("SMS_PROVIDER_NOT_CONFIGURED") ? 503 : 400;
      return sendJson(res, status, { ok: false, error: msg });
    }
  });
}

if (require.main === module) {
  const port = Number(process.env.PORT || 8080);
  createAppServer().listen(port, () => {
    console.log(`Customer Auth & Order Tracking Backend listening on :${port}`);
  });
}

module.exports = { createAppServer };
