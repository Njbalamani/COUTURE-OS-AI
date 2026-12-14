# Backend Tests

JUnit 5 and MockMvc integration tests live in `backend/src/test/java/com/coutureos/CoutureApiIntegrationTest.java`.

```powershell
cd backend
.\mvnw.cmd test
```

Covered behaviours:

- Protected endpoints return `401` and dashboard data is tenant-scoped.
- AI concept approval requires a reviewer note.
- Production orders progress through the stage graph.

The test profile uses H2 in PostgreSQL compatibility mode; Flyway is disabled there and Hibernate creates the schema.
