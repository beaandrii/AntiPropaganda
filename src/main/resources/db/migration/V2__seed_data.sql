-- Admin: admin@diploma.local / Admin123!
-- BCrypt hash for Admin123!
INSERT INTO users (email, password_hash, full_name, role)
VALUES (
    'admin@diploma.local',
    '$2a$10$Jp4RK8QsarZYdIZM.Gh.Euxh8nizRF1d6pMMNtrAsWA7IQr7Oo/eS',
    'System Administrator',
    'ADMIN'
);

INSERT INTO learning_materials (title, content, category, order_index) VALUES
(
    'Що таке інформаційна пропаганда',
    'Пропаганда — це цілеспрямоване поширення інформації для формування певних переконань. Ознаки: емоційний тиск, спрощення складних тем, поділ на «своїх» і «ворогів», відсутність перевірених джерел.',
    'basics',
    1
),
(
    'Як розпізнати фейкові новини',
    'Перевіряйте джерело, дату, авторів, чи не поширюють одне й те саме лише емоційні заголовки. Шукайте незалежне підтвердження фактів у кількох надійних медіа.',
    'basics',
    2
);

INSERT INTO quizzes (title, passing_score) VALUES
('Тест: основи медіаграмотності', 60);

INSERT INTO quiz_questions (quiz_id, question_text, question_type, points, order_index) VALUES
(1, 'Яка ознака часто вказує на маніпулятивний текст?', 'SINGLE', 1, 1),
(1, 'Що варто зробити перед поширенням новини? (оберіть усі правильні)', 'MULTIPLE', 2, 2),
(1, 'Емоційний заголовок без фактів — це завжди ознака надійної інформації.', 'SINGLE', 1, 3);

INSERT INTO quiz_options (question_id, option_text, is_correct, order_index) VALUES
(1, 'Наявність кількох незалежних джерел', FALSE, 1),
(1, 'Використання лише емоційних закликів без фактів', TRUE, 2),
(1, 'Публікація офіційного звіту з посиланням', FALSE, 3),
(2, 'Перевірити джерело', TRUE, 1),
(2, 'Поширити одразу в месенджері', FALSE, 2),
(2, 'Знайти підтвердження в інших медіа', TRUE, 3),
(2, 'Ігнорувати дату публікації', FALSE, 4),
(3, 'Так', FALSE, 1),
(3, 'Ні', TRUE, 2);
