-- Seed obrigatório (SRS): admin@email.com / senha123 (hash BCrypt) + dados de exemplo.
-- Gerente, cozinheiro e cliente de exemplo usam a mesma senha (senha123).
INSERT INTO usuario (id, nome, email, senha_hash, perfil, telefone, endereco, status) VALUES
  (1, 'Administrador', 'admin@email.com', '$2a$10$MfrxrG2X93g8zdgPaURypeT2CHaCI2DNTfxTvguMPr6pGJweD6tLq', 'ADMIN', '11999990001', 'Cozinha central', 'ATIVO'),
  (2, 'Gerente de Operações', 'gerente@email.com', '$2a$10$MfrxrG2X93g8zdgPaURypeT2CHaCI2DNTfxTvguMPr6pGJweD6tLq', 'GERENTE', '11999990002', 'Cozinha central', 'ATIVO'),
  (3, 'Cozinheiro', 'cozinheiro@email.com', '$2a$10$MfrxrG2X93g8zdgPaURypeT2CHaCI2DNTfxTvguMPr6pGJweD6tLq', 'COZINHEIRO', '11999990003', 'Cozinha central', 'ATIVO'),
  (4, 'Cliente Exemplo', 'cliente@email.com', '$2a$10$MfrxrG2X93g8zdgPaURypeT2CHaCI2DNTfxTvguMPr6pGJweD6tLq', 'CLIENTE', '11999990004', 'Rua Exemplo, 100 - São Paulo/SP', 'ATIVO');

INSERT INTO categoria (id, nome, descricao, ordem, status) VALUES
  (1, 'Lanches', 'Hambúrgueres e sanduíches artesanais', 1, 'ATIVO'),
  (2, 'Acompanhamentos', 'Porções para acompanhar', 2, 'ATIVO'),
  (3, 'Açaí e Sobremesas', 'Açaí montado na hora', 3, 'ATIVO'),
  (4, 'Bebidas', 'Refrigerantes e sucos', 4, 'ATIVO');

INSERT INTO ingrediente (id, nome, sku, unidade_padrao, estoque_minimo, custo_unitario, status) VALUES
  (1, 'Blend bovino', 'ING-001', 'G', 2000, 0.0450, 'ATIVO'),
  (2, 'Pão brioche', 'ING-002', 'UN', 20, 2.8000, 'ATIVO'),
  (3, 'Queijo cheddar', 'ING-003', 'G', 1000, 0.0650, 'ATIVO'),
  (4, 'Alface', 'ING-004', 'G', 500, 0.0120, 'ATIVO'),
  (5, 'Tomate', 'ING-005', 'G', 500, 0.0080, 'ATIVO'),
  (6, 'Molho especial', 'ING-006', 'ML', 1000, 0.0320, 'ATIVO'),
  (7, 'Frango desfiado', 'ING-007', 'G', 2000, 0.0280, 'ATIVO'),
  (8, 'Batata frita congelada', 'ING-008', 'G', 2000, 0.0140, 'ATIVO'),
  (9, 'Açaí', 'ING-009', 'ML', 2000, 0.0180, 'ATIVO'),
  (10, 'Leite condensado', 'ING-010', 'ML', 1000, 0.0160, 'ATIVO'),
  (11, 'Granola', 'ING-011', 'G', 500, 0.0220, 'ATIVO'),
  (12, 'Refrigerante lata', 'ING-012', 'UN', 24, 2.6000, 'ATIVO'),
  (13, 'Suco natural (copo)', 'ING-013', 'UN', 12, 4.0000, 'ATIVO'),
  (14, 'Bacon', 'ING-014', 'G', 1000, 0.0550, 'ATIVO'),
  (15, 'Catupiry', 'ING-015', 'G', 1000, 0.0380, 'ATIVO');

INSERT INTO prato (id, categoria_id, nome, descricao, foto_url, preco_venda, tempo_preparo_min, status) VALUES
  (1, 1, 'Hambúrguer Artesanal', 'Blend bovino 180g, cheddar, alface, tomate e molho especial no pão brioche', NULL, 39.90, 25, 'ATIVO'),
  (2, 1, 'X-Bacon da Casa', 'Blend bovino, bacon crocante, cheddar e molho especial', NULL, 44.90, 25, 'ATIVO'),
  (3, 1, 'Sanduíche de Frango', 'Frango desfiado com catupiry, alface e tomate', NULL, 29.90, 20, 'ATIVO'),
  (4, 2, 'Batata Frita com Cheddar e Bacon', 'Porção de batata frita com cheddar cremoso e bacon', NULL, 27.90, 15, 'ATIVO'),
  (5, 3, 'Açaí 500ml', 'Açaí com leite condensado e granola', NULL, 26.90, 10, 'ATIVO'),
  (6, 4, 'Refrigerante Lata', 'Lata 350ml gelada', NULL, 8.90, 2, 'ATIVO'),
  (7, 4, 'Suco Natural', 'Suco natural do dia, copo 400ml', NULL, 12.90, 5, 'ATIVO');

INSERT INTO ficha_tecnica (id, prato_id, rendimento, modo_preparo) VALUES
  (1, 1, 1, 'Grelhar o blend, montar no brioche com cheddar, alface, tomate e molho.'),
  (2, 2, 1, 'Grelhar o blend e o bacon, montar com cheddar e molho.'),
  (3, 3, 1, 'Aquecer o frango desfiado, montar com catupiry, alface e tomate.'),
  (4, 4, 1, 'Fritar a batata, cobrir com cheddar e bacon.'),
  (5, 5, 1, 'Bater o açaí e montar com leite condensado e granola.'),
  (6, 6, 1, 'Servir gelado.'),
  (7, 7, 1, 'Servir gelado.');

INSERT INTO ficha_tecnica_item (ficha_tecnica_id, ingrediente_id, quantidade, unidade, fator_correcao) VALUES
  (1, 1, 180, 'G', 1.00), (1, 2, 1, 'UN', 1.00), (1, 3, 40, 'G', 1.00),
  (1, 4, 30, 'G', 1.40), (1, 5, 50, 'G', 1.25), (1, 6, 25, 'ML', 1.00),
  (2, 1, 150, 'G', 1.00), (2, 2, 1, 'UN', 1.00), (2, 14, 40, 'G', 1.00),
  (2, 3, 40, 'G', 1.00), (2, 6, 20, 'ML', 1.00),
  (3, 7, 150, 'G', 1.00), (3, 2, 1, 'UN', 1.00), (3, 15, 40, 'G', 1.00),
  (3, 4, 30, 'G', 1.40), (3, 5, 50, 'G', 1.25),
  (4, 8, 300, 'G', 1.00), (4, 3, 60, 'G', 1.00), (4, 14, 30, 'G', 1.00),
  (5, 9, 400, 'ML', 1.00), (5, 10, 50, 'ML', 1.00), (5, 11, 50, 'G', 1.00),
  (6, 12, 1, 'UN', 1.00),
  (7, 13, 1, 'UN', 1.00);

INSERT INTO fornecedor (id, razao_social, cnpj, telefone, email, categorias_produtos, status) VALUES
  (1, 'Distribuidora Alimentos Sul Ltda', '11222333000181', '1133330001', 'vendas@alimentossul.example', 'Carnes, queijos e congelados', 'ATIVO'),
  (2, 'Hortifruti Central Comércio Ltda', '44555666000181', '1133330002', 'pedidos@hortifruticentral.example', 'Hortifruti e pães', 'ATIVO'),
  (3, 'Bebidas e Doces Paulista Ltda', '77888999000181', '1133330003', 'contato@bebidaspaulista.example', 'Bebidas, açaí e sobremesas', 'ATIVO');

INSERT INTO fornecedor_produto (fornecedor_id, ingrediente_id, preco, unidade_venda, status) VALUES
  (1, 1, 0.0450, 'G', 'ATIVO'), (1, 3, 0.0650, 'G', 'ATIVO'), (1, 7, 0.0280, 'G', 'ATIVO'),
  (1, 8, 0.0140, 'G', 'ATIVO'), (1, 14, 0.0550, 'G', 'ATIVO'), (1, 15, 0.0380, 'G', 'ATIVO'),
  (2, 2, 2.8000, 'UN', 'ATIVO'), (2, 4, 0.0120, 'G', 'ATIVO'), (2, 5, 0.0080, 'G', 'ATIVO'),
  (2, 1, 0.0470, 'G', 'ATIVO'), (2, 3, 0.0680, 'G', 'ATIVO'),
  (3, 9, 0.0180, 'ML', 'ATIVO'), (3, 10, 0.0160, 'ML', 'ATIVO'), (3, 11, 0.0220, 'G', 'ATIVO'),
  (3, 12, 2.6000, 'UN', 'ATIVO'), (3, 13, 4.0000, 'UN', 'ATIVO'), (3, 6, 0.0320, 'ML', 'ATIVO');

INSERT INTO fornecedor_produto_historico (fornecedor_id, ingrediente_id, preco, unidade_venda, origem)
SELECT fornecedor_id, ingrediente_id, preco, unidade_venda, 'SEED' FROM fornecedor_produto;

-- Estoque inicial via movimentações de entrada (saldo = soma das movimentações)
INSERT INTO estoque_movimentacao (ingrediente_id, tipo, quantidade, motivo, lote, validade, custo_unitario, usuario_id) VALUES
  (1, 'ENTRADA', 20000, 'AJUSTE', 'SEED-001', CURRENT_DATE + 30, 0.0450, 1),
  (2, 'ENTRADA', 200, 'AJUSTE', 'SEED-002', CURRENT_DATE + 7, 2.8000, 1),
  (3, 'ENTRADA', 8000, 'AJUSTE', 'SEED-003', CURRENT_DATE + 30, 0.0650, 1),
  (4, 'ENTRADA', 4000, 'AJUSTE', 'SEED-004', CURRENT_DATE + 5, 0.0120, 1),
  (5, 'ENTRADA', 5000, 'AJUSTE', 'SEED-005', CURRENT_DATE + 7, 0.0080, 1),
  (6, 'ENTRADA', 6000, 'AJUSTE', 'SEED-006', CURRENT_DATE + 30, 0.0320, 1),
  (7, 'ENTRADA', 15000, 'AJUSTE', 'SEED-007', CURRENT_DATE + 30, 0.0280, 1),
  (8, 'ENTRADA', 12000, 'AJUSTE', 'SEED-008', CURRENT_DATE + 60, 0.0140, 1),
  (9, 'ENTRADA', 15000, 'AJUSTE', 'SEED-009', CURRENT_DATE + 60, 0.0180, 1),
  (10, 'ENTRADA', 6000, 'AJUSTE', 'SEED-010', CURRENT_DATE + 90, 0.0160, 1),
  (11, 'ENTRADA', 4000, 'AJUSTE', 'SEED-011', CURRENT_DATE + 90, 0.0220, 1),
  (12, 'ENTRADA', 240, 'AJUSTE', 'SEED-012', CURRENT_DATE + 180, 2.6000, 1),
  (13, 'ENTRADA', 100, 'AJUSTE', 'SEED-013', CURRENT_DATE + 5, 4.0000, 1),
  (14, 'ENTRADA', 6000, 'AJUSTE', 'SEED-014', CURRENT_DATE + 30, 0.0550, 1),
  (15, 'ENTRADA', 6000, 'AJUSTE', 'SEED-015', CURRENT_DATE + 30, 0.0380, 1);

-- Ajusta as sequences após inserts com id explícito
SELECT setval(pg_get_serial_sequence('usuario', 'id'), (SELECT MAX(id) FROM usuario));
SELECT setval(pg_get_serial_sequence('categoria', 'id'), (SELECT MAX(id) FROM categoria));
SELECT setval(pg_get_serial_sequence('ingrediente', 'id'), (SELECT MAX(id) FROM ingrediente));
SELECT setval(pg_get_serial_sequence('prato', 'id'), (SELECT MAX(id) FROM prato));
SELECT setval(pg_get_serial_sequence('ficha_tecnica', 'id'), (SELECT MAX(id) FROM ficha_tecnica));
SELECT setval(pg_get_serial_sequence('fornecedor', 'id'), (SELECT MAX(id) FROM fornecedor));
