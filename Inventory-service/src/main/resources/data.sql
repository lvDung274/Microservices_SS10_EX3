INSERT INTO medicines (id, stock) VALUES (1, 100), (2, 100), (3, 100)
ON CONFLICT (id) DO NOTHING;
