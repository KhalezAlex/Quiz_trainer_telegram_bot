CREATE TABLE test_result
(
    id bigserial PRIMARY KEY,
    date TIMESTAMP NOT NULL,
    result int4 CHECK (result BETWEEN 0 AND 100) NOT NULL,
    trainee bigint NOT NULL REFERENCES trainee(id) ON DELETE CASCADE
);