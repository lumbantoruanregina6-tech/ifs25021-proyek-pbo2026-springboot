# LAVANDER - Aplikasi Laundry (PBO 2026)

Java 25, Spring Boot 4.1.2, Vaadin 25.3.4, JDBC PostgreSQL, integrasi AI (OpenAI-compatible).

## Menjalankan
1. Salin `.env.example` menjadi `.env`, lalu isi `DB_PASSWORD`, `ROOT_PASSWORD` (min. 8 karakter), `OPENAI_KEY`, `OPENAI_MODEL`.
2. Buat database `proyek_pbo2026_laundry`.
3. `.\mvnw.cmd spring-boot:run` (Windows) atau `./mvnw spring-boot:run`.

## Test + coverage (JaCoCo 100%, view/auth dikecualikan)
`.\mvnw.cmd clean verify`

## Build produksi (dipakai Jenkins)
`./mvnw -B clean verify -Pproduction`
