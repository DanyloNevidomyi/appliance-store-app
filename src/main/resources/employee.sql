-- password for all employees: Employee123!
MERGE INTO employee (name, email, password, department) KEY (email) VALUES ('Phobos', 'phobos@gmail.com', '$2a$10$RgKZN33.jQn2wEBFQhIsw.JMmWMosegmTx6mBe6qfDx2KveEg/Dla', 'sales');
MERGE INTO employee (name, email, password, department) KEY (email) VALUES ('Moon', 'moon@gmail.com', '$2a$10$RgKZN33.jQn2wEBFQhIsw.JMmWMosegmTx6mBe6qfDx2KveEg/Dla', 'sales');
MERGE INTO employee (name, email, password, department) KEY (email) VALUES ('Deimos', 'deimos@gmail.com', '$2a$10$RgKZN33.jQn2wEBFQhIsw.JMmWMosegmTx6mBe6qfDx2KveEg/Dla', 'security');
MERGE INTO employee (name, email, password, department) KEY (email) VALUES ('Europa', 'europa@gmail.com', '$2a$10$RgKZN33.jQn2wEBFQhIsw.JMmWMosegmTx6mBe6qfDx2KveEg/Dla', 'security');
