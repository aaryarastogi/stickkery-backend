# How to View Database Data (PostgreSQL)

Your project uses **PostgreSQL** (not MongoDB). Here are several ways to view your data:

## Option 1: pgAdmin (GUI Tool - Similar to MongoDB Compass) ⭐ RECOMMENDED

pgAdmin is the most popular PostgreSQL GUI tool, similar to MongoDB Compass.

### Installation:
1. **macOS**: 
   ```bash
   brew install --cask pgadmin4
   ```
   Or download from: https://www.pgadmin.org/download/

2. **Windows**: Download from https://www.pgadmin.org/download/

3. **Linux**: 
   ```bash
   sudo apt-get install pgadmin4
   ```

### Setup:
1. Open pgAdmin
2. Right-click "Servers" → "Create" → "Server"
3. In the "General" tab:
   - Name: `Stickers DB` (or any name)
4. In the "Connection" tab:
   - **Host**: `localhost`
   - **Port**: `5432`
   - **Database**: `stickersdb`
   - **Username**: `aaryarastogi` (or check your `.env` file for `DB_USER`)
   - **Password**: Check your `.env` file for `DB_PASSWORD` (or leave empty if no password)
5. Click "Save"

### Viewing Data:
- Expand: Servers → Stickers DB → Databases → stickersdb → Schemas → public → Tables
- Right-click any table (e.g., `users`, `stickers`, `user_created_stickers`) → "View/Edit Data" → "All Rows"

---

## Option 2: DBeaver (Free Universal Database Tool)

DBeaver works with PostgreSQL, MySQL, MongoDB, and many others.

### Installation:
1. Download from: https://dbeaver.io/download/
2. Install and open DBeaver

### Setup:
1. Click "New Database Connection" (plug icon)
2. Select "PostgreSQL"
3. Enter connection details:
   - **Host**: `localhost`
   - **Port**: `5432`
   - **Database**: `stickersdb`
   - **Username**: `aaryarastogi` (or check your `.env` file for `DB_USER`)
   - **Password**: Check your `.env` file for `DB_PASSWORD` (or leave empty if no password)
4. Click "Test Connection" → "Finish"

### Viewing Data:
- Navigate to: Database → stickersdb → Schemas → public → Tables
- Double-click any table to view data

---

## Option 3: psql (Command Line)

If you prefer command line (like MongoDB shell).

### Connect to Database:
```bash
# Using default username
psql -h localhost -U aaryarastogi -d stickersdb

# Or if you have a password set
psql -h localhost -U aaryarastogi -d stickersdb
# (It will prompt for password)
```

### Useful Commands:
```sql
-- List all tables
\dt

-- View all users
SELECT * FROM users;

-- View all stickers
SELECT * FROM stickers;

-- View user created stickers
SELECT * FROM user_created_stickers;

-- View all categories
SELECT * FROM categories;

-- View all templates
SELECT * FROM templates;

-- View cart items
SELECT * FROM cart_item;

-- View orders
SELECT * FROM orders;

-- Count records
SELECT COUNT(*) FROM users;
SELECT COUNT(*) FROM stickers;

-- View specific user
SELECT * FROM users WHERE email = 'user@example.com';

-- View stickers by category
SELECT * FROM stickers WHERE template_id IN (
  SELECT id FROM templates WHERE category_id = 1
);

-- Exit psql
\q
```

---

## Option 4: VS Code Extension

If you use VS Code, install the PostgreSQL extension:

1. Install extension: "PostgreSQL" by Chris Kolkman
2. Click the database icon in the sidebar
3. Add connection with your credentials
4. Browse tables and run queries

---

## Option 5: Check Your Database Connection Details

Your database connection details (from `application.properties`):

- **Database**: `stickersdb`
- **Host**: `localhost`
- **Port**: `5432`
- **Username**: `aaryarastogi` (default, or check `DB_USER` in `.env`)
- **Password**: Check `DB_PASSWORD` in your `.env` file

To view your `.env` file:
```bash
cd /Users/aaryarastogi/MERN_Projects/stickerswebsite-backend
cat .env | grep DB_
```

---

## Quick Database Info

### Main Tables in Your Database:
- `users` - User accounts
- `stickers` - Template stickers
- `user_created_stickers` - Custom stickers created by users
- `templates` - Sticker templates
- `categories` - Sticker categories
- `cart_item` - Shopping cart items
- `orders` - User orders
- `sticker_like` - Sticker likes
- `notifications` - User notifications

### Sample Queries:

```sql
-- View all users with their email and username
SELECT id, name, email, username, created_at FROM users;

-- View all published stickers
SELECT * FROM user_created_stickers WHERE is_published = true;

-- View cart items for a specific user
SELECT * FROM cart_item WHERE user_id = 1;

-- View orders with user details
SELECT o.*, u.name, u.email 
FROM orders o 
JOIN users u ON o.user_id = u.id;
```

---

## Troubleshooting

### Can't connect?
1. Make sure PostgreSQL is running:
   ```bash
   # macOS
   brew services list
   # or
   pg_ctl status
   
   # Linux
   sudo systemctl status postgresql
   ```

2. Check if database exists:
   ```bash
   psql -U postgres -l
   ```

3. Create database if missing:
   ```bash
   psql -U postgres
   CREATE DATABASE stickersdb;
   \q
   ```

### Forgot password?
- Reset PostgreSQL password or check your application.properties file

---

## Recommendation

For beginners: Use **pgAdmin** (Option 1) - it's the easiest and most visual way to browse your data, similar to MongoDB Compass.

For developers: Use **DBeaver** (Option 2) - it's more powerful and works with multiple database types.

