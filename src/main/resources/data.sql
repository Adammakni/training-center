-- Insert Specialities
INSERT INTO specialities (code, name, description) VALUES
                                                       ('CS', 'Informatique', 'Computer Science and Programming'),
                                                       ('NET', 'Réseaux', 'Networks and Infrastructure'),
                                                       ('IA', 'Intelligence Artificielle', 'Artificial Intelligence and Machine Learning');

-- Insert Student Groups
INSERT INTO student_groups (code, name, capacity) VALUES
                                                      ('TP1', 'Group TP1', 30),
                                                      ('TP2', 'Group TP2', 30),
                                                      ('TP3', 'Group TP3', 25);

-- Insert Academic Sessions
INSERT INTO academic_sessions (code, name, start_date, end_date, status) VALUES
                                                                             ('2025-S1', '2024-2025 Semester 1', '2025-01-15', '2025-05-30', 'ONGOING'),
                                                                             ('2025-S2', '2024-2025 Semester 2', '2025-06-01', '2025-09-30', 'PLANNING');
