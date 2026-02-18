#!/usr/bin/env python3
"""
Seeder script: Loads products from Platzi Fake Store API into the Ecommerce platform.

Source API: https://api.escuelajs.co/api/v1/products (~503 products)

Usage:
    python3 seeder.py
    python3 seeder.py --base-url http://localhost:8080/api
    python3 seeder.py --limit 200

Requirements:
    pip install requests
"""

import sys
import time
import random
import argparse
import requests

# ─── Configuration ───────────────────────────────────────────────────────────

DEFAULT_BASE_URL = "http://localhost:8080/api"
ADMIN_EMAIL = "admin@ecommerce.com"
ADMIN_PASSWORD = "Admin123!"
PLATZI_API_URL = "https://api.escuelajs.co/api/v1/products"

# Only accept products from these well-known categories (case-insensitive).
# Products with junk/test category names will be skipped.
ALLOWED_CATEGORIES = {
    "clothes", "clothing",
    "electronics",
    "furniture",
    "shoes",
    "miscellaneous",
}


def parse_args():
    parser = argparse.ArgumentParser(description="Seed ecommerce DB with Platzi Fake Store products")
    parser.add_argument("--base-url", default=DEFAULT_BASE_URL, help="Backend API base URL")
    parser.add_argument("--limit", type=int, default=0, help="Max products to load (0 = all)")
    return parser.parse_args()


# ─── Step 1: Authenticate ───────────────────────────────────────────────────

def login(base_url: str) -> str:
    """Authenticate as admin and return the JWT access token."""
    url = f"{base_url}/v1/auth/login"
    payload = {"email": ADMIN_EMAIL, "password": ADMIN_PASSWORD}

    print(f"[1/4] Authenticating as {ADMIN_EMAIL}...")

    try:
        response = requests.post(url, json=payload, timeout=15)
        response.raise_for_status()
    except requests.ConnectionError:
        print(f"  ERROR: Could not connect to {base_url}. Is the backend running?")
        sys.exit(1)
    except requests.HTTPError as e:
        print(f"  ERROR: Login failed with status {e.response.status_code}")
        print(f"  Response: {e.response.text}")
        sys.exit(1)

    data = response.json()
    token = data.get("data", {}).get("accessToken")

    if not token:
        print(f"  ERROR: No accessToken in response: {data}")
        sys.exit(1)

    print("  Login successful. Token obtained.")
    return token


# ─── Step 2: Fetch Platzi products ──────────────────────────────────────────

def is_valid_image(url: str) -> bool:
    """Check that an image URL looks real (not placeholder junk)."""
    if not url or not isinstance(url, str):
        return False
    url_lower = url.lower()
    # Reject obvious non-image URLs
    if url_lower.startswith("[") or url_lower.startswith('"'):
        return False
    return url_lower.startswith("http")


def normalize_category(name: str) -> str:
    """Normalize category names (e.g. 'Clothes' and 'Clothing' → 'Clothing')."""
    lower = name.strip().lower()
    if lower == "clothes":
        return "Clothing"
    return name.strip().title()


def fetch_platzi_products(limit: int) -> list:
    """Download and filter products from Platzi Fake Store API."""
    print(f"\n[2/4] Fetching products from Platzi Fake Store API...")

    try:
        response = requests.get(PLATZI_API_URL, timeout=30)
        response.raise_for_status()
    except requests.RequestException as e:
        print(f"  ERROR: Failed to fetch from Platzi API: {e}")
        sys.exit(1)

    raw_products = response.json()
    print(f"  Fetched {len(raw_products)} raw products from API.")

    # Filter: valid category, valid title, valid price, valid image
    valid = []
    seen_titles = set()

    for p in raw_products:
        title = (p.get("title") or "").strip()
        price = p.get("price", 0)
        description = (p.get("description") or "").strip()
        category = p.get("category", {})
        cat_name = (category.get("name") or "").strip()
        images = p.get("images", [])

        # Skip invalid products
        if not title or len(title) < 3:
            continue
        if price is None or price <= 0:
            continue
        if cat_name.lower() not in ALLOWED_CATEGORIES:
            continue

        # Skip duplicates by title
        title_key = title.lower()
        if title_key in seen_titles:
            continue
        seen_titles.add(title_key)

        # Find first valid image
        image_url = ""
        for img in images:
            if is_valid_image(img):
                # Clean up URL (some have extra quotes/brackets)
                cleaned = img.strip().strip('"').strip("'").strip("[").strip("]")
                if cleaned.startswith("http"):
                    image_url = cleaned
                    break

        valid.append({
            "title": title,
            "description": description if len(description) > 5 else f"High-quality {title}",
            "price": price,
            "stock": random.randint(10, 200),
            "category": normalize_category(cat_name),
            "imageUrl": image_url,
        })

    # Apply limit if requested
    if limit > 0:
        valid = valid[:limit]

    # Show category distribution
    cat_counts = {}
    for p in valid:
        cat_counts[p["category"]] = cat_counts.get(p["category"], 0) + 1

    print(f"  Valid products after filtering: {len(valid)}")
    print(f"  Category distribution:")
    for cat, count in sorted(cat_counts.items()):
        print(f"    - {cat}: {count} products")

    return valid


# ─── Step 3: Fetch existing products (avoid duplicates) ─────────────────────

def fetch_existing_product_names(base_url: str) -> set:
    """Fetch all existing product names to avoid duplicates."""
    existing_names = set()
    page = 0
    while True:
        try:
            response = requests.get(
                f"{base_url}/v1/products",
                params={"page": page, "size": 100},
                timeout=10,
            )
            if not response.ok:
                break
            data = response.json().get("data", {})
            for p in data.get("content", []):
                existing_names.add(p["name"].lower())
            if data.get("last", True):
                break
            page += 1
        except requests.RequestException:
            break
    return existing_names


# ─── Step 4: Create categories and products ─────────────────────────────────

def get_auth_headers(token: str) -> dict:
    return {
        "Authorization": f"Bearer {token}",
        "Content-Type": "application/json",
    }


def get_or_create_category(base_url: str, headers: dict,
                           category_name: str, category_cache: dict) -> str:
    """Get category ID from cache or create it via the admin API."""
    slug = category_name.lower().replace(" ", "-").replace("&", "and")

    if slug in category_cache:
        return category_cache[slug]

    # Try to find it in existing categories first
    try:
        response = requests.get(f"{base_url}/v1/categories", timeout=10)
        if response.ok:
            existing = response.json().get("data", [])
            for cat in existing:
                if cat["slug"] == slug:
                    category_cache[slug] = cat["id"]
                    return cat["id"]
    except requests.RequestException:
        pass

    # Create new category
    payload = {
        "name": category_name,
        "description": f"Products in the {category_name} category",
        "parentId": None,
        "displayOrder": len(category_cache),
    }

    try:
        response = requests.post(
            f"{base_url}/v1/admin/categories", json=payload, headers=headers, timeout=10
        )
        response.raise_for_status()
    except requests.HTTPError as e:
        if e.response.status_code == 422:
            response = requests.get(f"{base_url}/v1/categories", timeout=10)
            if response.ok:
                for cat in response.json().get("data", []):
                    if cat["slug"] == slug:
                        category_cache[slug] = cat["id"]
                        return cat["id"]
        print(f"    ERROR creating category '{category_name}': {e.response.status_code} - {e.response.text}")
        return None
    except requests.RequestException as e:
        print(f"    ERROR creating category '{category_name}': {e}")
        return None

    cat_data = response.json().get("data", {})
    cat_id = cat_data.get("id")
    category_cache[slug] = cat_id
    print(f"    + Category created: {category_name} (id: {cat_id[:8]}...)")
    return cat_id


def create_product(base_url: str, headers: dict,
                   product: dict, category_id: str) -> bool:
    """Create a single product via the admin API."""
    payload = {
        "categoryId": category_id,
        "name": product["title"],
        "description": product["description"],
        "price": product["price"],
        "stockQuantity": product["stock"],
        "imageUrl": product["imageUrl"],
    }

    try:
        response = requests.post(
            f"{base_url}/v1/admin/products", json=payload, headers=headers, timeout=10
        )
        response.raise_for_status()
        return True
    except requests.HTTPError as e:
        print(f"    ERROR: '{product['title']}': {e.response.status_code} - {e.response.text}")
        return False
    except requests.RequestException as e:
        print(f"    ERROR: '{product['title']}': {e}")
        return False


def seed_products(base_url: str, token: str, products: list):
    """Iterate products, create categories and products (skips duplicates)."""
    headers = get_auth_headers(token)
    category_cache = {}
    success_count = 0
    skip_count = 0
    error_count = 0

    # Fetch existing products to avoid duplicates
    print(f"\n[3/4] Checking for existing products...")
    existing_names = fetch_existing_product_names(base_url)
    if existing_names:
        print(f"  Found {len(existing_names)} existing products in database.")

    print(f"\n[4/4] Creating categories and products...")

    total = len(products)
    for i, product in enumerate(products, 1):
        product_name = product["title"]

        # Skip if product already exists
        if product_name.lower() in existing_names:
            skip_count += 1
            if skip_count <= 5:
                print(f"  [{i}/{total}] SKIP {product_name} (already exists)")
            elif skip_count == 6:
                print(f"  ... suppressing further skip messages ...")
            continue

        category_name = product["category"]

        # Get or create the category
        category_id = get_or_create_category(base_url, headers, category_name, category_cache)
        if not category_id:
            print(f"  [{i}/{total}] SKIP {product_name} (no category)")
            error_count += 1
            continue

        # Create the product
        ok = create_product(base_url, headers, product, category_id)
        if ok:
            print(f"  [{i}/{total}] OK  {product_name} [{category_name}]")
            success_count += 1
            existing_names.add(product_name.lower())
        else:
            error_count += 1

        # Small delay to avoid overwhelming the API
        if i % 10 == 0:
            time.sleep(0.2)
        else:
            time.sleep(0.05)

    return success_count, error_count, skip_count


# ─── Main ────────────────────────────────────────────────────────────────────

def main():
    args = parse_args()
    base_url = args.base_url.rstrip("/")

    print("=" * 60)
    print("  ECOMMERCE SEEDER - Platzi Fake Store")
    print("=" * 60)
    print(f"  Backend:  {base_url}")
    print(f"  Source:   {PLATZI_API_URL}")
    print(f"  Limit:    {'all' if args.limit == 0 else args.limit}")
    print("=" * 60)

    # Step 1: Login
    token = login(base_url)

    # Step 2: Fetch and filter products
    products = fetch_platzi_products(args.limit)

    if not products:
        print("\nNo valid products fetched. Exiting.")
        sys.exit(1)

    # Step 3 & 4: Check existing + Seed
    success, errors, skipped = seed_products(base_url, token, products)

    # Summary
    categories_created = len(set(p["category"] for p in products))
    print("\n" + "=" * 60)
    print("  SEEDING COMPLETE")
    print("=" * 60)
    print(f"  Categories:       {categories_created}")
    print(f"  Products OK:      {success}")
    print(f"  Products Skipped: {skipped} (already existed)")
    print(f"  Products Error:   {errors}")
    print(f"  Total in DB:      ~{success + skipped}")
    print("=" * 60)

    if errors > 0:
        print(f"\n  WARNING: {errors} products failed. You can re-run the seeder safely.")
        sys.exit(1)


if __name__ == "__main__":
    main()
