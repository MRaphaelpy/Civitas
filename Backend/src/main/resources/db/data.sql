-- ============================================================
-- Civitas DB Seed Data
-- ============================================================

INSERT INTO ocorrencias (descricao, tipo, latitude, longitude, data_criacao, status, telefone_usuario, endereco_aproximado)
VALUES
('Buraco enorme na rua principal, está causando acidentes', 'BURACO', -23.550520, -46.633308, NOW() - INTERVAL '5 days', 'ABERTO', '5511999990001', 'Rua Augusta, 1200, São Paulo'),
('Acúmulo de lixo na calçada faz vários dias', 'LIXO', -23.558520, -46.640000, NOW() - INTERVAL '3 days', 'EM_ANALISE', '5511999990002', 'Av. Paulista, 900, São Paulo'),
('Vazamento de água na rua, muita perda', 'VAZAMENTO', -23.548000, -46.635000, NOW() - INTERVAL '1 day', 'ABERTO', '5511999990003', 'R. Consolação, 500, São Paulo'),
('Poste sem luz há semanas, rua muito perigosa à noite', 'ILUMINACAO', -23.562000, -46.628000, NOW() - INTERVAL '7 days', 'ABERTO', '5511999990004', 'R. Bela Cintra, 300, São Paulo'),
('Alagamento na esquina da av. sempre que chove', 'ALAGAMENTO', -23.553000, -46.642000, NOW() - INTERVAL '2 days', 'EM_ANALISE', '5511999990005', 'Praça da República, São Paulo'),
('Animal ferido na rua, cachorro precisando de socorro', 'ANIMAL', -23.545000, -46.630000, NOW() - INTERVAL '6 hours', 'ABERTO', '5511999990006', 'R. da Consolação, 150, São Paulo'),
('Buraco na calçada com risco de queda para pedestres', 'BURACO', -23.559000, -46.650000, NOW() - INTERVAL '4 days', 'RESOLVIDO', '5511999990007', 'Av. Brasil, 400, São Paulo'),
('Lixo acumulado perto da escola', 'LIXO', -23.551000, -46.638000, NOW() - INTERVAL '2 days', 'ABERTO', '5511999990008', 'R. Teodoro, 80, São Paulo')
ON CONFLICT DO NOTHING;
