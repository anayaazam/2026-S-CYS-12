# Cosmos ERD

Paste the diagram below into any Mermaid viewer (GitHub renders it automatically).

```mermaid
erDiagram
  users ||--o{ locations : owns
  users ||--o{ observation_sessions : logs
  locations ||--o{ observation_sessions : "held at"
  observation_sessions ||--o{ observations : contains
  sky_objects ||--o{ observations : "seen as"
  sky_objects ||--o| variable_star_details : "extended by"
  variable_star_details ||--o{ variable_star_estimates : "estimated in"
  users ||--o{ variable_star_estimates : makes
  locations ||--o{ sky_quality_readings : measured
  equipment ||--o| telescopes : "is a"
  equipment ||--o| eyepieces : "is a"
  equipment ||--o| mounts : "is a"
  meteor_showers ||--o{ meteor_count_sessions : "counted in"
  users ||--o{ meteor_count_sessions : runs
  locations ||--o{ meteor_count_sessions : "held at"
  meteor_count_sessions ||--o{ meteor_counts : has
  clubs ||--o{ club_members : has
  users ||--o{ club_members : joins
  clubs ||--o{ club_events : hosts
  club_events ||--o{ event_targets : targets
  sky_objects ||--o{ event_targets : "featured in"
  club_events ||--o{ event_attendance : "attended via"
  users ||--o{ event_attendance : attends
  equipment ||--o{ equipment_loans : "lent as"
  clubs ||--o{ equipment_loans : issues
  users ||--o{ equipment_loans : borrows
```

## Notes for the viva
- **Many-to-many (resolved by a table):** users and clubs (`club_members`, with a role), events and sky objects (`event_targets`), events and users (`event_attendance`).
- **Supertype/subtype:** `equipment` holds shared columns; `telescopes`, `eyepieces`, `mounts` hold type-specific ones. `sky_objects` plus `variable_star_details` follows the same idea.
- **Normalization:** each fact is stored once; observations and loans reference catalog and equipment rows by key (3NF).
- `observation_audit` is deliberately not linked by a foreign key, so audit rows survive when an observation is deleted.

## Programmable objects (db/schema_v9.sql)
Views: v_never_observed, v_best_sessions, v_variable_star_latest, v_club_attendance, v_overdue_loans.
Functions: fn_observation_count, fn_average_magnitude. Procedures: sp_meteor_hourly_rate, sp_lend_equipment.
Triggers: trg_observation_audit_update, trg_observation_audit_delete, trg_loan_no_overlap, trg_estimate_sanity.
