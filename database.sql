CREATE TABLE IF NOT EXISTS students (
    student_id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    role TEXT NOT NULL DEFAULT 'Student'
        CHECK (role IN ('Student', 'Admin'))
);
CREATE TABLE IF NOT EXISTS item_categories (
    category_id INTEGER PRIMARY KEY AUTOINCREMENT,
    category_name TEXT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS items (
    item_id INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id INTEGER NOT NULL,
    category_id INTEGER NOT NULL,
    item_name TEXT NOT NULL,
    description TEXT NOT NULL,
    private_details TEXT,
    location TEXT NOT NULL,
    report_date TEXT NOT NULL,

    report_type TEXT NOT NULL
        CHECK (report_type IN ('Lost', 'Found')),

    status TEXT NOT NULL DEFAULT 'Open'
        CHECK (status IN ('Open', 'Returned')),

    FOREIGN KEY (student_id)
        REFERENCES students(student_id),

    FOREIGN KEY (category_id)
        REFERENCES item_categories(category_id)
);

CREATE TABLE IF NOT EXISTS claims (
    claim_id INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id INTEGER NOT NULL,
    item_id INTEGER NOT NULL,
    claim_details TEXT NOT NULL,
    claim_date TEXT NOT NULL,

    status TEXT NOT NULL DEFAULT 'Pending'
        CHECK (status IN ('Pending', 'Approved', 'Rejected')),

    FOREIGN KEY (student_id)
        REFERENCES students(student_id),

    FOREIGN KEY (item_id)
        REFERENCES items(item_id)
        ON DELETE CASCADE
);
CREATE UNIQUE INDEX IF NOT EXISTS unique_pending_claim
ON claims (student_id, item_id)
WHERE status = 'Pending';

INSERT OR IGNORE INTO item_categories (category_name)
VALUES
    ('Electronics'),
    ('Books'),
    ('Keys'),
    ('Cards'),
    ('Bags'),
    ('Accessories'),
    ('Other');