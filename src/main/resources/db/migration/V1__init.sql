CREATE TABLE owner (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    birthdate DATE NOT NULL
);

CREATE TABLE cat (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    birthdate DATE NOT NULL,
    breed VARCHAR(255) NOT NULL,
    color VARCHAR(50) NOT NULL,
    owner_id BIGINT REFERENCES owner(id) NOT NULL
);

CREATE TABLE cat_friends (
    cat_id BIGINT REFERENCES cat(id),
    friend_id BIGINT REFERENCES cat(id),
    PRIMARY KEY (cat_id, friend_id)
);