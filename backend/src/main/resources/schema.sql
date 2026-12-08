CREATE TABLE IF NOT EXISTS items (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    description TEXT,
    type TEXT,
    color TEXT,
    location TEXT NOT NULL,
    found_date TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'FOUND'
);

CREATE TABLE IF NOT EXISTS lost_items (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    description TEXT,
    type TEXT,
    color TEXT,
    location TEXT NOT NULL,
    lost_date TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'LOST'
);

CREATE TABLE IF NOT EXISTS return_requests (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    item_id INTEGER NOT NULL,
    requester_name TEXT NOT NULL,
    requester_contact TEXT NOT NULL,
    message TEXT,
    status TEXT NOT NULL DEFAULT 'PENDING',
    created_at TEXT NOT NULL DEFAULT (datetime('now')),
    FOREIGN KEY (item_id) REFERENCES items(id)
);

CREATE INDEX IF NOT EXISTS idx_return_requests_item ON return_requests(item_id);