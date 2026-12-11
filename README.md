Музичний програвач
Курсовий проєкт з дисципліни «Технології розроблення програмного забезпечення».
Опис проєкту

Технології
- Java 17
- Java Swing
- JavaFX Media
- SQLite
- SQLite JDBC
- HTTP Server API

Структура проєкту
musicplayer/
├── adapter/
├── client/
├── commands/
├── core/
├── db/
├── lib/
├── models/
├── playlists/
├── repositories/
├── server/
├── strategy/
├── ui/
├── visitors/
├── Main.java
└── MusicPlayerFacade.java

База даних
Для зберігання даних використовується SQLite. База містить таблиці `tracks`, `playlists` та `playlist_items`.

Примітка
Репозиторій містить вихідний код курсового проєкту та бібліотеку SQLite JDBC.