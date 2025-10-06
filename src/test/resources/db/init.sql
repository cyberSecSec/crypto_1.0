-- Clean state and create required objects for tests
DROP TABLE IF EXISTS person;
CREATE TABLE person (
  id   SERIAL PRIMARY KEY,
  name TEXT NOT NULL
);


