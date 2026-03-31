-- ============================================================
-- Schema: Rekomendasi Musik
-- Proyek PAM 2026 - ifs23055
-- ============================================================

CREATE TABLE IF NOT EXISTS users (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name        VARCHAR(100)  NOT NULL,
    username    VARCHAR(50)   NOT NULL UNIQUE,
    password    VARCHAR(255)  NOT NULL,
    photo       VARCHAR(255)  NULL,
    about       TEXT          NULL,
    created_at  TIMESTAMP     NOT NULL,
    updated_at  TIMESTAMP     NOT NULL
);

CREATE TABLE IF NOT EXISTS refresh_tokens (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id       UUID  NOT NULL,
    refresh_token TEXT  NOT NULL,
    auth_token    TEXT  NOT NULL,
    created_at    TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS songs (
    id          UUID           PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     UUID           NOT NULL,
    title       VARCHAR(200)   NOT NULL,
    artist      VARCHAR(150)   NOT NULL,
    album       VARCHAR(150)   NULL,
    genre       VARCHAR(100)   NOT NULL,
    duration    INT            NOT NULL DEFAULT 0,  -- durasi dalam detik
    release_year INT           NULL,
    rating      DECIMAL(3,1)   NOT NULL DEFAULT 0.0, -- rating 0.0 - 10.0
    description TEXT           NULL,
    cover_image TEXT           NULL,
    created_at  TIMESTAMP      NOT NULL,
    updated_at  TIMESTAMP      NOT NULL,

    CONSTRAINT fk_songs_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Index untuk mempercepat query pencarian dan filter
CREATE INDEX IF NOT EXISTS idx_songs_user_id ON songs(user_id);
CREATE INDEX IF NOT EXISTS idx_songs_genre   ON songs(genre);
CREATE INDEX IF NOT EXISTS idx_songs_title   ON songs(title);
CREATE INDEX IF NOT EXISTS idx_songs_artist  ON songs(artist);
