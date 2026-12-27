import initSqlJs from "sql.js";
import fs from "fs";
import path from "path";

const SEED_LISTINGS = [
  {
    id: "stay_goa_1", category: "STAYS", title: "Azure Sands Beach Resort",
    subtitle: "Private cove · Infinity pool · Baga", city: "Goa", country: "India",
    rating: 9.4, review_count: 1482, price_inr: 7499, original_price_inr: 9999,
    unit_label: "night", emoji: "🏖️", gradient_start: "#0284c7", gradient_end: "#1e3a8a",
    amenities: ["Free Wi-Fi", "Infinity Pool", "Beach Access", "Spa", "Airport Shuttle", "Gym"],
    free_cancellation: 1, breakfast_included: 1, is_member_deal: 1,
    options: [
      { id: "r1", name: "Deluxe Sea View King", perks: "Free breakfast · Pay at property", priceDeltaInr: 0 },
      { id: "r2", name: "Plunge Pool Villa", perks: "Private deck · Butler service", priceDeltaInr: 4500 },
      { id: "r3", name: "Family Lagoon Suite", perks: "2 Queen beds · Kids stay free", priceDeltaInr: 2800 }
    ]
  },
  {
    id: "stay_udaipur_1", category: "STAYS", title: "Saffron Haveli Lake Palace",
    subtitle: "Lake Pichola views · Rooftop dining", city: "Udaipur", country: "India",
    rating: 9.6, review_count: 934, price_inr: 10800, original_price_inr: 13500,
    unit_label: "night", emoji: "🏰", gradient_start: "#d97706", gradient_end: "#7c2d12",
    amenities: ["Boat Transfer", "Rooftop Pool", "Free Wi-Fi", "Fine Dining", "Heritage Tour"],
    free_cancellation: 1, breakfast_included: 1, is_member_deal: 1,
    options: [
      { id: "r1", name: "Courtyard Heritage Room", perks: "Traditional jharokha balcony", priceDeltaInr: 0 },
      { id: "r2", name: "Lakefront Maharaja Suite", perks: "Sunset terrace + dinner", priceDeltaInr: 6200 }
    ]
  },
  {
    id: "stay_manali_1", category: "STAYS", title: "Cedar Ridge Alpine Chalet",
    subtitle: "Snow peak balcony · Fireplace lounge", city: "Manali", country: "India",
    rating: 9.1, review_count: 612, price_inr: 5200, original_price_inr: 6800,
    unit_label: "night", emoji: "🏔️", gradient_start: "#0ea5e9", gradient_end: "#0f172a",
    amenities: ["Heated Rooms", "Bonfire", "Free Parking", "Cafe", "Free Wi-Fi"],
    free_cancellation: 1, breakfast_included: 0, is_member_deal: 0,
    options: [
      { id: "r1", name: "Pine Attic Room", perks: "Mountain facing window", priceDeltaInr: 0 },
      { id: "r2", name: "Panoramic Glass Cabin", perks: "Breakfast + bonfire included", priceDeltaInr: 2400 }
    ]
  },
  {
    id: "stay_dubai_1", category: "STAYS", title: "Mirage Skyline Tower Suites",
    subtitle: "Downtown · Rooftop sky lounge", city: "Dubai", country: "UAE",
    rating: 9.3, review_count: 2145, price_inr: 14900, original_price_inr: 18500,
    unit_label: "night", emoji: "🌆", gradient_start: "#6d28d9", gradient_end: "#172554",
    amenities: ["Sky Pool", "Metro Nearby", "Free Wi-Fi", "Valet", "Fitness Center"],
    free_cancellation: 0, breakfast_included: 1, is_member_deal: 1,
    options: [
      { id: "r1", name: "City View Studio", perks: "High floor king bed", priceDeltaInr: 0 },
      { id: "r2", name: "Skyline Executive Suite", perks: "Lounge access + breakfast", priceDeltaInr: 5500 }
    ]
  },
  {
    id: "stay_bali_1", category: "STAYS", title: "Verdant Canopy Jungle Villa",
    subtitle: "Ubud rice terraces · Private pool", city: "Bali", country: "Indonesia",
    rating: 9.5, review_count: 870, price_inr: 8900, original_price_inr: 11900,
    unit_label: "night", emoji: "🌴", gradient_start: "#059669", gradient_end: "#064e3b",
    amenities: ["Private Pool", "Floating Breakfast", "Yoga Deck", "Free Wi-Fi", "Scooter Rental"],
    free_cancellation: 1, breakfast_included: 1, is_member_deal: 1,
    options: [
      { id: "r1", name: "One-Bedroom Pool Villa", perks: "Floating breakfast included", priceDeltaInr: 0 },
      { id: "r2", name: "Cliffside Sanctuary Villa", perks: "Spa credit included", priceDeltaInr: 4200 }
    ]
  },
  {
    id: "stay_tokyo_1", category: "STAYS", title: "Kuro Lantern Boutique Hotel",
    subtitle: "Shinjuku · 3 min walk to station", city: "Tokyo", country: "Japan",
    rating: 9.2, review_count: 1320, price_inr: 11200, original_price_inr: 13200,
    unit_label: "night", emoji: "🗼", gradient_start: "#be185d", gradient_end: "#1e1b4b",
    amenities: ["Onsen Bath", "High-Speed Wi-Fi", "Luggage Storage", "Ramen Bar"],
    free_cancellation: 1, breakfast_included: 0, is_member_deal: 0,
    options: [
      { id: "r1", name: "Minimalist Queen", perks: "Smart room controls", priceDeltaInr: 0 },
      { id: "r2", name: "Corner Tokyo View", perks: "City panorama + breakfast", priceDeltaInr: 3100 }
    ]
  },
  {
    id: "flt_del_goi", category: "FLIGHTS", title: "DEL → GOI · Non-stop Express",
    subtitle: "SkyJet 6E-402 · 2h 35m · 15 kg bag", city: "Goa", country: "India",
    rating: 8.9, review_count: 4120, price_inr: 6850, original_price_inr: 8900,
    unit_label: "roundtrip", emoji: "✈️", gradient_start: "#2563eb", gradient_end: "#0f172a",
    amenities: ["15 kg Check-in", "7 kg Cabin", "Free Web Check-in", "USB Charging"],
    free_cancellation: 1, breakfast_included: 0, is_member_deal: 1,
    options: [
      { id: "f1", name: "Saver Economy", perks: "15 kg check-in · Standard seat", priceDeltaInr: 0 },
      { id: "f2", name: "Flex Plus", perks: "Free date change + meal", priceDeltaInr: 1900 },
      { id: "f3", name: "Prime Cabin", perks: "Priority boarding + extra legroom", priceDeltaInr: 4800 }
    ]
  },
  {
    id: "flt_bom_dxb", category: "FLIGHTS", title: "BOM → DXB · Direct International",
    subtitle: "AeroLux 812 · 3h 15m · Meal included", city: "Dubai", country: "UAE",
    rating: 9.3, review_count: 2905, price_inr: 18400, original_price_inr: 22900,
    unit_label: "roundtrip", emoji: "🛫", gradient_start: "#4f46e5", gradient_end: "#1e1b4b",
    amenities: ["30 kg Check-in", "Hot Meal", "In-flight Entertainment", "Extra Legroom"],
    free_cancellation: 1, breakfast_included: 1, is_member_deal: 1,
    options: [
      { id: "f1", name: "Economy Classic", perks: "30 kg check-in + meal", priceDeltaInr: 0 },
      { id: "f2", name: "Business Lie-Flat", perks: "Lounge access + chauffeur", priceDeltaInr: 29000 }
    ]
  },
  {
    id: "car_goa_suv", category: "CARS", title: "Compact Coastal SUV (Automatic)",
    subtitle: "Unlimited km · Airport pickup · Full AC", city: "Goa", country: "India",
    rating: 9.0, review_count: 540, price_inr: 2600, original_price_inr: 3200,
    unit_label: "day", emoji: "🚗", gradient_start: "#0f766e", gradient_end: "#111827",
    amenities: ["Automatic", "Apple CarPlay", "Zero Deposit Option", "Full Insurance"],
    free_cancellation: 1, breakfast_included: 0, is_member_deal: 0,
    options: [
      { id: "c1", name: "Standard Cover", perks: "Basic collision waiver", priceDeltaInr: 0 },
      { id: "c2", name: "Zero-Excess Protection", perks: "Full roadside & glass cover", priceDeltaInr: 650 }
    ]
  },
  {
    id: "pkg_bali_5d", category: "PACKAGES", title: "Bali Flight + Villa Bundle (5 Days)",
    subtitle: "Save 24% · Flights + Ubud villa + transfers", city: "Bali", country: "Indonesia",
    rating: 9.5, review_count: 418, price_inr: 38999, original_price_inr: 51500,
    unit_label: "package", emoji: "🧳", gradient_start: "#7c3aed", gradient_end: "#0d9488",
    amenities: ["Roundtrip Flights", "4-Night Villa", "Airport Transfers", "Daily Breakfast"],
    free_cancellation: 1, breakfast_included: 1, is_member_deal: 1,
    options: [
      { id: "p1", name: "Classic Bundle", perks: "Flights + 4★ villa", priceDeltaInr: 0 },
      { id: "p2", name: "Luxury Escape", perks: "Private pool + sunset tour", priceDeltaInr: 11500 }
    ]
  },
  {
    id: "act_dubai_desert", category: "THINGS_TO_DO", title: "Golden Dunes Safari & BBQ Dinner",
    subtitle: "Dune bashing · Sunset camel ride · Live show", city: "Dubai", country: "UAE",
    rating: 9.4, review_count: 3190, price_inr: 3499, original_price_inr: 4500,
    unit_label: "person", emoji: "🐪", gradient_start: "#ea580c", gradient_end: "#451a03",
    amenities: ["Hotel Pickup", "Buffet Dinner", "Sandboarding", "Mobile Voucher"],
    free_cancellation: 1, breakfast_included: 0, is_member_deal: 1,
    options: [
      { id: "a1", name: "Shared 4x4 Tour", perks: "Includes dinner & show", priceDeltaInr: 0 },
      { id: "a2", name: "Private VIP Camp", perks: "Private Land Cruiser + seating", priceDeltaInr: 3200 }
    ]
  }
];

export async function createDatabase(dbPath) {
  const SQL = await initSqlJs();
  const resolved = path.resolve(dbPath);
  fs.mkdirSync(path.dirname(resolved), { recursive: true });

  const db = fs.existsSync(resolved)
    ? new SQL.Database(fs.readFileSync(resolved))
    : new SQL.Database();

  const persist = () => {
    const data = db.export();
    fs.writeFileSync(resolved, Buffer.from(data));
  };

  db.run(`
    CREATE TABLE IF NOT EXISTS users (
      id TEXT PRIMARY KEY,
      name TEXT NOT NULL,
      email TEXT UNIQUE NOT NULL,
      password_hash TEXT NOT NULL,
      points INTEGER DEFAULT 1200,
      created_at INTEGER NOT NULL
    );

    CREATE TABLE IF NOT EXISTS listings (
      id TEXT PRIMARY KEY,
      category TEXT NOT NULL,
      title TEXT NOT NULL,
      subtitle TEXT NOT NULL,
      city TEXT NOT NULL,
      country TEXT NOT NULL,
      rating REAL NOT NULL,
      review_count INTEGER NOT NULL,
      price_inr INTEGER NOT NULL,
      original_price_inr INTEGER NOT NULL,
      unit_label TEXT NOT NULL,
      emoji TEXT NOT NULL,
      gradient_start TEXT NOT NULL,
      gradient_end TEXT NOT NULL,
      amenities_json TEXT NOT NULL,
      options_json TEXT NOT NULL,
      free_cancellation INTEGER NOT NULL,
      breakfast_included INTEGER NOT NULL,
      is_member_deal INTEGER NOT NULL
    );

    CREATE TABLE IF NOT EXISTS bookings (
      pnr TEXT PRIMARY KEY,
      user_id TEXT NOT NULL,
      listing_id TEXT NOT NULL,
      title TEXT NOT NULL,
      city TEXT NOT NULL,
      category_label TEXT NOT NULL,
      option_name TEXT NOT NULL,
      check_in_label TEXT NOT NULL,
      nights_or_units INTEGER NOT NULL,
      guests INTEGER NOT NULL,
      guest_name TEXT NOT NULL,
      subtotal_inr INTEGER NOT NULL,
      discount_inr INTEGER NOT NULL,
      taxes_inr INTEGER NOT NULL,
      total_paid_inr INTEGER NOT NULL,
      promo_applied TEXT,
      status TEXT NOT NULL,
      emoji TEXT NOT NULL,
      created_at INTEGER NOT NULL
    );

    CREATE TABLE IF NOT EXISTS wishlist (
      user_id TEXT NOT NULL,
      listing_id TEXT NOT NULL,
      added_at INTEGER NOT NULL,
      PRIMARY KEY (user_id, listing_id)
    );

    CREATE TABLE IF NOT EXISTS reviews (
      id TEXT PRIMARY KEY,
      listing_id TEXT NOT NULL,
      user_id TEXT NOT NULL,
      author_name TEXT NOT NULL,
      rating REAL NOT NULL,
      comment TEXT NOT NULL,
      created_at INTEGER NOT NULL
    );
  `);

  const countStmt = db.prepare("SELECT COUNT(*) AS cnt FROM listings");
  countStmt.step();
  const existing = countStmt.getAsObject().cnt;
  countStmt.free();

  if (existing === 0) {
    const insert = db.prepare(`
      INSERT INTO listings (
        id, category, title, subtitle, city, country, rating, review_count,
        price_inr, original_price_inr, unit_label, emoji, gradient_start, gradient_end,
        amenities_json, options_json, free_cancellation, breakfast_included, is_member_deal
      ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
    `);
    SEED_LISTINGS.forEach((l) => {
      insert.run([
        l.id, l.category, l.title, l.subtitle, l.city, l.country,
        l.rating, l.review_count, l.price_inr, l.original_price_inr,
        l.unit_label, l.emoji, l.gradient_start, l.gradient_end,
        JSON.stringify(l.amenities), JSON.stringify(l.options),
        l.free_cancellation, l.breakfast_included, l.is_member_deal
      ]);
    });
    insert.free();
  }

  persist();

  function all(sql, params = []) {
    const stmt = db.prepare(sql);
    stmt.bind(params);
    const rows = [];
    while (stmt.step()) rows.push(stmt.getAsObject());
    stmt.free();
    return rows;
  }

  function get(sql, params = []) {
    return all(sql, params)[0] || null;
  }

  function run(sql, params = []) {
    db.run(sql, params);
    persist();
  }

  return { all, get, run };
}
