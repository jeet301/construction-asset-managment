DROP TABLE IF EXISTS equipment_checkouts;
DROP TABLE IF EXISTS change_orders;
DROP TABLE IF EXISTS line_items;
DROP TABLE IF EXISTS equipment;
DROP TABLE IF EXISTS projects;

CREATE TABLE projects (
    id SERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    budget NUMERIC(12,2) NOT NULL
);

CREATE TABLE line_items (
    id SERIAL PRIMARY KEY,
    project_id INTEGER REFERENCES projects(id),
    description VARCHAR(500),
    category VARCHAR(20),
    cost NUMERIC(12,2),
    created_at TIMESTAMP DEFAULT now()
);

CREATE TABLE change_orders (
    id SERIAL PRIMARY KEY,
    project_id INTEGER REFERENCES projects(id),
    description VARCHAR(500),
    cost_delta NUMERIC(12,2),
    created_at TIMESTAMP DEFAULT now()
);

CREATE TABLE equipment (
    id SERIAL PRIMARY KEY,
    name VARCHAR(200),
    type VARCHAR(100),
    status VARCHAR(20) DEFAULT 'AVAILABLE'
);

CREATE TABLE equipment_checkouts (
    id SERIAL PRIMARY KEY,
    equipment_id INTEGER REFERENCES equipment(id),
    project_id INTEGER REFERENCES projects(id),
    checked_out_by VARCHAR(200),
    checkout_time TIMESTAMP,
    checkin_time TIMESTAMP
);
