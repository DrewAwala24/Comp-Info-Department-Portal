-- ============================================================================
-- V9: Seed Sample TVET Cohorts & Student Records
-- Default Login Password for all sample student accounts: Student@123
-- ============================================================================

-- ── 1. Ensure Sample TVET Cohorts Exist ─────────────────────────────────────
INSERT INTO courses (course_code, course_name, tvet_level, intake_cohort)
VALUES
    ('DCS-24S',  'Diploma in Computer Science (Sep 2024 Intake)',                           'LEVEL_6_DIPLOMA', 'DCS-24S'),
    ('DICT-24S', 'Diploma in Information Communication Technology (Sep 2024 Intake)',       'LEVEL_6_DIPLOMA', 'DICT-24S'),
    ('DICT-25J', 'Diploma in Information Communication Technology (Jan 2025 Intake)',       'LEVEL_6_DIPLOMA', 'DICT-25J'),
    ('CICT-25J', 'Craft Certificate in Information Communication Technology (Jan 2025 Intake)', 'LEVEL_5_CRAFT', 'CICT-25J'),
    ('AICT-25S', 'Artisan Certificate in Information Communication Technology (Sep 2025 Intake)', 'LEVEL_4_ARTISAN', 'AICT-25S'),
    ('DICT-23S', 'Diploma in Information Communication Technology (Sep 2023 Graduated)',  'LEVEL_6_DIPLOMA', 'DICT-23S')
ON CONFLICT (course_code) DO NOTHING;

-- ── 2. Insert Sample Student Records ────────────────────────────────────────
INSERT INTO users (
    username,
    full_name,
    email,
    password,
    role,
    course_id,
    is_class_rep,
    notify_email,
    is_enabled
)
VALUES
    (
        'KNP/DCS/24S/0014',
        'Brian Kiprop Barasa',
        'brian.barasa@students.kitalepoly.ac.ke',
        '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a',
        'STUDENT',
        (SELECT id FROM courses WHERE course_code = 'DCS-24S'),
        TRUE,
        TRUE,
        TRUE
    ),
    (
        'KNP/DCS/24S/0027',
        'Faith Chebet Ndiema',
        'faith.ndiema@students.kitalepoly.ac.ke',
        '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a',
        'STUDENT',
        (SELECT id FROM courses WHERE course_code = 'DCS-24S'),
        FALSE,
        TRUE,
        TRUE
    ),
    (
        'KNP/DCS/24S/0039',
        'Kevin Omondi Onyango',
        'kevin.onyango@students.kitalepoly.ac.ke',
        '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a',
        'STUDENT',
        (SELECT id FROM courses WHERE course_code = 'DCS-24S'),
        FALSE,
        FALSE,
        TRUE
    ),
    (
        'KNP/DICT/24S/0105',
        'Mercy Nekesa Wanjala',
        'mercy.wanjala@students.kitalepoly.ac.ke',
        '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a',
        'STUDENT',
        (SELECT id FROM courses WHERE course_code = 'DICT-24S'),
        TRUE,
        TRUE,
        TRUE
    ),
    (
        'KNP/DICT/24S/0118',
        'Dennis Simiyu Wafula',
        'dennis.wafula@students.kitalepoly.ac.ke',
        '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a',
        'STUDENT',
        (SELECT id FROM courses WHERE course_code = 'DICT-24S'),
        FALSE,
        TRUE,
        TRUE
    ),
    (
        'KNP/DICT/25J/0042',
        'Sharon Cherotich Korir',
        'sharon.korir@students.kitalepoly.ac.ke',
        '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a',
        'STUDENT',
        (SELECT id FROM courses WHERE course_code = 'DICT-25J'),
        TRUE,
        TRUE,
        TRUE
    ),
    (
        'KNP/CICT/25J/0203',
        'Emmanuel Khaemba Nasimiyu',
        'emmanuel.khaemba@students.kitalepoly.ac.ke',
        '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a',
        'STUDENT',
        (SELECT id FROM courses WHERE course_code = 'CICT-25J'),
        TRUE,
        TRUE,
        TRUE
    ),
    (
        'KNP/CICT/25J/0219',
        'Purity Jepchirchir Rotich',
        'purity.rotich@students.kitalepoly.ac.ke',
        '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a',
        'STUDENT',
        (SELECT id FROM courses WHERE course_code = 'CICT-25J'),
        FALSE,
        TRUE,
        TRUE
    ),
    (
        'KNP/AICT/25S/0308',
        'Collins Wekesa Muliro',
        'collins.muliro@students.kitalepoly.ac.ke',
        '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a',
        'STUDENT',
        (SELECT id FROM courses WHERE course_code = 'AICT-25S'),
        TRUE,
        TRUE,
        TRUE
    ),
    (
        'KNP/DICT/23S/0081',
        'Esther Nabwire Shikuku',
        'esther.shikuku@students.kitalepoly.ac.ke',
        '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a',
        'STUDENT',
        (SELECT id FROM courses WHERE course_code = 'DICT-23S'),
        FALSE,
        FALSE,
        FALSE
    )
ON CONFLICT (username) DO NOTHING;
