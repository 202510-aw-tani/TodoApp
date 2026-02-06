INSERT INTO assignees (name) VALUES
  ('山田'),
  ('佐藤'),
  ('鈴木'),
  ('田中'),
  ('高橋'),
  ('伊藤'),
  ('渡辺');

INSERT INTO categories (name, color) VALUES
  ('仕事', '#6FB7FF'),
  ('家庭', '#FF8FB1'),
  ('学習', '#B9A7FF');

INSERT INTO todos (user_id, creator, title, detail, status, priority, category_id, calendar_color, deadline, created_at) VALUES
  (2, '山田', '資料レビュー', 'Q1資料の確認', 'IN_PROGRESS', 'HIGH', 1, 'CYAN', '2026-02-06', CURRENT_TIMESTAMP),
  (2, '佐藤', '夕食の献立決め', '1週間分の献立作成', 'HOLD', 'MEDIUM', 2, 'PINK', '2026-02-05', CURRENT_TIMESTAMP),
  (2, '鈴木', '週次振り返り', '今週の学び整理', 'COMPLETE', 'LOW', 3, 'PURPLE', '2026-02-03', CURRENT_TIMESTAMP),
  (2, '田中', '学校提出物の確認', '期限チェック', 'IN_PROGRESS', 'LOW', 2, 'GREEN', '2026-02-04', CURRENT_TIMESTAMP),
  (2, '高橋', '買い物リスト作成', '日用品の補充', 'IN_PROGRESS', 'MEDIUM', 2, 'YELLOW', '2026-02-10', CURRENT_TIMESTAMP),
  (2, '伊藤', 'メール整理', '受信箱の整理', 'COMPLETE', 'LOW', 1, 'BLUE', '2026-02-03', CURRENT_TIMESTAMP),
  (2, '渡辺', 'セキュリティ確認', '設定の見直し', 'IN_PROGRESS', 'HIGH', 3, 'ORANGE', '2026-02-08', CURRENT_TIMESTAMP),
  (2, '山田', 'SQL演習', 'JOINの練習', 'IN_PROGRESS', 'MEDIUM', 3, 'CYAN', '2026-02-09', CURRENT_TIMESTAMP),
  (2, '佐藤', '修理依頼', '見積依頼の送付', 'HOLD', 'LOW', 2, 'PINK', '2026-02-12', CURRENT_TIMESTAMP),
  (2, '鈴木', '月次レポート作成', '売上集計', 'IN_PROGRESS', 'MEDIUM', 1, 'PURPLE', '2026-02-05', CURRENT_TIMESTAMP),
  (2, '田中', '会議準備', '議題の整理', 'IN_PROGRESS', 'MEDIUM', 1, 'GREEN', '2026-02-07', CURRENT_TIMESTAMP),
  (2, '高橋', '家計簿入力', '支出の記録', 'IN_PROGRESS', 'LOW', 2, 'YELLOW', '2026-02-05', CURRENT_TIMESTAMP),
  (2, '伊藤', '英語学習', '単語の復習', 'COMPLETE', 'MEDIUM', 3, 'BLUE', '2026-02-06', CURRENT_TIMESTAMP),
  (2, '渡辺', '営業ブリーフ作成', '要点整理', 'IN_PROGRESS', 'HIGH', 1, 'ORANGE', '2026-02-14', CURRENT_TIMESTAMP),
  (2, '山田', '写真整理', 'アルバム作成', 'COMPLETE', 'LOW', 2, 'CYAN', '2026-02-10', CURRENT_TIMESTAMP),
  (2, '佐藤', '週次サマリー', 'ステータス整理', 'COMPLETE', 'MEDIUM', 1, 'PINK', '2026-02-12', CURRENT_TIMESTAMP),
  (2, '鈴木', '予算更新', '来月分の更新', 'IN_PROGRESS', 'HIGH', 2, 'PURPLE', '2026-02-18', CURRENT_TIMESTAMP),
  (2, '田中', '議事録作成', '会議内容の記録', 'IN_PROGRESS', 'MEDIUM', 1, 'GREEN', '2026-02-17', CURRENT_TIMESTAMP),
  (2, '高橋', 'アルゴリズム復習', '演習問題', 'HOLD', 'HIGH', 3, 'YELLOW', '2026-02-20', CURRENT_TIMESTAMP),
  (2, '伊藤', '週の計画', '優先度の整理', 'IN_PROGRESS', 'MEDIUM', 1, 'BLUE', '2026-02-24', CURRENT_TIMESTAMP);
