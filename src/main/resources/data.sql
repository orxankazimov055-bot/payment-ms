INSERT INTO payments (account_id, account_number, amount, currency, description, status, created_at)
SELECT * FROM (VALUES
                   (1, 'AZ1000000000000001', 150.00,  'AZN', 'Kommunal ödəniş',          'COMPLETED', NOW()),
                   (1, 'AZ1000000000000001',  45.50,  'AZN', 'İnternet paketi',           'COMPLETED', NOW()),
                   (1, 'AZ1000000000000001', 300.00,  'AZN', 'Online alış',               'COMPLETED', NOW()),
                   (1, 'AZ1000000000000001',  25.00,  'AZN', 'Kofe və yemək',             'COMPLETED', NOW()),
                   (2, 'AZ1000000000000002', 120.00,  'USD', 'Cloud hosting',             'COMPLETED', NOW()),
                   (2, 'AZ1000000000000002',  50.00,  'USD', 'Abunəlik haqqı',            'PENDING',   NOW()),
                   (2, 'AZ1000000000000002',  75.00,  'USD', 'Kitab sifarişi',            'COMPLETED', NOW()),
                   (3, 'AZ1000000000000003', 400.00,  'AZN', 'Kirayə əlavəsi',            'COMPLETED', NOW()),
                   (3, 'AZ1000000000000003',  90.00,  'AZN', 'Aptek xərci',               'COMPLETED', NOW()),
                   (3, 'AZ1000000000000003', 180.25,  'AZN', 'Market alış-verişi',        'COMPLETED', NOW()),
                   (3, 'AZ1000000000000003',  15.00,  'AZN', 'Nəqliyyat kartı',           'FAILED',    NOW()),
                   (5, 'AZ1000000000000005',  60.00,  'AZN', 'Mobil balans',              'COMPLETED', NOW()),
                   (5, 'AZ1000000000000005',  35.00,  'AZN', 'İdman zalı',                'COMPLETED', NOW()),
                   (5, 'AZ1000000000000005',  80.00,  'AZN', 'Texnika təmiri',            'PENDING',   NOW()),
                   (6, 'AZ1000000000000006', 250.00,  'USD', 'Aviabilet',                 'COMPLETED', NOW()),
                   (6, 'AZ1000000000000006', 500.00,  'USD', 'Otel rezervasiyası',        'COMPLETED', NOW()),
                   (6, 'AZ1000000000000006', 110.00,  'USD', 'Təlim kursu',               'COMPLETED', NOW()),
                   (6, 'AZ1000000000000006',  40.00,  'USD', 'Proqram lisenziyası',       'FAILED',    NOW()),
                   (8, 'AZ1000000000000008', 600.00,  'AZN', 'Ofis avadanlığı',           'COMPLETED', NOW()),
                   (8, 'AZ1000000000000008', 220.00,  'AZN', 'Servis ödənişi',            'COMPLETED', NOW())
              ) AS v(account_id, account_number, amount, currency, description, status, created_at)
WHERE NOT EXISTS (SELECT 1 FROM payments);