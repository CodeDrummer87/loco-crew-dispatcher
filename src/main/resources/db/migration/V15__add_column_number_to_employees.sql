ALTER TABLE employees ADD COLUMN column_number INTEGER NOT NULL DEFAULT 1;

UPDATE employees SET column_number = 1 WHERE id IN (1,2,3,4,9,10,13,14,17,18);
UPDATE employees SET column_number = 2 WHERE id IN (5,6,7,8,11,12,15,16,19,20);