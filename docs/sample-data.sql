-- Sample SQL Data Reference for CareerTrack
-- Note: On application startup with SEED_DEMO_DATA=true, DemoDataSeeder automatically seeds
-- demo@careertrack.dev (password: Demo@1234) with BCrypt-hashed credentials.
-- This script illustrates manual SQL seeding if SEED_DEMO_DATA=false.

INSERT INTO users (full_name, email, password_hash)
VALUES ('Priya Patel', 'priya@example.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoO5rQ2xQe5zE6R6x4k4J8lK7X0R2r5G8a');

INSERT INTO user_profiles (user_id, phone_number, education, technical_skills, target_job_role)
VALUES (
    (SELECT id FROM users WHERE email = 'priya@example.com'),
    '+91 98200 11223',
    'B.Tech Computer Science, NIT Surat (2026)',
    'Java, Spring Boot, PostgreSQL, React, Docker, Git',
    'Software Development Engineer'
);

INSERT INTO companies (user_id, name, website, industry, location, notes)
VALUES (
    (SELECT id FROM users WHERE email = 'priya@example.com'),
    'Freshworks',
    'https://www.freshworks.com',
    'SaaS',
    'Chennai, India',
    'Product engineering focused on Java & React.'
);

INSERT INTO job_applications (user_id, company_id, company_name, job_title, job_location, job_type, employment_type, status, applied_date)
VALUES (
    (SELECT id FROM users WHERE email = 'priya@example.com'),
    (SELECT id FROM companies WHERE name = 'Freshworks' LIMIT 1),
    'Freshworks',
    'Software Engineer - Graduate',
    'Chennai, India',
    'HYBRID',
    'FULL_TIME',
    'APPLIED',
    CURRENT_DATE - INTERVAL '5 days'
);
