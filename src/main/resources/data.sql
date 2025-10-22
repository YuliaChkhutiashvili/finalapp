-- Users
INSERT INTO users (id, email, password, role, verified, blocked)
VALUES
(1, 'admin@finalapp.com', '$2a$10$hashedAdminPass', 'ADMIN', true, false),
(2, 'artist@finalapp.com', '$2a$10$hashedArtistPass', 'ARTIST', true, false),
(3, 'listener@finalapp.com', '$2a$10$hashedListenerPass', 'LISTENER', true, false);

-- Albums
INSERT INTO album (id, title, artist_id)
VALUES
(1, 'Street Vibes', 2);

-- Music
INSERT INTO music (id, title, genre, author, play_count, album_id)
VALUES
(1, 'Afraid', 'Rap', 'artist@finalapp.com', 0, 1),
(2, 'Metal Storm', 'Metal', 'artist@finalapp.com', 0, 1);

-- Playlists
INSERT INTO playlist (id, name, owner_id)
VALUES
(1, 'My Top Tracks', 3);

-- Playlist-Music relationship (Many-to-Many)
INSERT INTO playlist_tracks (playlist_id, tracks_id)
VALUES
(1, 1),
(1, 2);

-- Verification Token
INSERT INTO verification_token (id, token, expiry_date, user_id)
VALUES
(1, 'ABC123', '2025-10-22T00:00:00', 3);
