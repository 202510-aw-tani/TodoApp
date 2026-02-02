INSERT INTO categories (name, color) VALUES
  ('仕事', '#6FB7FF'),
  ('家庭', '#FF8FB1'),
  ('学習', '#B9A7FF');

INSERT INTO todos (user_id, creator, title, detail, status, priority, category_id, deadline, created_at) VALUES
  (1, '山田', '月次レポート作成', '2月の月次レポートを作成する', 'IN_PROGRESS', 'HIGH', 1, '2026-02-06', CURRENT_TIMESTAMP),
  (1, '佐藤', '顧客Aへ電話', '状況確認の連絡', 'HOLD', 'MEDIUM', 1, '2026-02-05', CURRENT_TIMESTAMP),
  (1, '鈴木', '請求書送付', '1月分の請求書をメール送付', 'COMPLETE', 'LOW', 1, '2026-02-03', CURRENT_TIMESTAMP),
  (1, '田中', '買い物リスト作成', '日用品の買い出し', 'IN_PROGRESS', 'LOW', 2, '2026-02-04', CURRENT_TIMESTAMP),
  (1, '高橋', '家電の修理依頼', '洗濯機の修理を手配', 'HOLD', 'MEDIUM', 2, '2026-02-10', CURRENT_TIMESTAMP),
  (1, '伊藤', '子どもの学校提出物', 'プリントに署名', 'COMPLETE', 'LOW', 2, '2026-02-03', CURRENT_TIMESTAMP),
  (1, '渡辺', 'Spring Security復習', 'ログイン周りの設定確認', 'IN_PROGRESS', 'HIGH', 3, '2026-02-08', CURRENT_TIMESTAMP),
  (1, '山本', 'SQL演習', 'JOINの復習', 'IN_PROGRESS', 'MEDIUM', 3, '2026-02-09', CURRENT_TIMESTAMP),
  (1, '中村', '読書: クリーンコード', '第1章を読む', 'HOLD', 'LOW', 3, '2026-02-12', CURRENT_TIMESTAMP),
  (1, '小林', '打ち合わせ準備', '議題の整理', 'IN_PROGRESS', 'MEDIUM', 1, '2026-02-05', CURRENT_TIMESTAMP),
  (1, '加藤', '資料レビュー', '提案資料の誤字チェック', 'COMPLETE', 'MEDIUM', 1, '2026-02-02', CURRENT_TIMESTAMP),
  (1, '吉田', '経費精算', '領収書の整理', 'IN_PROGRESS', 'LOW', 1, '2026-02-07', CURRENT_TIMESTAMP),
  (1, '山田', '家計簿入力', '1月分の支出を入力', 'IN_PROGRESS', 'MEDIUM', 2, '2026-02-05', CURRENT_TIMESTAMP),
  (1, '佐藤', '部屋の片付け', '本棚の整理', 'HOLD', 'LOW', 2, '2026-02-11', CURRENT_TIMESTAMP),
  (1, '鈴木', '夕食の献立決め', '1週間の献立', 'COMPLETE', 'LOW', 2, '2026-02-02', CURRENT_TIMESTAMP),
  (1, '田中', '英単語学習', '50語暗記', 'IN_PROGRESS', 'MEDIUM', 3, '2026-02-06', CURRENT_TIMESTAMP),
  (1, '高橋', 'アルゴリズム学習', '二分探索の復習', 'IN_PROGRESS', 'HIGH', 3, '2026-02-09', CURRENT_TIMESTAMP),
  (1, '伊藤', '資格試験の申込', '申し込み期限の確認', 'HOLD', 'HIGH', 3, '2026-02-13', CURRENT_TIMESTAMP),
  (1, '渡辺', 'メール整理', '受信トレイの整理', 'IN_PROGRESS', 'LOW', 1, '2026-02-04', CURRENT_TIMESTAMP),
  (1, '山本', '週次振り返り', '今週の改善点を記録', 'COMPLETE', 'MEDIUM', 3, '2026-02-02', CURRENT_TIMESTAMP);