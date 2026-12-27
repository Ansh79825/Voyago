import express from "express";
import cors from "cors";
import rateLimit from "express-rate-limit";
import bcrypt from "bcryptjs";
import jwt from "jsonwebtoken";
import dotenv from "dotenv";
import crypto from "crypto";
import { createDatabase } from "./db.js";

dotenv.config();

const PORT = Number(process.env.PORT || 8080);
const JWT_SECRET = process.env.JWT_SECRET || "voyago_dev_secret_change_in_prod";
const DB_PATH = process.env.DB_PATH || "./data/voyago.sqlite";
const GEMINI_API_KEY = process.env.GEMINI_API_KEY || "";
const PLANNING_MODEL = process.env.PLANNING_MODEL || "gemini-4-hydrogen";

const db = await createDatabase(DB_PATH);
const app = express();

app.use(cors({ origin: process.env.ALLOWED_ORIGINS || "*" }));
app.use(express.json({ limit: "2mb" }));
app.use("/api/", rateLimit({ windowMs: 60_000, max: 120, standardHeaders: true }));

function serializeListing(row) {
  return {
    id: row.id,
    category: row.category,
    title: row.title,
    subtitle: row.subtitle,
    city: row.city,
    country: row.country,
    rating: Number(row.rating),
    reviewCount: Number(row.review_count),
    pricePerUnitInr: Number(row.price_inr),
    originalPriceInr: Number(row.original_price_inr),
    unitLabel: row.unit_label,
    emoji: row.emoji,
    gradientStart: row.gradient_start,
    gradientEnd: row.gradient_end,
    amenities: JSON.parse(row.amenities_json || "[]"),
    options: JSON.parse(row.options_json || "[]"),
    freeCancellation: Boolean(row.free_cancellation),
    breakfastIncluded: Boolean(row.breakfast_included),
    isMemberDeal: Boolean(row.is_member_deal)
  };
}

function tierFor(points) {
  if (points >= 5000) return "Platinum";
  if (points >= 2000) return "Gold";
  return "Silver";
}

function authRequired(req, res, next) {
  const header = req.headers.authorization || "";
  const token = header.startsWith("Bearer ") ? header.slice(7) : null;
  if (!token) return res.status(401).json({ error: "Authentication required." });
  try {
    req.user = jwt.verify(token, JWT_SECRET);
    next();
  } catch {
    return res.status(401).json({ error: "Invalid or expired token." });
  }
}

app.get("/api/v1/health", (_req, res) => {
  res.json({
    status: "ok",
    database: "sqlite",
    aiEnabled: Boolean(GEMINI_API_KEY),
    planningModel: PLANNING_MODEL
  });
});

// ---------------- AUTH ----------------
app.post("/api/v1/auth/register", async (req, res) => {
  try {
    const name = String(req.body?.name || "").trim();
    const email = String(req.body?.email || "").trim().toLowerCase();
    const password = String(req.body?.password || "");

    if (!name || !email.includes("@") || password.length < 6) {
      return res.status(400).json({ error: "Provide valid name, email, and 6+ char password." });
    }
    const existing = db.get("SELECT id FROM users WHERE email = ?", [email]);
    if (existing) return res.status(409).json({ error: "Account already exists with this email." });

    const id = crypto.randomUUID();
    const hash = await bcrypt.hash(password, 10);
    db.run(
      "INSERT INTO users (id, name, email, password_hash, points, created_at) VALUES (?, ?, ?, ?, ?, ?)",
      [id, name, email, hash, 1200, Date.now()]
    );
    const token = jwt.sign({ sub: id, name, email }, JWT_SECRET, { expiresIn: "30d" });
    res.status(201).json({ token, user: { id, name, email, points: 1200, tier: tierFor(1200) } });
  } catch (err) {
    console.error("register error:", err);
    res.status(500).json({ error: "Registration failed." });
  }
});

app.post("/api/v1/auth/login", async (req, res) => {
  try {
    const email = String(req.body?.email || "").trim().toLowerCase();
    const password = String(req.body?.password || "");
    const user = db.get("SELECT * FROM users WHERE email = ?", [email]);
    if (!user || !(await bcrypt.compare(password, user.password_hash))) {
      return res.status(401).json({ error: "Invalid email or password." });
    }
    const token = jwt.sign({ sub: user.id, name: user.name, email: user.email }, JWT_SECRET, { expiresIn: "30d" });
    res.json({
      token,
      user: { id: user.id, name: user.name, email: user.email, points: user.points, tier: tierFor(user.points) }
    });
  } catch (err) {
    console.error("login error:", err);
    res.status(500).json({ error: "Sign-in failed." });
  }
});

app.get("/api/v1/auth/me", authRequired, (req, res) => {
  const user = db.get("SELECT id, name, email, points FROM users WHERE id = ?", [req.user.sub]);
  if (!user) return res.status(404).json({ error: "User not found." });
  res.json({ ...user, tier: tierFor(user.points) });
});

// ---------------- LISTINGS & REVIEWS ----------------
app.get("/api/v1/listings", (req, res) => {
  const { category, q, freeCancel, breakfast, memberDeals, sort } = req.query;
  const clauses = [];
  const params = [];

  if (category && category !== "ALL") {
    clauses.push("category = ?");
    params.push(String(category).toUpperCase());
  }
  if (q && String(q).trim()) {
    const like = `%${String(q).trim().toLowerCase()}%`;
    clauses.push("(LOWER(title) LIKE ? OR LOWER(city) LIKE ? OR LOWER(country) LIKE ?)");
    params.push(like, like, like);
  }
  if (freeCancel === "true") clauses.push("free_cancellation = 1");
  if (breakfast === "true") clauses.push("breakfast_included = 1");
  if (memberDeals === "true") clauses.push("is_member_deal = 1");

  const where = clauses.length ? `WHERE ${clauses.join(" AND ")}` : "";
  const order = {
    PRICE_LOW: "ORDER BY price_inr ASC",
    RATING_HIGH: "ORDER BY rating DESC",
    DISCOUNT: "ORDER BY (original_price_inr - price_inr) DESC"
  }[String(sort || "")] || "ORDER BY rating DESC";

  const rows = db.all(`SELECT * FROM listings ${where} ${order}`, params);
  res.json({ listings: rows.map(serializeListing) });
});

app.get("/api/v1/listings/:id", (req, res) => {
  const row = db.get("SELECT * FROM listings WHERE id = ?", [req.params.id]);
  if (!row) return res.status(404).json({ error: "Listing not found." });
  const reviews = db.all(
    "SELECT id, author_name AS authorName, rating, comment, created_at AS createdAt FROM reviews WHERE listing_id = ? ORDER BY created_at DESC",
    [req.params.id]
  );
  res.json({ listing: serializeListing(row), reviews });
});

app.post("/api/v1/listings/:id/reviews", authRequired, (req, res) => {
  const row = db.get("SELECT * FROM listings WHERE id = ?", [req.params.id]);
  if (!row) return res.status(404).json({ error: "Listing not found." });

  const rating = Math.max(1, Math.min(10, Number(req.body?.rating || 9)));
  const comment = String(req.body?.comment || "").trim();
  if (!comment) return res.status(400).json({ error: "Review comment is required." });

  const id = crypto.randomUUID();
  db.run(
    "INSERT INTO reviews (id, listing_id, user_id, author_name, rating, comment, created_at) VALUES (?, ?, ?, ?, ?, ?, ?)",
    [id, row.id, req.user.sub, req.user.name, rating, comment, Date.now()]
  );

  const newCount = Number(row.review_count) + 1;
  const newAvg = Number((((Number(row.rating) * Number(row.review_count)) + rating) / newCount).toFixed(1));
  db.run("UPDATE listings SET rating = ?, review_count = ? WHERE id = ?", [newAvg, newCount, row.id]);

  res.status(201).json({ id, rating: newAvg, reviewCount: newCount });
});

// ---------------- BOOKINGS ----------------
app.get("/api/v1/bookings", authRequired, (req, res) => {
  const rows = db.all(
    "SELECT * FROM bookings WHERE user_id = ? ORDER BY created_at DESC",
    [req.user.sub]
  );
  res.json({
    bookings: rows.map((b) => ({
      pnr: b.pnr,
      listingId: b.listing_id,
      title: b.title,
      city: b.city,
      categoryLabel: b.category_label,
      optionName: b.option_name,
      checkInLabel: b.check_in_label,
      nightsOrUnits: b.nights_or_units,
      guests: b.guests,
      guestName: b.guest_name,
      subtotalInr: b.subtotal_inr,
      discountInr: b.discount_inr,
      taxesInr: b.taxes_inr,
      totalPaidInr: b.total_paid_inr,
      promoApplied: b.promo_applied,
      status: b.status,
      emoji: b.emoji,
      createdAtMillis: b.created_at
    }))
  });
});

app.post("/api/v1/bookings", authRequired, (req, res) => {
  const { listingId, optionId, nightsOrUnits = 1, guests = 2, guestName, checkInLabel, promoCode } = req.body || {};
  const listing = db.get("SELECT * FROM listings WHERE id = ?", [listingId]);
  if (!listing) return res.status(404).json({ error: "Listing not found." });

  const options = JSON.parse(listing.options_json || "[]");
  const option = options.find((o) => o.id === optionId) || options[0] || { name: "Standard", priceDeltaInr: 0 };

  // Server-authoritative pricing & promo verification
  const units = Math.max(1, Math.min(30, Number(nightsOrUnits)));
  const subtotal = (Number(listing.price_inr) + Number(option.priceDeltaInr || 0)) * units;
  const cleanPromo = String(promoCode || "").trim().toUpperCase();
  const appliedPromo = ["VOYAGO15", "WELCOME10"].includes(cleanPromo) ? cleanPromo : null;
  const discount = appliedPromo === "VOYAGO15"
    ? Math.round(subtotal * 0.15)
    : appliedPromo === "WELCOME10"
      ? Math.round(subtotal * 0.10)
      : 0;
  const taxes = Math.round((subtotal - discount) * 0.12);
  const total = subtotal - discount + taxes;
  const pnr = `VYG-${Math.floor(100000 + Math.random() * 899999)}`;

  db.run(
    `INSERT INTO bookings (
      pnr, user_id, listing_id, title, city, category_label, option_name,
      check_in_label, nights_or_units, guests, guest_name,
      subtotal_inr, discount_inr, taxes_inr, total_paid_inr,
      promo_applied, status, emoji, created_at
    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`,
    [
      pnr, req.user.sub, listing.id, listing.title, listing.city, listing.category,
      option.name, String(checkInLabel || "Upcoming"), units, Number(guests),
      String(guestName || req.user.name), subtotal, discount, taxes, total,
      appliedPromo, "UPCOMING", listing.emoji, Date.now()
    ]
  );

  const earnedPts = Math.max(50, Math.round(total / 50));
  db.run("UPDATE users SET points = points + ? WHERE id = ?", [earnedPts, req.user.sub]);
  const updatedUser = db.get("SELECT points FROM users WHERE id = ?", [req.user.sub]);

  res.status(201).json({
    pnr,
    totalPaidInr: total,
    discountInr: discount,
    taxesInr: taxes,
    promoApplied: appliedPromo,
    earnedPoints: earnedPts,
    totalPoints: updatedUser?.points || earnedPts
  });
});

app.patch("/api/v1/bookings/:pnr/cancel", authRequired, (req, res) => {
  const existing = db.get("SELECT * FROM bookings WHERE pnr = ? AND user_id = ?", [req.params.pnr, req.user.sub]);
  if (!existing) return res.status(404).json({ error: "Booking not found." });
  db.run("UPDATE bookings SET status = 'CANCELLED' WHERE pnr = ?", [req.params.pnr]);
  res.json({ pnr: req.params.pnr, status: "CANCELLED" });
});

// ---------------- WISHLIST ----------------
app.get("/api/v1/wishlist", authRequired, (req, res) => {
  const rows = db.all("SELECT listing_id FROM wishlist WHERE user_id = ?", [req.user.sub]);
  res.json({ listingIds: rows.map((r) => r.listing_id) });
});

app.post("/api/v1/wishlist/:listingId", authRequired, (req, res) => {
  db.run(
    "INSERT OR REPLACE INTO wishlist (user_id, listing_id, added_at) VALUES (?, ?, ?)",
    [req.user.sub, req.params.listingId, Date.now()]
  );
  res.status(201).json({ saved: true, listingId: req.params.listingId });
});

app.delete("/api/v1/wishlist/:listingId", authRequired, (req, res) => {
  db.run("DELETE FROM wishlist WHERE user_id = ? AND listing_id = ?", [req.user.sub, req.params.listingId]);
  res.json({ saved: false, listingId: req.params.listingId });
});

// ---------------- AI TRIP PLANNER ----------------
app.post("/api/v1/ai/plan-trip", async (req, res) => {
  const prompt = String(req.body?.prompt || "").trim();
  if (!prompt) return res.status(400).json({ error: "Trip prompt is required." });

  if (GEMINI_API_KEY) {
    try {
      const apiPrompt = `Create a practical 3-day travel itinerary as strict JSON:
{
  "destination": "City name",
  "summary": "1-sentence summary",
  "estimatedBudgetInr": 25000,
  "days": [
    { "dayNumber": 1, "title": "Theme", "activities": ["Activity 1", "Activity 2", "Activity 3"] }
  ]
}
User request: ${prompt}`;
      const upstream = await fetch(
        `https://generativelanguage.googleapis.com/v1beta/models/${PLANNING_MODEL}:generateContent`,
        {
          method: "POST",
          headers: { "Content-Type": "application/json", "x-goog-api-key": GEMINI_API_KEY },
          body: JSON.stringify({
            contents: [{ parts: [{ text: apiPrompt }] }],
            generationConfig: { temperature: 0.5, response_mime_type: "application/json" }
          })
        }
      );
      if (upstream.ok) {
        const data = await upstream.json();
        const text = (data?.candidates?.[0]?.content?.parts || [])
          .filter((p) => !p.thought && p.text).map((p) => p.text).join("").trim();
        const parsed = JSON.parse(text.replace(/^```json?\s*/i, "").replace(/```$/, ""));
        return res.json({ source: PLANNING_MODEL, ...parsed });
      }
    } catch (err) {
      console.error("AI trip planner fallback triggered:", err.message);
    }
  }

  // Deterministic smart fallback when server GEMINI_API_KEY is unset
  const low = prompt.toLowerCase();
  const destination = low.includes("dubai") ? "Dubai"
    : low.includes("bali") ? "Bali"
      : low.includes("manali") ? "Manali"
        : low.includes("udaipur") ? "Udaipur"
          : low.includes("tokyo") ? "Tokyo"
            : "Goa";
  const budgetMap = { Dubai: 58000, Bali: 42000, Manali: 19500, Udaipur: 26000, Tokyo: 82000, Goa: 24000 };
  res.json({
    source: "smart-fallback",
    destination,
    summary: `Curated 3-day ${destination} itinerary balancing top stays, landmarks & dining.`,
    estimatedBudgetInr: budgetMap[destination],
    days: [
      { dayNumber: 1, title: `Arrival & ${destination} Highlights`, activities: ["Hotel check-in & refresh", "Explore iconic neighborhood", "Sunset dinner at top-rated spot"] },
      { dayNumber: 2, title: "Signature Experiences", activities: ["Morning guided tour", "Local cafe & culture walk", "Evening entertainment / cruise"] },
      { dayNumber: 3, title: "Hidden Gems & Departure", activities: ["Relaxed breakfast & spa", "Boutique souvenir market", "Airport transfer & return"] }
    ]
  });
});

app.listen(PORT, () => {
  console.log(`Voyago Full-Stack API listening on http://localhost:${PORT}`);
});
