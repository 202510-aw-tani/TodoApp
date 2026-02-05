INSERT INTO assignees (name) VALUES
  ('Yamada'),
  ('Sato'),
  ('Suzuki'),
  ('Tanaka'),
  ('Takahashi'),
  ('Ito'),
  ('Watanabe');

INSERT INTO categories (name, color) VALUES
  ('仕事', '#6FB7FF'),
  ('家庭', '#FF8FB1'),
  ('学習', '#B9A7FF');

INSERT INTO todos (user_id, creator, title, detail, status, priority, category_id, calendar_color, deadline, created_at) VALUES
  (2, 'Yamada', 'Doc review', 'Review Q1 docs', 'IN_PROGRESS', 'HIGH', 1, 'CYAN', '2026-02-06', CURRENT_TIMESTAMP),
  (2, 'Sato', 'Meal plan', 'Plan weekly meals', 'HOLD', 'MEDIUM', 2, 'PINK', '2026-02-05', CURRENT_TIMESTAMP),
  (2, 'Suzuki', 'Weekly retro', 'Summarize the week', 'COMPLETE', 'LOW', 3, 'PURPLE', '2026-02-03', CURRENT_TIMESTAMP),
  (2, 'Tanaka', 'School papers', 'Check submissions', 'IN_PROGRESS', 'LOW', 2, 'GREEN', '2026-02-04', CURRENT_TIMESTAMP),
  (2, 'Takahashi', 'Shopping list', 'Daily needs', 'IN_PROGRESS', 'MEDIUM', 2, 'YELLOW', '2026-02-10', CURRENT_TIMESTAMP),
  (2, 'Ito', 'Mail cleanup', 'Clean inbox', 'COMPLETE', 'LOW', 1, 'BLUE', '2026-02-03', CURRENT_TIMESTAMP),
  (2, 'Watanabe', 'Security review', 'Review settings', 'IN_PROGRESS', 'HIGH', 3, 'ORANGE', '2026-02-08', CURRENT_TIMESTAMP),
  (2, 'Yamada', 'SQL practice', 'JOIN practice', 'IN_PROGRESS', 'MEDIUM', 3, 'CYAN', '2026-02-09', CURRENT_TIMESTAMP),
  (2, 'Sato', 'Repair request', 'Request estimate', 'HOLD', 'LOW', 2, 'PINK', '2026-02-12', CURRENT_TIMESTAMP),
  (2, 'Suzuki', 'Monthly report', 'Sales summary', 'IN_PROGRESS', 'MEDIUM', 1, 'PURPLE', '2026-02-05', CURRENT_TIMESTAMP),
  (2, 'Tanaka', 'Meeting prep', 'Organize agenda', 'IN_PROGRESS', 'MEDIUM', 1, 'GREEN', '2026-02-07', CURRENT_TIMESTAMP),
  (2, 'Takahashi', 'Household budget', 'Record expenses', 'IN_PROGRESS', 'LOW', 2, 'YELLOW', '2026-02-05', CURRENT_TIMESTAMP),
  (2, 'Ito', 'English study', 'Vocabulary review', 'COMPLETE', 'MEDIUM', 3, 'BLUE', '2026-02-06', CURRENT_TIMESTAMP),
  (2, 'Watanabe', 'Sales brief', 'Draft key points', 'IN_PROGRESS', 'HIGH', 1, 'ORANGE', '2026-02-14', CURRENT_TIMESTAMP),
  (2, 'Yamada', 'Photo整理', '整理 photos', 'COMPLETE', 'LOW', 2, 'CYAN', '2026-02-10', CURRENT_TIMESTAMP),
  (2, 'Sato', 'Weekly summary', 'Status summary', 'COMPLETE', 'MEDIUM', 1, 'PINK', '2026-02-12', CURRENT_TIMESTAMP),
  (2, 'Suzuki', 'Budget prep', 'Update budget', 'IN_PROGRESS', 'HIGH', 2, 'PURPLE', '2026-02-18', CURRENT_TIMESTAMP),
  (2, 'Tanaka', 'Meeting minutes', 'Write minutes', 'IN_PROGRESS', 'MEDIUM', 1, 'GREEN', '2026-02-17', CURRENT_TIMESTAMP),
  (2, 'Takahashi', 'Algorithm review', 'Practice', 'HOLD', 'HIGH', 3, 'YELLOW', '2026-02-20', CURRENT_TIMESTAMP),
  (2, 'Ito', 'Plan week', 'Define priorities', 'IN_PROGRESS', 'MEDIUM', 1, 'BLUE', '2026-02-24', CURRENT_TIMESTAMP);