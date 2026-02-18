#!/usr/bin/env python3
"""
generate_migration.py

Downloads up to 200 products from DummyJSON and generates two Flyway SQL migrations:

  V13__seed_products.sql          – full INSERT of categories + products (basic fields)
  V15__seed_products_enriched.sql – UPDATE statements adding brand, sku, weight,
                                    dimensions, warranty/shipping/return policy,
                                    rating, reviews, barcode (keyed by slug)

Usage:
    python3 generate_migration.py
"""

import json
import os
import re
import sys
import urllib.request

# ── Configuration ──────────────────────────────────────────────────────────────

SOURCE_URL   = "https://dummyjson.com/products?limit=200"
OUTPUT_V13   = "backend/src/main/resources/db/migration/V13__seed_products.sql"
OUTPUT_V15   = "backend/src/main/resources/db/migration/V15__seed_products_enriched.sql"
OUTPUT_V17   = "backend/src/main/resources/db/migration/V17__seed_product_images.sql"

# Old V13 that must be removed to avoid Flyway duplicate-version error
OLD_V13      = "backend/src/main/resources/db/migration/V13__seed_real_products.sql"

BATCH_SIZE   = 20   # products per INSERT statement


# ── Helpers ────────────────────────────────────────────────────────────────────

def slugify(text: str, existing: set) -> str:
    """Return a unique URL-friendly slug derived from text."""
    slug = text.lower()
    slug = re.sub(r"[^\w\s-]", "", slug)
    slug = re.sub(r"[\s_]+", "-", slug)
    slug = re.sub(r"-{2,}", "-", slug)
    slug = slug.strip("-")[:120]
    base, n = slug, 2
    while slug in existing:
        slug = f"{base}-{n}"
        n += 1
    existing.add(slug)
    return slug


def sql_str(value) -> str:
    """Escape a value for use inside a SQL single-quoted string literal."""
    if value is None:
        return ""
    return str(value).replace("'", "''")


def sql_nullable(value) -> str:
    """Return NULL or an escaped SQL string literal."""
    if value is None:
        return "NULL"
    return f"'{sql_str(value)}'"


def cat_uuid(index: int) -> str:
    """Return a deterministic, human-readable UUID for a category."""
    return f"c0000000-0000-0000-0000-{index:012d}"


# ── Main ───────────────────────────────────────────────────────────────────────

def main():
    # 1. Fetch ─────────────────────────────────────────────────────────────────
    print(f"[1/5] Fetching products from DummyJSON ...")
    try:
        req = urllib.request.Request(
            SOURCE_URL,
            headers={"User-Agent": "Mozilla/5.0 (generate-migration/1.0)"},
        )
        with urllib.request.urlopen(req, timeout=30) as resp:
            payload = json.loads(resp.read().decode())
    except Exception as exc:
        print(f"  ERROR: {exc}")
        sys.exit(1)

    products = payload.get("products", [])
    print(f"  → {len(products)} products received.")

    if not products:
        print("  ERROR: No products in response.")
        sys.exit(1)

    # 2. Extract categories (preserve first-seen order) ────────────────────────
    print("[2/5] Extracting unique categories ...")
    cat_map   = {}   # raw_slug → {uuid, name, slug, display_order}
    cat_order = []

    for p in products:
        raw = (p.get("category") or "").strip()
        if not raw:
            continue
        slug = raw.lower().replace(" ", "-").replace("_", "-")
        if slug not in cat_map:
            idx  = len(cat_map) + 1
            name = raw.replace("-", " ").title()
            cat_map[slug] = {
                "uuid":          cat_uuid(idx),
                "name":          name,
                "slug":          slug,
                "display_order": idx,
            }
            cat_order.append(slug)

    print(f"  → {len(cat_map)} categories: {', '.join(cat_order)}")

    # 3. Build V13 SQL ─────────────────────────────────────────────────────────
    print("[3/5] Generating V13 SQL (categories + products) ...")
    v13_lines = []

    v13_lines += [
        "-- =============================================",
        "-- V13: Seed products from DummyJSON API",
        f"-- Source: {SOURCE_URL}",
        "-- =============================================",
        "",
        "-- Clean existing data (users/carts are preserved)",
        "DELETE FROM order_items;",
        "DELETE FROM orders;",
        "DELETE FROM cart_items;",
        "DELETE FROM products;",
        "DELETE FROM categories;",
        "",
        "-- ===== CATEGORIES =====",
        "INSERT INTO categories (id, parent_id, name, slug, description, display_order, active)",
        "VALUES",
    ]

    cat_rows = []
    for slug in cat_order:
        c    = cat_map[slug]
        desc = f"Products in the {c['name']} category"
        cat_rows.append(
            f"    ('{c['uuid']}', NULL, '{sql_str(c['name'])}', "
            f"'{sql_str(c['slug'])}', '{sql_str(desc)}', {c['display_order']}, TRUE)"
        )
    v13_lines.append(",\n".join(cat_rows) + ";")
    v13_lines.append("")

    v13_lines.append("-- ===== PRODUCTS =====")

    slug_set  = set()
    batch     = []
    batch_num = 1
    total_ok  = 0
    # Track slug → product mapping for V15
    slug_to_product = {}

    def flush_v13():
        nonlocal batch_num
        if not batch:
            return
        v13_lines.append(f"-- Products batch {batch_num}")
        v13_lines.append(
            "INSERT INTO products "
            "(id, category_id, name, slug, description, price, stock_quantity, image_url, status)"
        )
        v13_lines.append("VALUES")
        v13_lines.append(",\n".join(batch) + ";")
        v13_lines.append("")
        batch.clear()
        batch_num += 1

    for p in products:
        raw_cat  = (p.get("category") or "").strip()
        cat_slug = raw_cat.lower().replace(" ", "-").replace("_", "-")
        cat_info = cat_map.get(cat_slug)
        if not cat_info:
            continue

        title = (p.get("title") or "").strip()
        if not title:
            continue

        desc      = (p.get("description") or "").strip() or f"High-quality {title}"
        price     = float(p.get("price") or 0)
        stock     = int(p.get("stock") or 0)
        thumbnail = (p.get("thumbnail") or "").strip()
        status    = "ACTIVE" if stock > 0 else "OUT_OF_STOCK"
        pslug     = slugify(title, slug_set)

        # Store for V15 reference
        slug_to_product[pslug] = p

        row = (
            f"    (gen_random_uuid(), '{cat_info['uuid']}',\n"
            f"     '{sql_str(title)}', '{sql_str(pslug)}',\n"
            f"     '{sql_str(desc)}',\n"
            f"     {price:.2f}, {stock}, '{sql_str(thumbnail)}', '{status}')"
        )
        batch.append(row)
        total_ok += 1

        if len(batch) >= BATCH_SIZE:
            flush_v13()

    flush_v13()

    # 4. Build V15 + V17 SQL ───────────────────────────────────────────────────
    print("[4/5] Generating V15 SQL (enrichment UPDATEs) + V17 SQL (images UPDATEs) ...")
    v15_lines = [
        "-- =============================================",
        "-- V15: Enrich products with brand, sku, weight,",
        "--      dimensions, warranty/shipping/return,",
        "--      rating, reviews, barcode",
        f"-- Source: {SOURCE_URL}",
        "-- =============================================",
        "",
    ]

    v17_lines = [
        "-- =============================================",
        "-- V17: Populate product image galleries",
        f"-- Source: {SOURCE_URL}",
        "-- =============================================",
        "",
    ]

    for pslug, p in slug_to_product.items():
        brand      = p.get("brand")
        sku        = p.get("sku")
        weight_val = p.get("weight")
        dims       = p.get("dimensions")       # dict or None
        warranty   = p.get("warrantyInformation")
        shipping   = p.get("shippingInformation")
        ret_pol    = p.get("returnPolicy")
        rating_val = p.get("rating")
        reviews    = p.get("reviews")          # list or None
        meta       = p.get("meta") or {}
        barcode    = meta.get("barcode")

        raw_images   = p.get("images") or []
        dims_json    = json.dumps(dims)       if dims       is not None else None
        reviews_json = json.dumps(reviews)    if reviews    is not None else None
        images_json  = json.dumps(raw_images) if raw_images else None

        weight_sql = f"{float(weight_val):.2f}" if weight_val is not None else "NULL"
        rating_sql = f"{float(rating_val):.2f}" if rating_val is not None else "NULL"

        v15_lines.append(
            f"UPDATE products SET\n"
            f"    brand                = {sql_nullable(brand)},\n"
            f"    sku                  = {sql_nullable(sku)},\n"
            f"    weight               = {weight_sql},\n"
            f"    dimensions           = {sql_nullable(dims_json)},\n"
            f"    warranty_information = {sql_nullable(warranty)},\n"
            f"    shipping_information = {sql_nullable(shipping)},\n"
            f"    return_policy        = {sql_nullable(ret_pol)},\n"
            f"    rating               = {rating_sql},\n"
            f"    reviews              = {sql_nullable(reviews_json)},\n"
            f"    barcode              = {sql_nullable(barcode)}\n"
            f"WHERE slug = '{sql_str(pslug)}';"
        )
        v15_lines.append("")

        # V17: images only (column added by V16, which runs after V15)
        if images_json is not None:
            v17_lines.append(
                f"UPDATE products SET\n"
                f"    images = {sql_nullable(images_json)}\n"
                f"WHERE slug = '{sql_str(pslug)}';"
            )
            v17_lines.append("")

    # 5. Remove old files and write output ─────────────────────────────────────
    print(f"[5/5] Writing migration files ...")

    if os.path.exists(OLD_V13):
        os.remove(OLD_V13)
        print(f"  Removed old migration: {OLD_V13}")

    out_dir = os.path.dirname(OUTPUT_V13)
    os.makedirs(out_dir, exist_ok=True)

    with open(OUTPUT_V13, "w", encoding="utf-8") as fh:
        fh.write("\n".join(v13_lines))
    print(f"  Wrote: {OUTPUT_V13}")

    with open(OUTPUT_V15, "w", encoding="utf-8") as fh:
        fh.write("\n".join(v15_lines))
    print(f"  Wrote: {OUTPUT_V15}")

    with open(OUTPUT_V17, "w", encoding="utf-8") as fh:
        fh.write("\n".join(v17_lines))
    print(f"  Wrote: {OUTPUT_V17}")

    print()
    print("=" * 55)
    print("  DONE")
    print("=" * 55)
    print(f"  V13 categories: {len(cat_map)}")
    print(f"  V13 products:   {total_ok}")
    print(f"  V15 updates:    {len(slug_to_product)}")
    print(f"  V17 updates:    {sum(1 for p in slug_to_product.values() if p.get('images'))}")
    print("=" * 55)
    print()
    print("NOTE: If V13 was already applied by Flyway, run:")
    print("  flyway repair")
    print("before the next migration to update the stored checksum.")


if __name__ == "__main__":
    main()
