MERGE INTO appliance (name, category, model, manufacturer_id, power_type, characteristic, description, power, price) KEY (name)
    VALUES ('Claw', 'BIG', 'CL-600', (SELECT id FROM manufacturer WHERE name = 'Samsung'), 'ACCUMULATOR', 'Cordless, 45 min battery', 'Cordless vacuum cleaner', 600, 249.99);
MERGE INTO appliance (name, category, model, manufacturer_id, power_type, characteristic, description, power, price) KEY (name)
    VALUES ('Bane', 'SMALL', 'BN-2200', (SELECT id FROM manufacturer WHERE name = 'HP'), 'AC110', '1.7 L, auto shut-off', 'Electric kettle', 2200, 39.90);
MERGE INTO appliance (name, category, model, manufacturer_id, power_type, characteristic, description, power, price) KEY (name)
    VALUES ('Ecu', 'SMALL', 'EC-800', (SELECT id FROM manufacturer WHERE name = 'Dell'), 'ACCUMULATOR', 'Rechargeable, 3 speeds', 'Hand blender', 800, 59.50);
MERGE INTO appliance (name, category, model, manufacturer_id, power_type, characteristic, description, power, price) KEY (name)
    VALUES ('Kang Dae', 'BIG', 'KD-3600', (SELECT id FROM manufacturer WHERE name = 'Apple'), 'AC220', '8 kg, A+++ class', 'Washing machine', 3600, 649.00);
MERGE INTO appliance (name, category, model, manufacturer_id, power_type, characteristic, description, power, price) KEY (name)
    VALUES ('Gust', 'BIG', 'GS-650', (SELECT id FROM manufacturer WHERE name = 'Lenovo'), 'ACCUMULATOR', 'Wi-Fi, HEPA filter', 'Robot vacuum cleaner', 650, 399.00);
MERGE INTO appliance (name, category, model, manufacturer_id, power_type, characteristic, description, power, price) KEY (name)
    VALUES ('Ancile', 'SMALL', 'AN-230', (SELECT id FROM manufacturer WHERE name = 'Acer'), 'AC220', '2 slots, 7 browning levels', 'Toaster', 230, 29.99);
MERGE INTO appliance (name, category, model, manufacturer_id, power_type, characteristic, description, power, price) KEY (name)
    VALUES ('Halo', 'BIG', 'HL-300', (SELECT id FROM manufacturer WHERE name = 'AMD'), 'ACCUMULATOR', '20 L, grill function', 'Microwave oven', 300, 119.00);
