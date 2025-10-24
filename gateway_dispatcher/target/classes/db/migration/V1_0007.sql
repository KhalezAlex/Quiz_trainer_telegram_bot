CREATE TABLE test_question
(
    id bigserial PRIMARY KEY,
    number int4,
    question VARCHAR NOT NULL,
    variants jsonb NOT NULL,
    image oid,
    section bigint NOT NULL REFERENCES section(id) ON DELETE CASCADE
);