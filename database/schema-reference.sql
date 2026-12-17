-- Reference schema. In the runnable app, Hibernate creates/updates tables
-- from the Java entities on startup.
CREATE DATABASE IF NOT EXISTS smart_url_db;
USE smart_url_db;

-- Tables are generated from:
--   ShortUrl entity -> short_urls
--   ClickEvent entity -> click_events
-- See src/main/java/com/example/urlshortener/model/
