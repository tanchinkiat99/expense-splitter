CREATE TABLE users (
                       id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                       username      VARCHAR(30)  NOT NULL UNIQUE,
                       password_hash VARCHAR(255) NOT NULL,
                       created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE trips (
                       id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                       name          VARCHAR(100) NOT NULL,
                       base_currency CHAR(3)      NOT NULL,
                       created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE trip_members (
                              trip_id BIGINT REFERENCES trips(id),
                              user_id BIGINT REFERENCES users(id),
                              PRIMARY KEY (trip_id, user_id)
);

CREATE TABLE expenses (
                          id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                          trip_id         BIGINT         NOT NULL REFERENCES trips(id),
                          paid_by_user_id BIGINT         NOT NULL REFERENCES users(id),
                          description     VARCHAR(255)   NOT NULL,
                          original_amount NUMERIC(12, 2) NOT NULL CHECK (original_amount > 0),
                          currency_code   CHAR(3)        NOT NULL,
                          exchange_rate   NUMERIC(18, 8) NOT NULL CHECK (exchange_rate > 0),
                          base_amount     NUMERIC(12, 2) NOT NULL CHECK (base_amount > 0),
                          created_at      TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE TABLE expense_splits (
                                expense_id BIGINT REFERENCES expenses(id),
                                user_id    BIGINT REFERENCES users(id),
                                share      NUMERIC(12, 2) NOT NULL CHECK (share >= 0),
                                PRIMARY KEY (expense_id, user_id)
);

CREATE TABLE settlements (
                             id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                             trip_id      BIGINT         NOT NULL REFERENCES trips(id),
                             from_user_id BIGINT         NOT NULL REFERENCES users(id),
                             to_user_id   BIGINT         NOT NULL REFERENCES users(id),
                             amount       NUMERIC(12, 2) NOT NULL CHECK (amount > 0),
                             created_at   TIMESTAMPTZ    NOT NULL DEFAULT now(),
                             CHECK (from_user_id <> to_user_id)
);