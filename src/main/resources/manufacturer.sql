-- MERGE not INSERT, so the prod file db does not get duplicates on every restart
MERGE INTO manufacturer (name) KEY (name) VALUES ('Samsung');
MERGE INTO manufacturer (name) KEY (name) VALUES ('Dell');
MERGE INTO manufacturer (name) KEY (name) VALUES ('HP');
MERGE INTO manufacturer (name) KEY (name) VALUES ('Apple');
MERGE INTO manufacturer (name) KEY (name) VALUES ('Lenovo');
MERGE INTO manufacturer (name) KEY (name) VALUES ('Acer');
MERGE INTO manufacturer (name) KEY (name) VALUES ('AMD');
