INSERT IGNORE INTO sys_user (id, username, password, nickname, role, enabled) VALUES
(1, 'admin', '$2a$10$Eu6XexNDdUTy1glj8MTxo.16L97jqC5e06/KNiulcvTU5ne5wEgE.', '系统管理员', 'ADMIN', 1),
(2, 'editor', '$2a$10$Ah8SvjpYGb.kjwx.LlajzeI1ithfFKnTU7uKb9QusY6lZVJ4ArYJ6', '新闻编辑', 'EDITOR', 1),
(3, 'user', '$2a$10$eN7rmSy1jAxi1kUklCOjDuBbzYpmsnF2ZaUuMvTUrCU/yH7X5RI5m', '普通用户', 'USER', 1);
