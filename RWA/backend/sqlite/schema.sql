-- SQLite mirror of RWA/data/database.json
-- One table per JSON collection, one column per JSON field (same names, same order).
-- Booleans are stored as INTEGER 0/1, dates as ISO-8601 TEXT (exactly as written in the JSON file).
-- Only "id" is NOT NULL because optional JSON fields are simply absent from a record.
-- Tables are listed parents first; the writer relies on this order.

CREATE TABLE IF NOT EXISTS users (
    id                  TEXT PRIMARY KEY,
    uuid                TEXT,
    firstName           TEXT,
    lastName            TEXT,
    username            TEXT,
    password            TEXT,
    email               TEXT,
    phoneNumber         TEXT,
    balance             INTEGER,
    avatar              TEXT,
    defaultPrivacyLevel TEXT,
    createdAt           TEXT,
    modifiedAt          TEXT
);

CREATE TABLE IF NOT EXISTS bankaccounts (
    id            TEXT PRIMARY KEY,
    uuid          TEXT,
    userId        TEXT REFERENCES users(id),
    bankName      TEXT,
    accountNumber TEXT,
    routingNumber TEXT,
    isDeleted     INTEGER CHECK (isDeleted IN (0, 1)),
    createdAt     TEXT,
    modifiedAt    TEXT
);

CREATE TABLE IF NOT EXISTS contacts (
    id            TEXT PRIMARY KEY,
    uuid          TEXT,
    userId        TEXT REFERENCES users(id),
    contactUserId TEXT REFERENCES users(id),
    createdAt     TEXT,
    modifiedAt    TEXT
);

CREATE TABLE IF NOT EXISTS transactions (
    id                  TEXT PRIMARY KEY,
    uuid                TEXT,
    source              TEXT,
    amount              INTEGER,
    description         TEXT,
    privacyLevel        TEXT,
    receiverId          TEXT REFERENCES users(id),
    senderId            TEXT REFERENCES users(id),
    balanceAtCompletion INTEGER,
    status              TEXT,
    requestStatus       TEXT,
    requestResolvedAt   TEXT,
    createdAt           TEXT,
    modifiedAt          TEXT
);

CREATE TABLE IF NOT EXISTS likes (
    id            TEXT PRIMARY KEY,
    uuid          TEXT,
    userId        TEXT REFERENCES users(id),
    transactionId TEXT REFERENCES transactions(id),
    createdAt     TEXT,
    modifiedAt    TEXT
);

CREATE TABLE IF NOT EXISTS comments (
    id            TEXT PRIMARY KEY,
    uuid          TEXT,
    content       TEXT,
    userId        TEXT REFERENCES users(id),
    transactionId TEXT REFERENCES transactions(id),
    createdAt     TEXT,
    modifiedAt    TEXT
);

CREATE TABLE IF NOT EXISTS notifications (
    id            TEXT PRIMARY KEY,
    uuid          TEXT,
    userId        TEXT REFERENCES users(id),
    transactionId TEXT REFERENCES transactions(id),
    likeId        TEXT REFERENCES likes(id),
    commentId     TEXT REFERENCES comments(id),
    status        TEXT,
    isRead        INTEGER CHECK (isRead IN (0, 1)),
    createdAt     TEXT,
    modifiedAt    TEXT
);

CREATE TABLE IF NOT EXISTS banktransfers (
    id            TEXT PRIMARY KEY,
    uuid          TEXT,
    userId        TEXT REFERENCES users(id),
    source        TEXT,
    amount        INTEGER,
    type          TEXT,
    transactionId TEXT REFERENCES transactions(id),
    createdAt     TEXT,
    modifiedAt    TEXT
);

CREATE INDEX IF NOT EXISTS idx_users_username            ON users(username);
CREATE INDEX IF NOT EXISTS idx_bankaccounts_userId       ON bankaccounts(userId);
CREATE INDEX IF NOT EXISTS idx_contacts_userId           ON contacts(userId);
CREATE INDEX IF NOT EXISTS idx_transactions_senderId     ON transactions(senderId);
CREATE INDEX IF NOT EXISTS idx_transactions_receiverId   ON transactions(receiverId);
CREATE INDEX IF NOT EXISTS idx_likes_transactionId       ON likes(transactionId);
CREATE INDEX IF NOT EXISTS idx_comments_transactionId    ON comments(transactionId);
CREATE INDEX IF NOT EXISTS idx_notifications_userId      ON notifications(userId);
CREATE INDEX IF NOT EXISTS idx_banktransfers_userId      ON banktransfers(userId);
