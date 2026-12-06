# core:database

Target local persistence boundary based on Room.

Owns:
- RoomDatabase, entities, DAOs and TypeConverters;
- exported schema JSON;
- explicit migrations and migration tests;
- transaction boundaries and integrity constraints.

Status: Room drafts exist in the supplied archive but are not yet approved as integrated production persistence. Audit the schema (including the previously reported achievement_entitlements issue) before adopting it. Never use destructive migration fallback.
