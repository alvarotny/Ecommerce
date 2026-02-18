# Ecommerce Hexagonal Architecture (Spring Boot + React)

Full-stack e-commerce platform built with **Hexagonal Architecture** (Ports & Adapters) on the backend and **Atomic Design** on the frontend. Fully containerized with Docker Compose.

## Tech Stack

| Layer | Technology |
|-------|-----------|
| **Backend** | Java 17, Spring Boot 3.4, Spring Security, Spring Data JPA |
| **Frontend** | React 19, TypeScript 5.9, Vite 7, Tailwind CSS 4 |
| **Database** | PostgreSQL 16 |
| **Auth** | JWT (access + refresh tokens) with BCrypt |
| **Migrations** | Flyway |
| **State Mgmt** | Zustand + TanStack React Query |
| **Containers** | Docker, Docker Compose |
| **API Docs** | SpringDoc OpenAPI 3 (Swagger UI) |

## Architecture

```
backend/                          frontend/
  src/main/java/.../                src/
    {module}/                         components/
      domain/                           atoms/       (Button, Input, Badge, Spinner)
        model/                          molecules/   (ProductCard, FormField, SearchBar)
        port/inbound/   (use cases)     organisms/   (Navbar, ProductGrid, CartSummary)
        port/outbound/  (repos)         templates/   (MainLayout, AuthLayout)
      application/      (services)      pages/       (Home, Products, Cart, Checkout...)
      infrastructure/                 hooks/         (useAuth, useCart, useProducts)
        adapter/inbound/web/          services/      (API client layer)
        adapter/outbound/persistence/ store/         (Zustand stores)
                                      types/         (TypeScript interfaces)
```

**Backend modules:** `user`, `product`, `category`, `cart`, `order`, `payment`, `shared`

## Prerequisites

- [Docker](https://docs.docker.com/get-docker/) (v20+)
- [Docker Compose](https://docs.docker.com/compose/install/) (v2+)

## Quick Start

```bash
# 1. Clone the repository
git clone <repo-url> && cd Ecommerce

# 2. Create environment file
cp .env.example .env

# 3. Build and start all services
docker compose up -d --build

# Or use the helper script:
chmod +x start-project.sh && ./start-project.sh
```

Services will be available at:

| Service | URL |
|---------|-----|
| **Frontend** | http://localhost:5173 |
| **Backend API** | http://localhost:8080/api/v1 |
| **Swagger UI** | http://localhost:8080/api/swagger-ui/index.html |
| **PostgreSQL** | localhost:5432 |

## Test Users

| Email | Password | Role |
|-------|----------|------|
| `admin@ecommerce.com` | `Admin123!` | ADMIN |

Register new customer accounts via the frontend or `POST /api/v1/auth/register`.

## API Endpoints

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/v1/auth/register` | Register new user |
| POST | `/v1/auth/login` | Login (returns JWT tokens) |
| POST | `/v1/auth/refresh` | Refresh access token |
| POST | `/v1/auth/logout` | Revoke refresh token |

### Products & Categories (Public)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/v1/products` | Search/list products (paginated) |
| GET | `/v1/products/{slug}` | Get product by slug |
| GET | `/v1/products/search?q=` | Search products |
| GET | `/v1/categories` | List active categories |
| GET | `/v1/categories/tree` | Category hierarchy |

### Cart (Authenticated)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/v1/cart` | Get user's cart |
| POST | `/v1/cart/items` | Add item to cart |
| PUT | `/v1/cart/items/{id}` | Update quantity |
| DELETE | `/v1/cart/items/{id}` | Remove item |
| DELETE | `/v1/cart` | Clear cart |

### Orders (Authenticated)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/v1/orders` | Place order from cart |
| GET | `/v1/orders` | List user's orders |
| GET | `/v1/orders/{id}` | Order details |
| PUT | `/v1/orders/{id}/cancel` | Cancel order |

### Payments (Authenticated)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/v1/payments` | Process payment |
| GET | `/v1/payments/order/{id}` | Payment by order |

### User Profile (Authenticated)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/v1/users/me` | Get profile |
| PUT | `/v1/users/me` | Update profile |
| PUT | `/v1/users/me/password` | Change password |

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `POSTGRES_DB` | Database name | `ecommerce` |
| `POSTGRES_USER` | Database user | `ecommerce` |
| `POSTGRES_PASSWORD` | Database password | - |
| `JWT_SECRET` | JWT signing key (min 64 chars) | - |
| `APP_CORS_ALLOWED_ORIGINS` | Allowed CORS origins | `http://localhost:5173` |

## Common Commands

```bash
# Start services
docker compose up -d

# View logs
docker compose logs -f

# Stop services
docker compose down

# Rebuild after code changes
docker compose up -d --build

# Reset database (destroys data)
docker compose down -v && docker compose up -d --build
```

## Customer Flow

1. Register / Login
2. Browse products (search, filter by category)
3. Add items to cart
4. Checkout with shipping address
5. Pay (simulated payment gateway)
6. View order confirmation
7. Track orders in order history
8. Edit profile / change password
# Ecommerce
